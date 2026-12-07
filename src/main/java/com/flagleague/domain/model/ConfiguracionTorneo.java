package com.flagleague.domain.model;

import com.flagleague.domain.enums.CriterioDesempate;
import com.flagleague.domain.rules.DatoInvalidoException;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class ConfiguracionTorneo {

    private final int puntosVictoria;
    private final int puntosEmpate;
    private final int puntosDerrota;
    private final List<CriterioDesempate> criterios;

    public ConfiguracionTorneo() {
        this(3, 1, 0, List.of(
                CriterioDesempate.DIFERENCIA_PUNTOS,
                CriterioDesempate.PUNTOS_FAVOR,
                CriterioDesempate.VICTORIAS
        ));
    }

    public ConfiguracionTorneo(int puntosVictoria, int puntosEmpate, int puntosDerrota,
                               List<CriterioDesempate> criterios) {
        if (puntosVictoria < 0 || puntosEmpate < 0 || puntosDerrota < 0) {
            throw new DatoInvalidoException("Los puntos de clasificación no pueden ser negativos.");
        }
        if (criterios == null || criterios.isEmpty()) {
            throw new DatoInvalidoException("Debe definirse al menos un criterio de desempate.");
        }
        Set<CriterioDesempate> sinDuplicados = new HashSet<>();
        for (CriterioDesempate criterio : criterios) {
            if (criterio == null) {
                throw new DatoInvalidoException("Los criterios de desempate no pueden contener valores nulos.");
            }
            if (!sinDuplicados.add(criterio)) {
                throw new DatoInvalidoException("No se permiten criterios de desempate duplicados: " + criterio);
            }
        }
        this.puntosVictoria = puntosVictoria;
        this.puntosEmpate = puntosEmpate;
        this.puntosDerrota = puntosDerrota;
        this.criterios = List.copyOf(criterios);
    }

    public int getPuntosVictoria() {
        return puntosVictoria;
    }

    public int getPuntosEmpate() {
        return puntosEmpate;
    }

    public int getPuntosDerrota() {
        return puntosDerrota;
    }

    public List<CriterioDesempate> getCriterios() {
        return criterios;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ConfiguracionTorneo that)) return false;
        return puntosVictoria == that.puntosVictoria
                && puntosEmpate == that.puntosEmpate
                && puntosDerrota == that.puntosDerrota
                && Objects.equals(criterios, that.criterios);
    }

    @Override
    public int hashCode() {
        return Objects.hash(puntosVictoria, puntosEmpate, puntosDerrota, criterios);
    }
}
