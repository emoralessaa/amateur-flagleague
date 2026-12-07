package com.flagleague.domain.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

import com.flagleague.domain.rules.DatoInvalidoException;

public class Temporada {

    private final UUID id;
    private String nombre;
    private LocalDate inicio;
    private LocalDate fin;

    public Temporada(String nombre, LocalDate inicio, LocalDate fin) {
        this(UUID.randomUUID(), nombre, inicio, fin);
    }

    public Temporada(UUID id, String nombre, LocalDate inicio, LocalDate fin) {
        if (id == null) {
            throw new DatoInvalidoException("El id de la temporada es obligatorio.");
        }
        this.id = id;
        actualizarDatos(nombre, inicio, fin);
    }

    public final void actualizarDatos(String nombre, LocalDate inicio, LocalDate fin) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new DatoInvalidoException("El nombre de la temporada es obligatorio.");
        }
        if (inicio == null || fin == null) {
            throw new DatoInvalidoException("Las fechas de inicio y fin de la temporada son obligatorias.");
        }
        if (inicio.isAfter(fin)) {
            throw new DatoInvalidoException("La fecha de inicio de la temporada no puede ser posterior a la fecha de fin.");
        }
        this.nombre = nombre.trim();
        this.inicio = inicio;
        this.fin = fin;
    }

    public UUID getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public LocalDate getInicio() {
        return inicio;
    }

    public LocalDate getFin() {
        return fin;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Temporada temporada)) return false;
        return Objects.equals(id, temporada.id);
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
