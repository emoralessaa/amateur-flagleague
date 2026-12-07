package com.flagleague.domain.model;

import com.flagleague.domain.enums.EstadoTorneo;
import com.flagleague.domain.enums.FormatoTorneo;
import com.flagleague.domain.enums.Modalidad;
import com.flagleague.domain.rules.DatoInvalidoException;
import com.flagleague.domain.rules.ReglaNegocioException;
import java.util.Objects;
import java.util.UUID;

public class Torneo {

    private final UUID id;
    private final UUID temporadaId;
    private final UUID categoriaId;
    private final Modalidad modalidad;
    private final FormatoTorneo formato;
    private EstadoTorneo estado;
    private ConfiguracionTorneo configuracion;
    private ReglamentoAnotaciones reglamento;

    public Torneo(UUID temporadaId, UUID categoriaId, Modalidad modalidad, FormatoTorneo formato) {
        this(UUID.randomUUID(), temporadaId, categoriaId, modalidad, formato,
                new ConfiguracionTorneo(), new ReglamentoAnotaciones());
    }

    public Torneo(UUID temporadaId, UUID categoriaId, Modalidad modalidad, FormatoTorneo formato,
                  ConfiguracionTorneo configuracion) {
        this(UUID.randomUUID(), temporadaId, categoriaId, modalidad, formato,
                configuracion, new ReglamentoAnotaciones());
    }

    public Torneo(UUID id, UUID temporadaId, UUID categoriaId, Modalidad modalidad, FormatoTorneo formato,
                  ConfiguracionTorneo configuracion, ReglamentoAnotaciones reglamento) {
        if (id == null) {
            throw new DatoInvalidoException("El id del torneo es obligatorio.");
        }
        if (temporadaId == null) {
            throw new DatoInvalidoException("La temporadaId del torneo es obligatoria.");
        }
        if (categoriaId == null) {
            throw new DatoInvalidoException("La categoriaId del torneo es obligatoria.");
        }
        if (modalidad == null) {
            throw new DatoInvalidoException("La modalidad del torneo es obligatoria.");
        }
        if (formato == null) {
            throw new DatoInvalidoException("El formato del torneo es obligatorio.");
        }
        if (configuracion == null) {
            throw new DatoInvalidoException("La configuración del torneo es obligatoria.");
        }
        if (reglamento == null) {
            throw new DatoInvalidoException("El reglamento de anotaciones es obligatorio.");
        }
        this.id = id;
        this.temporadaId = temporadaId;
        this.categoriaId = categoriaId;
        this.modalidad = modalidad;
        this.formato = formato;
        this.estado = EstadoTorneo.BORRADOR;
        this.configuracion = configuracion;
        this.reglamento = reglamento;
    }

    public void iniciar() {
        if (estado != EstadoTorneo.BORRADOR) {
            throw new ReglaNegocioException("Solo se puede iniciar un torneo en estado BORRADOR.");
        }
        this.estado = EstadoTorneo.EN_CURSO;
    }

    public void finalizar() {
        if (estado != EstadoTorneo.EN_CURSO) {
            throw new ReglaNegocioException("Solo se puede finalizar un torneo que esté EN_CURSO.");
        }
        this.estado = EstadoTorneo.FINALIZADO;
    }

    public void actualizarConfiguracion(ConfiguracionTorneo nuevaConfiguracion) {
        if (estado == EstadoTorneo.FINALIZADO) {
            throw new ReglaNegocioException("No se puede modificar la configuración de un torneo finalizado.");
        }
        if (nuevaConfiguracion == null) {
            throw new DatoInvalidoException("La configuración del torneo no puede ser nula.");
        }
        this.configuracion = nuevaConfiguracion;
    }

    public void actualizarReglamento(ReglamentoAnotaciones nuevoReglamento) {
        if (estado == EstadoTorneo.FINALIZADO) {
            throw new ReglaNegocioException("No se puede modificar el reglamento de un torneo finalizado.");
        }
        if (nuevoReglamento == null) {
            throw new DatoInvalidoException("El reglamento de anotaciones no puede ser nulo.");
        }
        this.reglamento = nuevoReglamento;
    }

    public UUID getId() {
        return id;
    }

    public UUID getTemporadaId() {
        return temporadaId;
    }

    public UUID getCategoriaId() {
        return categoriaId;
    }

    public Modalidad getModalidad() {
        return modalidad;
    }

    public FormatoTorneo getFormato() {
        return formato;
    }

    public EstadoTorneo getEstado() {
        return estado;
    }

    public ConfiguracionTorneo getConfiguracion() {
        return configuracion;
    }

    public ReglamentoAnotaciones getReglamento() {
        return reglamento;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Torneo torneo)) return false;
        return Objects.equals(id, torneo.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
