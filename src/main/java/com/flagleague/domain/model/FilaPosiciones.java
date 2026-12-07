package com.flagleague.domain.model;

import com.flagleague.domain.rules.DatoInvalidoException;
import java.util.Objects;
import java.util.UUID;

public final class FilaPosiciones {

    private final UUID equipoId;
    private final int jugados;
    private final int ganados;
    private final int empatados;
    private final int perdidos;
    private final int puntosFavor;
    private final int puntosContra;
    private final int puntosTabla;
    private final boolean desempatePendiente;

    public FilaPosiciones(UUID equipoId, int jugados, int ganados, int empatados,
                          int perdidos, int puntosFavor, int puntosContra, int puntosTabla) {
        this(equipoId, jugados, ganados, empatados, perdidos, puntosFavor, puntosContra, puntosTabla, false);
    }

    public FilaPosiciones(UUID equipoId, int jugados, int ganados, int empatados,
                          int perdidos, int puntosFavor, int puntosContra, int puntosTabla,
                          boolean desempatePendiente) {
        if (equipoId == null) {
            throw new DatoInvalidoException("El equipoId de la fila de posiciones es obligatorio.");
        }
        if (jugados < 0 || ganados < 0 || empatados < 0 || perdidos < 0
                || puntosFavor < 0 || puntosContra < 0) {
            throw new DatoInvalidoException("Las estadísticas de la fila de posiciones no pueden ser negativas.");
        }
        this.equipoId = equipoId;
        this.jugados = jugados;
        this.ganados = ganados;
        this.empatados = empatados;
        this.perdidos = perdidos;
        this.puntosFavor = puntosFavor;
        this.puntosContra = puntosContra;
        this.puntosTabla = puntosTabla;
        this.desempatePendiente = desempatePendiente;
    }

    public UUID getEquipoId() {
        return equipoId;
    }

    public int getJugados() {
        return jugados;
    }

    public int getGanados() {
        return ganados;
    }

    public int getEmpatados() {
        return empatados;
    }

    public int getPerdidos() {
        return perdidos;
    }

    public int getPuntosFavor() {
        return puntosFavor;
    }

    public int getPuntosContra() {
        return puntosContra;
    }

    public int getPuntosTabla() {
        return puntosTabla;
    }

    public int getDiferenciaPuntos() {
        return puntosFavor - puntosContra;
    }

    public boolean isDesempatePendiente() {
        return desempatePendiente;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FilaPosiciones that)) return false;
        return jugados == that.jugados
                && ganados == that.ganados
                && empatados == that.empatados
                && perdidos == that.perdidos
                && puntosFavor == that.puntosFavor
                && puntosContra == that.puntosContra
                && puntosTabla == that.puntosTabla
                && desempatePendiente == that.desempatePendiente
                && Objects.equals(equipoId, that.equipoId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(equipoId, jugados, ganados, empatados, perdidos,
                puntosFavor, puntosContra, puntosTabla, desempatePendiente);
    }
}
