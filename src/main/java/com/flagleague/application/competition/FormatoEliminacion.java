package com.flagleague.application.competition;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.flagleague.application.competition.MotorEliminatorias.CruceGenerado;
import com.flagleague.application.competition.MotorEliminatorias.EtapaEliminatoria;
import com.flagleague.application.competition.MotorEliminatorias.PartidoEliminatorioEstado;
import com.flagleague.application.competition.MotorEliminatorias.SiembraEquipo;
import com.flagleague.application.service.CalendarioService;
import com.flagleague.domain.enums.EstadoPartido;
import com.flagleague.domain.enums.EstadoTorneo;
import com.flagleague.domain.enums.Etapa;
import com.flagleague.domain.enums.FormatoTorneo;
import com.flagleague.domain.model.Marcador;
import com.flagleague.domain.model.Partido;
import com.flagleague.domain.model.Torneo;
import com.flagleague.domain.repository.AnotacionRepository;
import com.flagleague.domain.repository.InscripcionRepository;
import com.flagleague.domain.repository.PartidoRepository;
import com.flagleague.domain.repository.TorneoRepository;
import com.flagleague.domain.rules.CalculadoraMarcador;
import com.flagleague.domain.rules.ReglaNegocioException;

public class FormatoEliminacion implements FormatoCompetencia {

    private final TorneoRepository torneoRepository;
    private final InscripcionRepository inscripcionRepository;
    private final PartidoRepository partidoRepository;
    private final AnotacionRepository anotacionRepository;
    private final CalendarioService calendarioService;
    private final CalculadoraMarcador calculadoraMarcador;
    private final MotorEliminatorias motorEliminatorias;

    public FormatoEliminacion(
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
        if (torneo.getFormato() != FormatoTorneo.ELIMINACION) {
            throw new ReglaNegocioException("El torneo no corresponde al formato ELIMINACION.");
        }
        if (torneo.getEstado() == EstadoTorneo.FINALIZADO) {
            throw new ReglaNegocioException("El torneo ya finalizó.");
        }
        List<Partido> existentes = partidoRepository.buscarPorTorneo(torneoId);
        if (!existentes.isEmpty()) {
            return existentes;
        }

        List<SiembraEquipo> siembras = inscripcionRepository.buscarPorTorneo(torneoId).stream()
                .map(i -> new SiembraEquipo(i.getEquipoId(), i.getOrdenSiembra()))
                .toList();

        try {
            List<CruceGenerado> cruces = motorEliminatorias.generarPrimeraRondaEliminacion(
                    torneoId, siembras, List.of());
            return programarCruces(torneoId, cruces);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            throw new ReglaNegocioException(ex.getMessage());
        }
    }

    @Override
    public List<Partido> generarSiguienteFase(UUID torneoId) {
        Torneo torneo = buscarTorneo(torneoId);
        if (torneo.getFormato() != FormatoTorneo.ELIMINACION) {
            throw new ReglaNegocioException("El torneo no corresponde al formato ELIMINACION.");
        }
        List<PartidoEliminatorioEstado> estados = mapearEstadosEliminacion(torneo);
        try {
            List<CruceGenerado> cruces = motorEliminatorias.generarSiguienteRonda(torneoId, estados);
            return programarCruces(torneoId, cruces);
        } catch (IllegalStateException ex) {
            throw new ReglaNegocioException(ex.getMessage());
        }
    }

    @Override
    public Optional<UUID> obtenerCampeon(UUID torneoId) {
        Torneo torneo = buscarTorneo(torneoId);
        return motorEliminatorias.obtenerCampeonEliminatorio(torneoId, mapearEstadosEliminacion(torneo));
    }

    private List<Partido> programarCruces(UUID torneoId, List<CruceGenerado> cruces) {
        List<Partido> creados = new ArrayList<>(cruces.size());
        for (CruceGenerado c : cruces) {
            creados.add(calendarioService.programarPartido(
                    torneoId, c.equipoLocalId(), c.equipoVisitanteId(), null, 1, mapearEtapa(c.etapa())));
        }
        return List.copyOf(creados);
    }

    private List<PartidoEliminatorioEstado> mapearEstadosEliminacion(Torneo torneo) {
        List<PartidoEliminatorioEstado> lista = new ArrayList<>();
        for (Partido p : partidoRepository.buscarPorTorneo(torneo.getId())) {
            EtapaEliminatoria etapa = switch (p.getEtapa()) {
                case CUARTOS -> EtapaEliminatoria.CUARTOS;
                case SEMIFINAL -> EtapaEliminatoria.SEMIFINAL;
                case FINAL -> EtapaEliminatoria.FINAL;
                case LIGA -> null;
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

    private Etapa mapearEtapa(EtapaEliminatoria etapa) {
        return switch (etapa) {
            case CUARTOS -> Etapa.CUARTOS;
            case SEMIFINAL -> Etapa.SEMIFINAL;
            case FINAL -> Etapa.FINAL;
        };
    }

    private Torneo buscarTorneo(UUID torneoId) {
        if (torneoId == null) {
            throw new ReglaNegocioException("El torneoId es obligatorio.");
        }
        return torneoRepository.buscarPorId(torneoId)
                .orElseThrow(() -> new ReglaNegocioException("El torneo no existe."));
    }
}