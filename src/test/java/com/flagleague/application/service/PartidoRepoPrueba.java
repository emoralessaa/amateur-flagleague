package com.flagleague.application.service;

import com.flagleague.domain.model.Partido;
import com.flagleague.domain.repository.PartidoRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

// repositorio en memoria solo para las pruebas
public class PartidoRepoPrueba implements PartidoRepository {

    private List<Partido> lista = new ArrayList<>();

    @Override
    public Partido guardar(Partido entidad) {
        eliminar(entidad.getId());
        lista.add(entidad);
        return entidad;
    }

    @Override
    public Optional<Partido> buscarPorId(UUID id) {
        for (Partido x : lista) {
            if (x.getId().equals(id)) {
                return Optional.of(x);
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Partido> listar() {
        return new ArrayList<>(lista);
    }

    @Override
    public void eliminar(UUID id) {
        lista.removeIf(x -> x.getId().equals(id));
    }

    @Override
    public List<Partido> buscarPorTorneo(UUID torneoId) {
        List<Partido> res = new ArrayList<>();
        for (Partido x : lista) {
            if (x.getTorneoId().equals(torneoId)) {
                res.add(x);
            }
        }
        return res;
    }
}
