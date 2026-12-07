package com.flagleague.application.service;

import com.flagleague.domain.model.Equipo;
import com.flagleague.domain.model.Inscripcion;
import com.flagleague.domain.model.Partido;
import com.flagleague.domain.repository.EquipoRepository;
import com.flagleague.domain.repository.InscripcionRepository;
import com.flagleague.domain.repository.PartidoRepository;
import com.flagleague.domain.rules.ReglaNegocioException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class EquipoService {

    private EquipoRepository equipoRepository;
    private InscripcionRepository inscripcionRepository;
    private PartidoRepository partidoRepository;

    public EquipoService(EquipoRepository equipoRepository, InscripcionRepository inscripcionRepository,
                         PartidoRepository partidoRepository) {
        this.equipoRepository = equipoRepository;
        this.inscripcionRepository = inscripcionRepository;
        this.partidoRepository = partidoRepository;
    }

    public Equipo crearEquipo(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ReglaNegocioException("Escribe el nombre del equipo");
        }
        if (equipoRepository.existeNombre(nombre.trim())) {
            throw new ReglaNegocioException("Ya existe un equipo con ese nombre");
        }
        Equipo equipo = new Equipo(nombre);
        equipoRepository.guardar(equipo);
        return equipo;
    }

    public List<Equipo> listarEquipos() {
        return equipoRepository.listar();
    }

    public Equipo buscarEquipo(UUID id) {
        Optional<Equipo> equipo = equipoRepository.buscarPorId(id);
        if (equipo.isEmpty()) {
            throw new ReglaNegocioException("El equipo no existe");
        }
        return equipo.get();
    }

    public Equipo cambiarNombre(UUID id, String nuevoNombre) {
        Equipo equipo = buscarEquipo(id);
        if (!equipo.getNombre().equalsIgnoreCase(nuevoNombre) && equipoRepository.existeNombre(nuevoNombre)) {
            throw new ReglaNegocioException("Ya existe un equipo con ese nombre");
        }
        equipo.cambiarNombre(nuevoNombre);
        equipoRepository.guardar(equipo);
        return equipo;
    }

    // si el equipo ya jugo o se inscribio no se borra, solo se desactiva
    public boolean darDeBaja(UUID id) {
        Equipo equipo = buscarEquipo(id);
        if (tieneHistorial(id)) {
            equipo.desactivar();
            equipoRepository.guardar(equipo);
            return false;
        }
        equipoRepository.eliminar(id);
        return true;
    }

    public boolean tieneHistorial(UUID equipoId) {
        for (Inscripcion i : inscripcionRepository.listar()) {
            if (i.getEquipoId().equals(equipoId)) {
                return true;
            }
        }
        for (Partido p : partidoRepository.listar()) {
            if (p.getEquipoLocalId().equals(equipoId) || p.getEquipoVisitanteId().equals(equipoId)) {
                return true;
            }
        }
        return false;
    }
}
