package com.flagleague.domain.model;

import com.flagleague.domain.enums.EstadoPartido;
import com.flagleague.domain.enums.Etapa;
import com.flagleague.domain.rules.DatoInvalidoException;
import com.flagleague.domain.rules.ReglaNegocioException;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class Partido {

    private final UUID id;
    private final UUID torneoId;
    private final UUID equipoLocalId;
    private final UUID equipoVisitanteId;
    private LocalDateTime fechaHora;
    private int jornada;
    private final Etapa etapa;
    private EstadoPartido estado;
    private UUID ganadorDesempateId;
    private String motivoDesempate;

    public Partido(UUID torneoId, UUID equipoLocalId, UUID equipoVisitanteId,
                   LocalDateTime fechaHora, int jornada, Etapa etapa) {
        this(UUID.randomUUID(), torneoId, equipoLocalId, equipoVisitanteId, fechaHora, jornada, etapa);
    }

    public Partido(UUID id, UUID torneoId, UUID equipoLocalId, UUID equipoVisitanteId,
                   LocalDateTime fechaHora, int jornada, Etapa etapa) {
        if (id == null) {
            throw new DatoInvalidoException("El id del partido es obligatorio.");
        }
        if (torneoId == null) {
            throw new DatoInvalidoException("El torneoId del partido es obligatorio.");
        }
        if (equipoLocalId == null || equipoVisitanteId == null) {
            throw new DatoInvalidoException("Los equipos local y visitante son obligatorios.");
        }
        if (equipoLocalId.equals(equipoVisitanteId)) {
            throw new DatoInvalidoException("Un equipo no puede jugar contra sí mismo.");
        }
        if (jornada < 0) {
            throw new DatoInvalidoException("La jornada no puede ser negativa.");
        }
        if (etapa == null) {
            throw new DatoInvalidoException("La etapa del partido es obligatoria.");
        }
        this.id = id;
        this.torneoId = torneoId;
        this.equipoLocalId = equipoLocalId;
        this.equipoVisitanteId = equipoVisitanteId;
        this.fechaHora = fechaHora;
        this.jornada = jornada;
        this.etapa = etapa;
        this.estado = EstadoPartido.PROGRAMADO;
    }

    public void reprogramar(LocalDateTime nuevaFechaHora) {
        if (estado != EstadoPartido.PROGRAMADO) {
            throw new ReglaNegocioException("Solo se puede reprogramar un partido que sigue PROGRAMADO.");
        }
        this.fechaHora = nuevaFechaHora;
    }

    public void iniciar() {
        if (estado != EstadoPartido.PROGRAMADO) {
            throw new ReglaNegocioException("Solo se puede iniciar un partido en estado PROGRAMADO.");
        }
        this.estado = EstadoPartido.EN_CURSO;
    }

    public void finalizar() {
        if (estado != EstadoPartido.EN_CURSO) {
            throw new ReglaNegocioException("Solo se puede finalizar un partido que esté EN_CURSO.");
        }
        this.estado = EstadoPartido.FINALIZADO;
    }

    public void finalizar(UUID ganadorDesempateId, String motivoDesempate) {
        if (estado != EstadoPartido.EN_CURSO) {
            throw new ReglaNegocioException("Solo se puede finalizar un partido que esté EN_CURSO.");
        }
        if (ganadorDesempateId != null) {
            if (!ganadorDesempateId.equals(equipoLocalId) && !ganadorDesempateId.equals(equipoVisitanteId)) {
                throw new DatoInvalidoException("El ganador del desempate debe ser uno de los dos equipos del partido.");
            }
            if (motivoDesempate == null || motivoDesempate.trim().isEmpty()) {
                throw new DatoInvalidoException("Debe registrarse una justificación obligatoria para el desempate externo.");
            }
            this.ganadorDesempateId = ganadorDesempateId;
            this.motivoDesempate = motivoDesempate.trim();
        }
        this.estado = EstadoPartido.FINALIZADO;
    }

    public UUID getId() {
        return id;
    }

    public UUID getTorneoId() {
        return torneoId;
    }

    public UUID getEquipoLocalId() {
        return equipoLocalId;
    }

    public UUID getEquipoVisitanteId() {
        return equipoVisitanteId;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public int getJornada() {
        return jornada;
    }

    public Etapa getEtapa() {
        return etapa;
    }

    public EstadoPartido getEstado() {
        return estado;
    }

    public UUID getGanadorDesempateId() {
        return ganadorDesempateId;
    }

    public String getMotivoDesempate() {
        return motivoDesempate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Partido partido)) return false;
        return Objects.equals(id, partido.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
