package com.flagleague.domain.model;

import java.util.Objects;
import java.util.UUID;

import com.flagleague.domain.enums.Rama;
import com.flagleague.domain.rules.DatoInvalidoException;

public class Categoria {

    private final UUID id;
    private String nombre;
    private Rama rama;
    private int edadMin;
    private int edadMax;

    public Categoria(String nombre, Rama rama, int edadMin, int edadMax) {
        this(UUID.randomUUID(), nombre, rama, edadMin, edadMax);
    }

    public Categoria(UUID id, String nombre, Rama rama, int edadMin, int edadMax) {
        if (id == null) {
            throw new DatoInvalidoException("El id de la categoría es obligatorio.");
        }
        this.id = id;
        actualizarDatos(nombre, rama, edadMin, edadMax);
    }

    public final void actualizarDatos(String nombre, Rama rama, int edadMin, int edadMax) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new DatoInvalidoException("El nombre de la categoría es obligatorio.");
        }
        if (rama == null) {
            throw new DatoInvalidoException("La rama de la categoría es obligatoria.");
        }
        if (edadMin < 0 || edadMax < 0) {
            throw new DatoInvalidoException("Las edades mínima y máxima no pueden ser negativas.");
        }
        if (edadMin > edadMax) {
            throw new DatoInvalidoException("La edad mínima no puede ser mayor que la edad máxima.");
        }
        this.nombre = nombre.trim();
        this.rama = rama;
        this.edadMin = edadMin;
        this.edadMax = edadMax;
    }

    public UUID getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public Rama getRama() {
        return rama;
    }

    public int getEdadMin() {
        return edadMin;
    }

    public int getEdadMax() {
        return edadMax;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Categoria categoria)) return false;
        return Objects.equals(id, categoria.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nombre + " (" + rama + ")";
    }
}
