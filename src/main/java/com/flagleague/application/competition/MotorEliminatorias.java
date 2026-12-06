package com.flagleague.application.competition;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.flagleague.application.competition.MotorClasificacion.FilaTabla;
import com.flagleague.application.competition.MotorClasificacion.PartidoLigaCerrado;
import com.flagleague.application.competition.MotorClasificacion.ReglasTabla;
import com.flagleague.application.competition.MotorClasificacion.ResultadoClasificacion;

/**
 * Núcleo puro de progresión de rondas eliminatorias, playoffs y determinación de campeón.
 * No simula desempates ni duplica rondas ya generadas.
 */
public class MotorEliminatorias {

    public enum EtapaEliminatoria {
        CUARTOS,
        SEMIFINAL,
        FINAL
    }

    public record SiembraEquipo(UUID equipoId, int ordenSiembra) {
        public SiembraEquipo {
            Objects.requireNonNull(equipoId, "El equipoId es obligatorio");
        }
    }

    public record CruceGenerado(
            UUID torneoId,
            UUID equipoLocalId,
            UUID equipoVisitanteId,
            EtapaEliminatoria etapa
    ) {}

    public record PartidoEliminatorioEstado(
            UUID torneoId,
            UUID equipoLocalId,
            UUID equipoVisitanteId,
            EtapaEliminatoria etapa,
            boolean estaFinalizado,
            int marcadorLocal,
            int marcadorVisitante,
            UUID ganadorDesempateId,
            String motivoDesempate
    ) {}

    private final MotorClasificacion motorClasificacion;

    public MotorEliminatorias(MotorClasificacion motorClasificacion) {
        this.motorClasificacion = Objects.requireNonNull(motorClasificacion);
    }

    public Optional<UUID> obtenerCampeonLiga(
            UUID torneoId,
            List<UUID> equiposInscritos,
            List<PartidoLigaCerrado> partidosLiga,
            ReglasTabla reglas
    ) {
        List<PartidoLigaCerrado> delTorneo = partidosLiga.stream()
                .filter(p -> torneoId.equals(p.torneoId()) && p.esEtapaLiga())
                .toList();

        if (delTorneo.isEmpty() || delTorneo.stream().anyMatch(p -> !p.estaFinalizado())) {
            return Optional.empty();
        }

        ResultadoClasificacion tabla = motorClasificacion.calcular(
                torneoId, equiposInscritos, delTorneo, reglas);

        if (tabla.filas().isEmpty() || tabla.desempatePendienteEnPrimero()) {
            return Optional.empty();
        }
        return Optional.of(tabla.filas().get(0).equipoId());
    }

    public List<CruceGenerado> generarPrimeraRondaEliminacion(
            UUID torneoId,
            List<SiembraEquipo> siembras,
            List<PartidoEliminatorioEstado> partidosExistentes
    ) {
        Objects.requireNonNull(torneoId, "El torneoId es obligatorio");
        boolean yaGenerada = partidosExistentes.stream()
                .anyMatch(p -> torneoId.equals(p.torneoId()));
        if (yaGenerada) {
            return List.of();
        }

        int n = siembras.size();
        if (n != 4 && n != 8) {
            throw new IllegalArgumentException("La eliminación directa requiere exactamente 4 u 8 equipos");
        }

        Map<Integer, UUID> porSiembra = validarSiembras(siembras, n);

        if (n == 4) {
            return List.of(
                    new CruceGenerado(torneoId, porSiembra.get(1), porSiembra.get(4), EtapaEliminatoria.SEMIFINAL),
                    new CruceGenerado(torneoId, porSiembra.get(2), porSiembra.get(3), EtapaEliminatoria.SEMIFINAL)
            );
        }

        return List.of(
                new CruceGenerado(torneoId, porSiembra.get(1), porSiembra.get(8), EtapaEliminatoria.CUARTOS),
                new CruceGenerado(torneoId, porSiembra.get(4), porSiembra.get(5), EtapaEliminatoria.CUARTOS),
                new CruceGenerado(torneoId, porSiembra.get(2), porSiembra.get(7), EtapaEliminatoria.CUARTOS),
                new CruceGenerado(torneoId, porSiembra.get(3), porSiembra.get(6), EtapaEliminatoria.CUARTOS)
        );
    }

