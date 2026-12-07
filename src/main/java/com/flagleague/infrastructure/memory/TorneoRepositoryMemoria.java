package com.flagleague.infrastructure.memory;

import com.flagleague.domain.model.Torneo;
import com.flagleague.domain.repository.*;
import com.flagleague.domain.rules.ReglaNegocioException;
import java.util.UUID;

public class TorneoRepositoryMemoria extends RepositorioMemoriaBase<Torneo> implements TorneoRepository {
    private final InscripcionRepository inscripcionRepository;
    private final PartidoRepository partidoRepository;

    public TorneoRepositoryMemoria() {
        this(null, null);
    }

    public TorneoRepositoryMemoria(InscripcionRepository inscripcionRepo, PartidoRepository partidoRepo) {
        super(Torneo::getId, "Torneo");
        this.inscripcionRepository = inscripcionRepo;
        this.partidoRepository = partidoRepo;
    }

    @Override
    protected void validarAntesDeEliminar(UUID id) {
        if (inscripcionRepository != null && !inscripcionRepository.buscarPorTorneo(id).isEmpty()) {
            throw new ReglaNegocioException("No se puede eliminar el torneo porque tiene inscripciones activas.");
        }
        if (partidoRepository != null && !partidoRepository.buscarPorTorneo(id).isEmpty()) {
            throw new ReglaNegocioException("No se puede eliminar el torneo porque tiene partidos registrados.");
        }
    }
}
