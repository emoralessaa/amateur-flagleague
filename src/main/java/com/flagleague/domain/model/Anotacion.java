package com.flagleague.domain.model;

import com.flagleague.domain.enums.TipoAnotacion;
import com.flagleague.domain.rules.AnotacionInvalidaException;
import com.flagleague.domain.rules.DatoInvalidoException;
import java.util.Objects;
import java.util.UUID;

public class Anotacion {

    private final UUID id;
    private final UUID partidoId;
    private final UUID equipoId;
    private final TipoAnotacion tipo;
    private final UUID touchdownOrigenId;

    public Anotacion(UUID partidoId, UUID equipoId, TipoAnotacion tipo, UUID touchdownOrigenId) {
        this(UUID.randomUUID(), partidoId, equipoId, tipo, touchdownOrigenId);
    }

    public Anotacion(UUID id, UUID partidoId, UUID equipoId, TipoAnotacion tipo, UUID touchdownOrigenId) {
        if (id == null) {
            throw new DatoInvalidoException("El id de la anotación es obligatorio.");
        }
        if (partidoId == null) {
            throw new DatoInvalidoException("El partidoId de la anotación es obligatorio.");
        }
        if (equipoId == null) {
            throw new DatoInvalidoException("El equipoId de la anotación es obligatorio.");
        }
        if (tipo == null) {
            throw new DatoInvalidoException("El tipo de anotación es obligatorio.");
        }

        if (tipo == TipoAnotacion.TOUCHDOWN || tipo == TipoAnotacion.SAFETY) {
            if (touchdownOrigenId != null) {
                throw new AnotacionInvalidaException(
                        "Una anotación de tipo " + tipo + " no debe tener touchdown de origen asociado.");
            }
        } else if (tipo == TipoAnotacion.CONVERSION_1 || tipo == TipoAnotacion.CONVERSION_2) {
            if (touchdownOrigenId == null) {
                throw new AnotacionInvalidaException(
                        "Una conversión debe hacer referencia a un touchdown de origen.");
            }
        }

        this.id = id;
        this.partidoId = partidoId;
        this.equipoId = equipoId;
        this.tipo = tipo;
        this.touchdownOrigenId = touchdownOrigenId;
    }

    public UUID getId() {
        return id;
    }

    public UUID getPartidoId() {
        return partidoId;
    }

    public UUID getEquipoId() {
        return equipoId;
    }

    public TipoAnotacion getTipo() {
        return tipo;
    }

    public UUID getTouchdownOrigenId() {
        return touchdownOrigenId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Anotacion anotacion)) return false;
        return Objects.equals(id, anotacion.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}