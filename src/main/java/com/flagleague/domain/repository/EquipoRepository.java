package com.flagleague.domain.repository;

import com.flagleague.domain.model.Equipo;

public interface EquipoRepository extends Repository<Equipo> {
    boolean existeNombre(String nombre);
}