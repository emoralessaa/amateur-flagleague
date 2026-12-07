package com.flagleague.application.service;

import com.flagleague.domain.model.Equipo;
import com.flagleague.domain.repository.EquipoRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

// repositorio en memoria solo para las pruebas
public class EquipoRepoPrueba implements EquipoRepository {

    private List<Equipo> lista = new ArrayList<>();

    @Override
    public Equipo guardar(Equipo entidad) {
        eliminar(entidad.getId());
        lista.add(entidad);
        return entidad;
    }

    @Override
    public Optional<Equipo> buscarPorId(UUID id) {
        for (Equipo x : lista) {
            if (x.getId().equals(id)) {
                return Optional.of(x);
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Equipo> listar() {
        return new ArrayList<>(lista);
    }

    @Override
    public void eliminar(UUID id) {
        lista.removeIf(x -> x.getId().equals(id));
    }

    @Override
    public boolean existeNombre(String nombre) {
        for (Equipo x : lista) {
            if (x.getNombre().equalsIgnoreCase(nombre)) {
                return true;
            }
        }
        return false;
    }
}
