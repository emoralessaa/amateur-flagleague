package com.flagleague.application.service;

import com.flagleague.domain.model.Anotacion;
import com.flagleague.domain.repository.AnotacionRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

// repositorio en memoria solo para las pruebas
public class AnotacionRepoPrueba implements AnotacionRepository {

    private List<Anotacion> lista = new ArrayList<>();

    @Override
    public Anotacion guardar(Anotacion entidad) {
        eliminar(entidad.getId());
        lista.add(entidad);
        return entidad;
    }

    @Override
    public Optional<Anotacion> buscarPorId(UUID id) {
        for (Anotacion x : lista) {
            if (x.getId().equals(id)) {
                return Optional.of(x);
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Anotacion> listar() {
        return new ArrayList<>(lista);
    }

    @Override
    public void eliminar(UUID id) {
        lista.removeIf(x -> x.getId().equals(id));
    }

    @Override
    public List<Anotacion> buscarPorPartido(UUID partidoId) {
        List<Anotacion> res = new ArrayList<>();
        for (Anotacion x : lista) {
            if (x.getPartidoId().equals(partidoId)) {
                res.add(x);
            }
        }
        return res;
    }
}
