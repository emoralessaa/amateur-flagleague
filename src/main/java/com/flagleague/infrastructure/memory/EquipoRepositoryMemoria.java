package com.flagleague.infrastructure.memory;

import com.flagleague.domain.model.Equipo;
import com.flagleague.domain.repository.*;
import com.flagleague.domain.rules.ReglaNegocioException;
import java.util.Locale;
import java.util.UUID;

public class EquipoRepositoryMemoria extends RepositorioMemoriaBase<Equipo> implements EquipoRepository {
    private final JugadorRepository jugadorRepository;
    private final InscripcionRepository inscripcionRepository;
    private final PartidoRepository partidoRepository;

    public EquipoRepositoryMemoria() {
        this(null, null, null);
    }

    public EquipoRepositoryMemoria(JugadorRepository jugadorRepo, InscripcionRepository inscripcionRepo, PartidoRepository partidoRepo) {
        super(Equipo::getId, "Equipo");
        this.jugadorRepository = jugadorRepo;
        this.inscripcionRepository = inscripcionRepo;
        this.partidoRepository = partidoRepo;
    }

    @Override
    public boolean existeNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return false;
        }
        String normalizado = normalizar(nombre);
        return almacen.values().stream()
                .anyMatch(e -> normalizar(e.getNombre()).equals(normalizado));
    }

    @Override
    protected void validarAntesDeEliminar(UUID id) {
        if (jugadorRepository != null && !jugadorRepository.buscarPorEquipo(id).isEmpty()) {
            throw new ReglaNegocioException("No se puede eliminar el equipo porque tiene jugadores registrados.");
        }
        if (inscripcionRepository != null && inscripcionRepository.listar().stream().anyMatch(i -> id.equals(i.getEquipoId()))) {
            throw new ReglaNegocioException("No se puede eliminar el equipo porque tiene inscripciones históricas.");
        }
        if (partidoRepository != null && partidoRepository.listar().stream()
                .anyMatch(p -> id.equals(p.getEquipoLocalId()) || id.equals(p.getEquipoVisitanteId()))) {
            throw new ReglaNegocioException("No se puede eliminar el equipo porque participa en partidos registrados.");
        }
    }

    private String normalizar(String texto) {
        return texto.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }
}