    public List<CruceGenerado> generarSemifinalesPlayoffs(
            UUID torneoId,
            List<UUID> equiposInscritos,
            List<PartidoLigaCerrado> partidosLiga,
            List<PartidoEliminatorioEstado> partidosPlayoffsExistentes,
            ReglasTabla reglas
    ) {
        boolean yaExistenPlayoffs = partidosPlayoffsExistentes.stream()
                .anyMatch(p -> torneoId.equals(p.torneoId()));
        if (yaExistenPlayoffs) {
            return List.of();
        }

        List<PartidoLigaCerrado> deLiga = partidosLiga.stream()
                .filter(p -> torneoId.equals(p.torneoId()) && p.esEtapaLiga())
                .toList();

        if (deLiga.isEmpty() || deLiga.stream().anyMatch(p -> !p.estaFinalizado())) {
            throw new IllegalStateException("Todos los partidos de liga deben estar finalizados antes de generar playoffs");
        }

        ResultadoClasificacion tabla = motorClasificacion.calcular(
                torneoId, equiposInscritos, deLiga, reglas);

        if (tabla.filas().size() < 4) {
            throw new IllegalStateException("Se requieren al menos 4 equipos clasificados para playoffs");
        }
        if (tabla.desempatePendienteEnTop4()) {
            throw new IllegalStateException("Existe desempate pendiente en los puestos de clasificación a playoffs");
        }

        List<FilaTabla> top4 = tabla.filas().subList(0, 4);
        return List.of(
                new CruceGenerado(torneoId, top4.get(0).equipoId(), top4.get(3).equipoId(), EtapaEliminatoria.SEMIFINAL),
                new CruceGenerado(torneoId, top4.get(1).equipoId(), top4.get(2).equipoId(), EtapaEliminatoria.SEMIFINAL)
        );
    }

    public List<CruceGenerado> generarSiguienteRonda(
            UUID torneoId,
            List<PartidoEliminatorioEstado> partidosExistentes
    ) {
        List<PartidoEliminatorioEstado> delTorneo = partidosExistentes.stream()
                .filter(p -> torneoId.equals(p.torneoId()))
                .toList();

        if (delTorneo.isEmpty()) {
            throw new IllegalStateException("No existe una ronda inicial para avanzar");
        }

        EtapaEliminatoria etapaActual = delTorneo.stream()
                .map(PartidoEliminatorioEstado::etapa)
                .max(Comparator.comparingInt(EtapaEliminatoria::ordinal))
                .orElseThrow();

        if (etapaActual == EtapaEliminatoria.FINAL) {
            return List.of(); // Idempotente: no duplica la final
        }

        List<PartidoEliminatorioEstado> rondaActual = delTorneo.stream()
                .filter(p -> p.etapa() == etapaActual)
                .toList();

        if (rondaActual.stream().anyMatch(p -> !p.estaFinalizado())) {
            throw new IllegalStateException("No se puede avanzar de ronda con partidos pendientes");
        }

        List<UUID> ganadores = new ArrayList<>(rondaActual.size());
        for (PartidoEliminatorioEstado partido : rondaActual) {
            ganadores.add(resolverGanador(partido));
        }

        EtapaEliminatoria siguienteEtapa = (etapaActual == EtapaEliminatoria.CUARTOS)
                ? EtapaEliminatoria.SEMIFINAL
                : EtapaEliminatoria.FINAL;

        List<CruceGenerado> cruces = new ArrayList<>();
        for (int i = 0; i < ganadores.size(); i += 2) {
            cruces.add(new CruceGenerado(
                    torneoId, ganadores.get(i), ganadores.get(i + 1), siguienteEtapa));
        }
        return List.copyOf(cruces);
    }

    public Optional<UUID> obtenerCampeonEliminatorio(
            UUID torneoId,
            List<PartidoEliminatorioEstado> partidosExistentes
    ) {
        return partidosExistentes.stream()
                .filter(p -> torneoId.equals(p.torneoId())
                        && p.etapa() == EtapaEliminatoria.FINAL
                        && p.estaFinalizado())
                .findFirst()
                .flatMap(finalPartido -> {
                    try {
                        return Optional.of(resolverGanador(finalPartido));
                    } catch (IllegalStateException ex) {
                        return Optional.empty();
                    }
                });
    }

    private UUID resolverGanador(PartidoEliminatorioEstado p) {
        if (p.marcadorLocal() > p.marcadorVisitante()) {
            return p.equipoLocalId();
        }
        if (p.marcadorVisitante() > p.marcadorLocal()) {
            return p.equipoVisitanteId();
        }
        UUID desempate = p.ganadorDesempateId();
        if (desempate == null
                || (!desempate.equals(p.equipoLocalId()) && !desempate.equals(p.equipoVisitanteId()))
                || p.motivoDesempate() == null
                || p.motivoDesempate().isBlank()) {
            throw new IllegalStateException(
                    "Un partido eliminatorio empatado requiere ganadorDesempateId válido y motivoDesempate");
        }
        return desempate;
    }

    private Map<Integer, UUID> validarSiembras(List<SiembraEquipo> siembras, int n) {
        Map<Integer, UUID> mapa = new HashMap<>();
        for (SiembraEquipo s : siembras) {
            if (s.ordenSiembra() < 1 || s.ordenSiembra() > n) {
                throw new IllegalArgumentException("Siembra fuera de rango: " + s.ordenSiembra());
            }
            if (mapa.put(s.ordenSiembra(), s.equipoId()) != null) {
                throw new IllegalArgumentException("Siembra duplicada: " + s.ordenSiembra());
            }
        }
        return mapa;
    }
}