package com.flagleague.domain.model;

import com.flagleague.domain.rules.DatoInvalidoException;
import java.util.Objects;

public class ReglamentoAnotaciones {

    private final int puntosTouchdown;
    private final int puntosConversion1;
    private final int puntosConversion2;
    private final int puntosSafety;

    public ReglamentoAnotaciones() {
        this(6, 1, 2, 2);
    }

    public ReglamentoAnotaciones(int puntosTouchdown, int puntosConversion1,
                                 int puntosConversion2, int puntosSafety) {
        if (puntosTouchdown < 0 || puntosConversion1 < 0 || puntosConversion2 < 0 || puntosSafety < 0) {
            throw new DatoInvalidoException("Los valores del reglamento de anotaciones no pueden ser negativos.");
        }
        this.puntosTouchdown = puntosTouchdown;
        this.puntosConversion1 = puntosConversion1;
        this.puntosConversion2 = puntosConversion2;
        this.puntosSafety = puntosSafety;
    }

    public int getPuntosTouchdown() {
        return puntosTouchdown;
    }

    public int getPuntosConversion1() {
        return puntosConversion1;
    }

    public int getPuntosConversion2() {
        return puntosConversion2;
    }

    public int getPuntosSafety() {
        return puntosSafety;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ReglamentoAnotaciones that)) return false;
        return puntosTouchdown == that.puntosTouchdown
                && puntosConversion1 == that.puntosConversion1
                && puntosConversion2 == that.puntosConversion2
                && puntosSafety == that.puntosSafety;
    }

    @Override
    public int hashCode() {
        return Objects.hash(puntosTouchdown, puntosConversion1, puntosConversion2, puntosSafety);
    }
}
