package com.flagleague.application.service;

import com.flagleague.domain.model.Inscripcion;
import com.flagleague.domain.repository.InscripcionRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

// repositorio en memoria solo para las pruebas
public class InscripcionRepoPrueba implements InscripcionRepository {

    private List<Inscripcion> lista = new ArrayList<>();

    @Override
    public Inscripcion guardar(Inscripcion entidad) {
        eliminar(entidad.getId());
        lista.add(entidad);
        return entidad;
    }

    @Override
    public Optional<Inscripcion> buscarPorId(UUID id) {
        for (Inscripcion x : lista) {
            if (x.getId().equals(id)) {
                return Optional.of(x);
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Inscripcion> listar() {
        return new ArrayList<>(lista);
    }

    @Override
    public void eliminar(UUID id) {
        lista.removeIf(x -> x.getId().equals(id));
    }

    @Override
    public List<Inscripcion> buscarPorTorneo(UUID torneoId) {
        List<Inscripcion> res = new ArrayList<>();
        for (Inscripcion x : lista) {
            if (x.getTorneoId().equals(torneoId)) {
                res.add(x);
            }
        }
        return res;
    }

    @Override
    public boolean existe(UUID torneoId, UUID equipoId) {
        for (Inscripcion x : lista) {
            if (x.getTorneoId().equals(torneoId) && x.getEquipoId().equals(equipoId)) {
                return true;
            }
        }
        return false;
    }
}
