package com.flagleague.application.service;

import com.flagleague.domain.model.Torneo;
import com.flagleague.domain.repository.TorneoRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

// repositorio en memoria solo para las pruebas
public class TorneoRepoPrueba implements TorneoRepository {

    private List<Torneo> lista = new ArrayList<>();

    @Override
    public Torneo guardar(Torneo entidad) {
        eliminar(entidad.getId());
        lista.add(entidad);
        return entidad;
    }

    @Override
    public Optional<Torneo> buscarPorId(UUID id) {
        for (Torneo x : lista) {
            if (x.getId().equals(id)) {
                return Optional.of(x);
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Torneo> listar() {
        return new ArrayList<>(lista);
    }

    @Override
    public void eliminar(UUID id) {
        lista.removeIf(x -> x.getId().equals(id));
    }
}
