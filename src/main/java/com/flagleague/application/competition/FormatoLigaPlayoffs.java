package com.flagleague.application.competition;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.flagleague.application.competition.MotorClasificacion.PartidoLigaCerrado;
import com.flagleague.application.competition.MotorEliminatorias.CruceGenerado;
import com.flagleague.application.competition.MotorEliminatorias.EtapaEliminatoria;
import com.flagleague.application.competition.MotorEliminatorias.PartidoEliminatorioEstado;
import com.flagleague.application.service.CalendarioService;
import com.flagleague.domain.enums.EstadoPartido;
import com.flagleague.domain.enums.Etapa;
import com.flagleague.domain.enums.FormatoTorneo;
import com.flagleague.domain.model.Inscripcion;
import com.flagleague.domain.model.Marcador;
import com.flagleague.domain.model.Partido;
import com.flagleague.domain.model.Torneo;
import com.flagleague.domain.repository.AnotacionRepository;
import com.flagleague.domain.repository.InscripcionRepository;
import com.flagleague.domain.repository.PartidoRepository;
import com.flagleague.domain.repository.TorneoRepository;
import com.flagleague.domain.rules.CalculadoraMarcador;
import com.flagleague.domain.rules.ReglaNegocioException;

public class FormatoLigaPlayoffs implements FormatoCompetencia {

    private final TorneoRepository torneoRepository;
    private final InscripcionRepository inscripcionRepository;
    private final PartidoRepository partidoRepository;
    private final AnotacionRepository anotacionRepository;
    private final CalendarioService calendarioService;
    private final CalculadoraMarcador calculadoraMarcador;
    private final MotorEliminatorias motorEliminatorias;

    public FormatoLigaPlayoffs(
            TorneoRepository torneoRepository,
            InscripcionRepository inscripcionRepository,
            PartidoRepository partidoRepository,
            AnotacionRepository anotacionRepository,
            CalendarioService calendarioService,
            CalculadoraMarcador calculadoraMarcador
    ) {
        this.torneoRepository = Objects.requireNonNull(torneoRepository);
        this.inscripcionRepository = Objects.requireNonNull(inscripcionRepository);
        this.partidoRepository = Objects.requireNonNull(partidoRepository);
        this.anotacionRepository = Objects.requireNonNull(anotacionRepository);
        this.calendarioService = Objects.requireNonNull(calendarioService);
        this.calculadoraMarcador = Objects.requireNonNull(calculadoraMarcador);
        this.motorEliminatorias = new MotorEliminatorias(new MotorClasificacion());
    }

    @Override
    public List<Partido> generarPrimeraFase(UUID torneoId) {
        Torneo torneo = buscarTorneo(torneoId);
        if (torneo.getFormato() != FormatoTorneo.LIGA_PLAYOFFS) {
            throw new ReglaNegocioException("El torneo no corresponde al formato LIGA_PLAYOFFS.");
        }
        List<Partido> existentes = calendarioService.partidosDeEtapa(torneoId, Etapa.LIGA);
        if (!existentes.isEmpty()) {
            return existentes;
        }
        return calendarioService.generarCalendarioLiga(torneoId);
    }

    @Override
    public List<Partido> generarSiguienteFase(UUID torneoId) {
        Torneo torneo = buscarTorneo(torneoId);
        if (torneo.getFormato() != FormatoTorneo.LIGA_PLAYOFFS) {
            throw new ReglaNegocioException("El torneo no corresponde al formato LIGA_PLAYOFFS.");
        }

        List<PartidoEliminatorioEstado> playoffsActuales = mapearEstadosPlayoffs(torneo);
        try {
            List<CruceGenerado> cruces;
            if (playoffsActuales.isEmpty()) {
                List<UUID> inscritos = inscripcionRepository.buscarPorTorneo(torneoId).stream()
                        .map(Inscripcion::getEquipoId)
                        .toList();
                List<PartidoLigaCerrado> liga = mapearPartidosLiga(torneo);
                cruces = motorEliminatorias.generarSemifinalesPlayoffs(
                        torneoId, inscritos, liga, List.of(),
                        ClasificacionServiceImpl.mapearReglas(torneo.getConfiguracion()));
            } else {
                cruces = motorEliminatorias.generarSiguienteRonda(torneoId, playoffsActuales);
            }
            return programarCruces(torneoId, cruces);
        } catch (IllegalStateException ex) {
            throw new ReglaNegocioException(ex.getMessage());
        }
    }

    @Override
    public Optional<UUID> obtenerCampeon(UUID torneoId) {
        Torneo torneo = buscarTorneo(torneoId);
        return motorEliminatorias.obtenerCampeonEliminatorio(torneoId, mapearEstadosPlayoffs(torneo));
    }

    private List<Partido> programarCruces(UUID torneoId, List<CruceGenerado> cruces) {
        List<Partido> creados = new ArrayList<>(cruces.size());
        for (CruceGenerado c : cruces) {
            Etapa etapa = (c.etapa() == EtapaEliminatoria.SEMIFINAL) ? Etapa.SEMIFINAL : Etapa.FINAL;
            creados.add(calendarioService.programarPartido(
                    torneoId, c.equipoLocalId(), c.equipoVisitanteId(), null, 1, etapa));
        }
        return List.copyOf(creados);
    }

    private List<PartidoLigaCerrado> mapearPartidosLiga(Torneo torneo) {
        List<PartidoLigaCerrado> lista = new ArrayList<>();
        for (Partido p : calendarioService.partidosDeEtapa(torneo.getId(), Etapa.LIGA)) {
            Marcador m = calculadoraMarcador.calcular(
                    p, anotacionRepository.buscarPorPartido(p.getId()), torneo.getReglamento());
            lista.add(new PartidoLigaCerrado(
                    torneo.getId(), p.getEquipoLocalId(), p.getEquipoVisitanteId(),
                    m.getLocal(), m.getVisitante(), true, p.getEstado() == EstadoPartido.FINALIZADO));
        }
        return lista;
    }

    private List<PartidoEliminatorioEstado> mapearEstadosPlayoffs(Torneo torneo) {
        List<PartidoEliminatorioEstado> lista = new ArrayList<>();
        for (Partido p : partidoRepository.buscarPorTorneo(torneo.getId())) {
            EtapaEliminatoria etapa = switch (p.getEtapa()) {
                case SEMIFINAL -> EtapaEliminatoria.SEMIFINAL;
                case FINAL -> EtapaEliminatoria.FINAL;
                default -> null;
            };
            if (etapa == null) {
                continue;
            }
            Marcador m = calculadoraMarcador.calcular(
                    p, anotacionRepository.buscarPorPartido(p.getId()), torneo.getReglamento());
            lista.add(new PartidoEliminatorioEstado(
                    torneo.getId(), p.getEquipoLocalId(), p.getEquipoVisitanteId(),
                    etapa, p.getEstado() == EstadoPartido.FINALIZADO,
                    m.getLocal(), m.getVisitante(),
                    p.getGanadorDesempateId(), p.getMotivoDesempate()
            ));
        }
        return lista;
    }

    private Torneo buscarTorneo(UUID torneoId) {
        if (torneoId == null) {
            throw new ReglaNegocioException("El torneoId es obligatorio.");
        }
        return torneoRepository.buscarPorId(torneoId)
                .orElseThrow(() -> new ReglaNegocioException("El torneo no existe."));
    }
}