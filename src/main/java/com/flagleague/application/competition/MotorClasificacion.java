package com.flagleague.application.competition;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Núcleo puro de cálculo de tabla de posiciones y detección de desempates pendientes.
 * Independiente de JavaFX y de repositorios concretos.
 */
public class MotorClasificacion {

    public enum CriterioDesempate {
        DIFERENCIA_PUNTOS,
        PUNTOS_FAVOR,
        VICTORIAS
    }

    public record ReglasTabla(
            int puntosVictoria,
            int puntosEmpate,
            int puntosDerrota,
            List<CriterioDesempate> criterios
    ) {
        public ReglasTabla {
            Objects.requireNonNull(criterios, "La lista de criterios no puede ser nula");
            Set<CriterioDesempate> unicos = new HashSet<>(criterios);
            if (unicos.size() != criterios.size()) {
                throw new IllegalArgumentException("No se permiten criterios de desempate repetidos");
            }
            criterios = List.copyOf(criterios);
        }

        public static ReglasTabla porDefecto() {
            return new ReglasTabla(3, 1, 0, List.of(
                    CriterioDesempate.DIFERENCIA_PUNTOS,
                    CriterioDesempate.PUNTOS_FAVOR,
                    CriterioDesempate.VICTORIAS
            ));
        }
    }

    public record PartidoLigaCerrado(
            UUID torneoId,
            UUID equipoLocalId,
            UUID equipoVisitanteId,
            int marcadorLocal,
            int marcadorVisitante,
            boolean esEtapaLiga,
            boolean estaFinalizado
    ) {}

    public record FilaTabla(
            UUID equipoId,
            int jugados,
            int ganados,
            int empatados,
            int perdidos,
            int puntosFavor,
            int puntosContra,
            int diferenciaPuntos,
            int puntosTabla
    ) {}

    public record ResultadoClasificacion(
            List<FilaTabla> filas,
            boolean desempatePendienteEnPrimero,
            boolean desempatePendienteEnTop4
    ) {}

    private static final class Acumulador {
        final UUID equipoId;
        int jugados;
        int ganados;
        int empatados;
        int perdidos;
        int puntosFavor;
        int puntosContra;
        int puntosTabla;

        Acumulador(UUID equipoId) {
            this.equipoId = equipoId;
        }

        FilaTabla aFila() {
            return new FilaTabla(
                    equipoId,
                    jugados,
                    ganados,
                    empatados,
                    perdidos,
                    puntosFavor,
                    puntosContra,
                    puntosFavor - puntosContra,
                    puntosTabla
            );
        }
    }

    public ResultadoClasificacion calcular(
            UUID torneoId,
            List<UUID> equiposInscritos,
            List<PartidoLigaCerrado> partidos,
            ReglasTabla reglas
    ) {
        Objects.requireNonNull(torneoId, "El torneoId es obligatorio");
        Objects.requireNonNull(equiposInscritos, "La lista de equipos inscritos es obligatoria");
        Objects.requireNonNull(partidos, "La lista de partidos es obligatoria");
        Objects.requireNonNull(reglas, "Las reglas de tabla son obligatorias");

        Map<UUID, Acumulador> tabla = new HashMap<>();
        for (UUID equipoId : equiposInscritos) {
            tabla.putIfAbsent(equipoId, new Acumulador(equipoId));
        }

        for (PartidoLigaCerrado partido : partidos) {
            if (!torneoId.equals(partido.torneoId())) {
                continue;
            }
            if (!partido.esEtapaLiga() || !partido.estaFinalizado()) {
                continue;
            }

            Acumulador local = tabla.get(partido.equipoLocalId());
            Acumulador visitante = tabla.get(partido.equipoVisitanteId());
            if (local == null || visitante == null) {
                continue;
            }

            local.jugados++;
            visitante.jugados++;

            local.puntosFavor += partido.marcadorLocal();
            local.puntosContra += partido.marcadorVisitante();
            visitante.puntosFavor += partido.marcadorVisitante();
            visitante.puntosContra += partido.marcadorLocal();

            if (partido.marcadorLocal() > partido.marcadorVisitante()) {
                local.ganados++;
                local.puntosTabla += reglas.puntosVictoria();
                visitante.perdidos++;
                visitante.puntosTabla += reglas.puntosDerrota();
            } else if (partido.marcadorLocal() < partido.marcadorVisitante()) {
                visitante.ganados++;
                visitante.puntosTabla += reglas.puntosVictoria();
                local.perdidos++;
                local.puntosTabla += reglas.puntosDerrota();
            } else {
                local.empatados++;
                visitante.empatados++;
                local.puntosTabla += reglas.puntosEmpate();
                visitante.puntosTabla += reglas.puntosEmpate();
            }
        }

        Comparator<FilaTabla> comparadorDeportivo = crearComparadorDeportivo(reglas.criterios());
        Comparator<FilaTabla> comparadorVisual = comparadorDeportivo.thenComparing(FilaTabla::equipoId);

        List<FilaTabla> ordenadas = new ArrayList<>(tabla.size());
        for (Acumulador acc : tabla.values()) {
            ordenadas.add(acc.aFila());
        }
        ordenadas.sort(comparadorVisual);

        boolean empatePrimero = ordenadas.size() >= 2
                && comparadorDeportivo.compare(ordenadas.get(0), ordenadas.get(1)) == 0;

        boolean empateTop4 = false;
        if (ordenadas.size() >= 2) {
            int limite = Math.min(4, ordenadas.size() - 1);
            for (int i = 0; i < limite; i++) {
                if (comparadorDeportivo.compare(ordenadas.get(i), ordenadas.get(i + 1)) == 0) {
                    empateTop4 = true;
                    break;
                }
            }
        }

        return new ResultadoClasificacion(List.copyOf(ordenadas), empatePrimero, empateTop4);
    }

    private Comparator<FilaTabla> crearComparadorDeportivo(List<CriterioDesempate> criterios) {
        Comparator<FilaTabla> comp = Comparator.comparingInt(FilaTabla::puntosTabla).reversed();
        for (CriterioDesempate criterio : criterios) {
            comp = switch (criterio) {
                case DIFERENCIA_PUNTOS -> comp.thenComparing(
                        Comparator.comparingInt(FilaTabla::diferenciaPuntos).reversed());
                case PUNTOS_FAVOR -> comp.thenComparing(
                        Comparator.comparingInt(FilaTabla::puntosFavor).reversed());
                case VICTORIAS -> comp.thenComparing(
                        Comparator.comparingInt(FilaTabla::ganados).reversed());
            };
        }
        return comp;
    }
}