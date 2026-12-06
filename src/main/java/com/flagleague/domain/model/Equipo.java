package com.flagleague.domain.model;

import java.util.Objects;
import java.util.UUID;

import com.flagleague.domain.rules.DatoInvalidoException;

public class Equipo {

    private final UUID id;
    private String nombre;
    private boolean activo;

    public Equipo(String nombre) {
        this(UUID.randomUUID(), nombre, true);
    }

    public Equipo(UUID id, String nombre, boolean activo) {
        if (id == null) {
            throw new DatoInvalidoException("El id del equipo es obligatorio.");
        }
        this.id = id;
        cambiarNombre(nombre);
        this.activo = activo;
    }

    public final void cambiarNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new DatoInvalidoException("El nombre del equipo es obligatorio.");
        }
        this.nombre = nombre.trim();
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

    public String getNombre() {
        return nombre;
    }

    public boolean isActivo() {
        return activo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Equipo equipo)) return false;
        return Objects.equals(id, equipo.id);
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