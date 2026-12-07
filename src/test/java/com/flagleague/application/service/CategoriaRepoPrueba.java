package com.flagleague.application.service;

import com.flagleague.domain.model.Categoria;
import com.flagleague.domain.repository.CategoriaRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

// repositorio en memoria solo para las pruebas
public class CategoriaRepoPrueba implements CategoriaRepository {

    private List<Categoria> lista = new ArrayList<>();

    @Override
    public Categoria guardar(Categoria entidad) {
        eliminar(entidad.getId());
        lista.add(entidad);
        return entidad;
    }

    @Override
    public Optional<Categoria> buscarPorId(UUID id) {
        for (Categoria x : lista) {
            if (x.getId().equals(id)) {
                return Optional.of(x);
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Categoria> listar() {
        return new ArrayList<>(lista);
    }

    @Override
    public void eliminar(UUID id) {
        lista.removeIf(x -> x.getId().equals(id));
    }
}
