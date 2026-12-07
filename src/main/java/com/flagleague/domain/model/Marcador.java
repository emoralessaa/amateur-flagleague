package com.flagleague.domain.model;

import com.flagleague.domain.rules.DatoInvalidoException;
import java.util.Objects;

public final class Marcador {

    private final int local;
    private final int visitante;

    public Marcador(int local, int visitante) {
        if (local < 0 || visitante < 0) {
            throw new DatoInvalidoException("Los puntos del marcador no pueden ser negativos.");
        }
        this.local = local;
        this.visitante = visitante;
    }

    public int getLocal() {
        return local;
    }

    public int getVisitante() {
        return visitante;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Marcador marcador)) return false;
        return local == marcador.local && visitante == marcador.visitante;
    }

    @Override
    public int hashCode() {
        return Objects.hash(local, visitante);
    }

    @Override
    public String toString() {
        return local + " - " + visitante;
    }
}
