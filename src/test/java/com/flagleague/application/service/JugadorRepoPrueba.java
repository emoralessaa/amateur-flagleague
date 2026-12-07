package com.flagleague.application.service;

import com.flagleague.domain.model.Jugador;
import com.flagleague.domain.repository.JugadorRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

// repositorio en memoria solo para las pruebas
public class JugadorRepoPrueba implements JugadorRepository {

    private List<Jugador> lista = new ArrayList<>();

    @Override
    public Jugador guardar(Jugador entidad) {
        eliminar(entidad.getId());
        lista.add(entidad);
        return entidad;
    }

    @Override
    public Optional<Jugador> buscarPorId(UUID id) {
        for (Jugador x : lista) {
            if (x.getId().equals(id)) {
                return Optional.of(x);
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Jugador> listar() {
        return new ArrayList<>(lista);
    }

    @Override
    public void eliminar(UUID id) {
        lista.removeIf(x -> x.getId().equals(id));
    }

    @Override
    public List<Jugador> buscarPorEquipo(UUID equipoId) {
        List<Jugador> res = new ArrayList<>();
        for (Jugador x : lista) {
            if (x.getEquipoId().equals(equipoId)) {
                res.add(x);
            }
        }
        return res;
    }
}
