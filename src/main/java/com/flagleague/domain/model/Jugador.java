package com.flagleague.domain.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

import com.flagleague.domain.enums.Rama;
import com.flagleague.domain.rules.DatoInvalidoException;

public class Jugador {

    private final UUID id;
    private UUID equipoId;
    private String nombre;
    private LocalDate fechaNacimiento;
    private Rama ramaRegistro;
    private boolean activo;

    public Jugador(UUID equipoId, String nombre, LocalDate fechaNacimiento, Rama ramaRegistro) {
        this(UUID.randomUUID(), equipoId, nombre, fechaNacimiento, ramaRegistro, true);
    }

    public Jugador(UUID id, UUID equipoId, String nombre, LocalDate fechaNacimiento,
                   Rama ramaRegistro, boolean activo) {
        if (id == null) {
            throw new DatoInvalidoException("El id del jugador es obligatorio.");
        }
        this.id = id;
        asignarEquipo(equipoId);
        actualizarDatos(nombre, fechaNacimiento, ramaRegistro);
        this.activo = activo;
    }

    public final void actualizarDatos(String nombre, LocalDate fechaNacimiento, Rama ramaRegistro) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new DatoInvalidoException("El nombre del jugador es obligatorio.");
        }
        if (fechaNacimiento == null) {
            throw new DatoInvalidoException("La fecha de nacimiento del jugador es obligatoria.");
        }
        if (fechaNacimiento.isAfter(LocalDate.now())) {
            throw new DatoInvalidoException("La fecha de nacimiento no puede ser futura.");
        }
        if (ramaRegistro == null) {
            throw new DatoInvalidoException("La rama de registro del jugador es obligatoria.");
        }
        this.nombre = nombre.trim();
        this.fechaNacimiento = fechaNacimiento;
        this.ramaRegistro = ramaRegistro;
    }

    public final void asignarEquipo(UUID equipoId) {
        if (equipoId == null) {
            throw new DatoInvalidoException("El equipoId del jugador es obligatorio.");
        }
        this.equipoId = equipoId;
    }

    public void activar() {
        this.activo = true;
    }

    public void desactivar() {
        this.activo = false;
    }

    public UUID getId() {
        return id;
    }

    public UUID getEquipoId() {
        return equipoId;
    }

    public String getNombre() {
        return nombre;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public Rama getRamaRegistro() {
        return ramaRegistro;
    }

    public boolean isActivo() {
        return activo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Jugador jugador)) return false;
        return Objects.equals(id, jugador.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
