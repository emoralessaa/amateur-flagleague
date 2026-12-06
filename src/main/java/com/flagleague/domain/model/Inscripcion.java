package com.flagleague.domain.model;

import java.util.Objects;
import java.util.UUID;

import com.flagleague.domain.rules.DatoInvalidoException;

public class Inscripcion {

    private final UUID id;
    private final UUID torneoId;
    private final UUID equipoId;
    private int ordenSiembra;

    public Inscripcion(UUID torneoId, UUID equipoId) {
        this(UUID.randomUUID(), torneoId, equipoId, 0);
    }

    public Inscripcion(UUID torneoId, UUID equipoId, int ordenSiembra) {
        this(UUID.randomUUID(), torneoId, equipoId, ordenSiembra);
    }

    public Inscripcion(UUID id, UUID torneoId, UUID equipoId, int ordenSiembra) {
        if (id == null) {
            throw new DatoInvalidoException("El id de la inscripción es obligatorio.");
        }
        if (torneoId == null) {
            throw new DatoInvalidoException("El torneoId de la inscripción es obligatorio.");
        }
        if (equipoId == null) {
            throw new DatoInvalidoException("El equipoId de la inscripción es obligatorio.");
        }
        this.id = id;
        this.torneoId = torneoId;
        this.equipoId = equipoId;
        asignarOrdenSiembra(ordenSiembra);
    }

    public final void asignarOrdenSiembra(int ordenSiembra) {
        if (ordenSiembra < 0) {
            throw new DatoInvalidoException("El orden de siembra no puede ser negativo.");
        }
        this.ordenSiembra = ordenSiembra;
    }

    public UUID getId() {
        return id;
    }

    public UUID getTorneoId() {
        return torneoId;
    }

    public UUID getEquipoId() {
        return equipoId;
    }

    public int getOrdenSiembra() {
        return ordenSiembra;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Inscripcion that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}