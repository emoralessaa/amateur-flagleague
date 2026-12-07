package com.flagleague.domain.repository;

import com.flagleague.domain.model.Jugador;
import java.util.List;
import java.util.UUID;

public interface JugadorRepository extends Repository<Jugador> {
    List<Jugador> buscarPorEquipo(UUID equipoId);
}