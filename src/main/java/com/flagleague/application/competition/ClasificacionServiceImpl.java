package com.flagleague.application.competition;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.flagleague.application.competition.MotorClasificacion.CriterioDesempate;
import com.flagleague.application.competition.MotorClasificacion.FilaTabla;
import com.flagleague.application.competition.MotorClasificacion.PartidoLigaCerrado;
import com.flagleague.application.competition.MotorClasificacion.ReglasTabla;
import com.flagleague.application.competition.MotorClasificacion.ResultadoClasificacion;
import com.flagleague.domain.enums.EstadoPartido;
import com.flagleague.domain.enums.Etapa;
import com.flagleague.domain.model.ConfiguracionTorneo;
import com.flagleague.domain.model.FilaPosiciones;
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

public class ClasificacionServiceImpl implements ClasificacionService {

    private final TorneoRepository torneoRepository;
    private final InscripcionRepository inscripcionRepository;
    private final PartidoRepository partidoRepository;
    private final AnotacionRepository anotacionRepository;
    private final CalculadoraMarcador calculadoraMarcador;
    private final MotorClasificacion motorClasificacion;

    public ClasificacionServiceImpl(
            TorneoRepository torneoRepository,
            InscripcionRepository inscripcionRepository,
            PartidoRepository partidoRepository,
            AnotacionRepository anotacionRepository,
            CalculadoraMarcador calculadoraMarcador
    ) {
        this.torneoRepository = Objects.requireNonNull(torneoRepository);
        this.inscripcionRepository = Objects.requireNonNull(inscripcionRepository);
        this.partidoRepository = Objects.requireNonNull(partidoRepository);
        this.anotacionRepository = Objects.requireNonNull(anotacionRepository);
        this.calculadoraMarcador = Objects.requireNonNull(calculadoraMarcador);
        this.motorClasificacion = new MotorClasificacion();
    }

    @Override
    public List<FilaPosiciones> calcular(UUID torneoId) {
        if (torneoId == null) {
            throw new ReglaNegocioException("El torneoId es obligatorio.");
        }
        Torneo torneo = torneoRepository.buscarPorId(torneoId)
                .orElseThrow(() -> new ReglaNegocioException("El torneo no existe."));

        List<UUID> inscritos = inscripcionRepository.buscarPorTorneo(torneoId).stream()
                .map(Inscripcion::getEquipoId)
                .toList();

        List<PartidoLigaCerrado> partidos = new ArrayList<>();
        for (Partido p : partidoRepository.buscarPorTorneo(torneoId)) {
            if (p.getEtapa() == Etapa.LIGA && p.getEstado() == EstadoPartido.FINALIZADO) {
                Marcador marcador = calculadoraMarcador.calcular(
                        p, anotacionRepository.buscarPorPartido(p.getId()), torneo.getReglamento());
                partidos.add(new PartidoLigaCerrado(
                        torneoId, p.getEquipoLocalId(), p.getEquipoVisitanteId(),
                        marcador.getLocal(), marcador.getVisitante(), true, true));
            }
        }

        ReglasTabla reglas = mapearReglas(torneo.getConfiguracion());
        ResultadoClasificacion resultado = motorClasificacion.calcular(torneoId, inscritos, partidos, reglas);
        List<FilaTabla> filas = resultado.filas();

        List<FilaPosiciones> salida = new ArrayList<>(filas.size());
        for (int i = 0; i < filas.size(); i++) {
            FilaTabla f = filas.get(i);
            boolean empatadoConAnterior = i > 0 && empatanEnCriterios(filas.get(i - 1), f, reglas.criterios());
            boolean empatadoConSiguiente = i + 1 < filas.size() && empatanEnCriterios(f, filas.get(i + 1), reglas.criterios());
            salida.add(new FilaPosiciones(
                    f.equipoId(), f.jugados(), f.ganados(), f.empatados(), f.perdidos(),
                    f.puntosFavor(), f.puntosContra(), f.puntosTabla(),
                    empatadoConAnterior || empatadoConSiguiente
            ));
        }
        return List.copyOf(salida);
    }

    static ReglasTabla mapearReglas(ConfiguracionTorneo config) {
        List<CriterioDesempate> criterios = config.getCriterios().stream()
                .map(c -> CriterioDesempate.valueOf(c.name()))
                .toList();
        return new ReglasTabla(config.getPuntosVictoria(), config.getPuntosEmpate(), config.getPuntosDerrota(), criterios);
    }

    private boolean empatanEnCriterios(FilaTabla a, FilaTabla b, List<CriterioDesempate> criterios) {
        if (a.puntosTabla() != b.puntosTabla()) {
            return false;
        }
        for (CriterioDesempate c : criterios) {
            int valA = switch (c) {
                case DIFERENCIA_PUNTOS -> a.diferenciaPuntos();
                case PUNTOS_FAVOR -> a.puntosFavor();
                case VICTORIAS -> a.ganados();
            };
            int valB = switch (c) {
                case DIFERENCIA_PUNTOS -> b.diferenciaPuntos();
                case PUNTOS_FAVOR -> b.puntosFavor();
                case VICTORIAS -> b.ganados();
            };
            if (valA != valB) {
                return false;
            }
        }
        return true;
    }
}