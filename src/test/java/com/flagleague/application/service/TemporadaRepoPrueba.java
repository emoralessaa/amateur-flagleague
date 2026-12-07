package com.flagleague.application.service;

import com.flagleague.domain.model.Temporada;
import com.flagleague.domain.repository.TemporadaRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

// repositorio en memoria solo para las pruebas
public class TemporadaRepoPrueba implements TemporadaRepository {

    private List<Temporada> lista = new ArrayList<>();

    @Override
    public Temporada guardar(Temporada entidad) {
        eliminar(entidad.getId());
        lista.add(entidad);
        return entidad;
    }

    @Override
    public Optional<Temporada> buscarPorId(UUID id) {
        for (Temporada x : lista) {
            if (x.getId().equals(id)) {
                return Optional.of(x);
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Temporada> listar() {
        return new ArrayList<>(lista);
    }

    @Override
    public void eliminar(UUID id) {
        lista.removeIf(x -> x.getId().equals(id));
    }
}
