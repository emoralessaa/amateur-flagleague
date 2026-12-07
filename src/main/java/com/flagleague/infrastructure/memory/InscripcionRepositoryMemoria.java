package com.flagleague.infrastructure.memory;

import com.flagleague.domain.model.Inscripcion;
import com.flagleague.domain.repository.InscripcionRepository;
import com.flagleague.domain.rules.DatoInvalidoException;
import com.flagleague.domain.rules.ReglaNegocioException;
import java.util.*;

public class InscripcionRepositoryMemoria extends RepositorioMemoriaBase<Inscripcion> implements InscripcionRepository {
    public InscripcionRepositoryMemoria() {
        super(Inscripcion::getId, "Inscripcion");
    }

    @Override
    protected void validarAntesDeGuardar(Inscripcion inscripcion, UUID id) {
        for (Inscripcion existente : almacen.values()) {
            boolean mismoPar = existente.getTorneoId().equals(inscripcion.getTorneoId())
                    && existente.getEquipoId().equals(inscripcion.getEquipoId());
            if (mismoPar && !existente.getId().equals(id)) {
                throw new ReglaNegocioException("El equipo ya se encuentra inscrito en este torneo.");
            }
        }
    }

    @Override
    public List<Inscripcion> buscarPorTorneo(UUID torneoId) {
        if (torneoId == null) {
            throw new DatoInvalidoException("El torneoId para búsqueda no puede ser nulo.");
        }
        List<Inscripcion> resultado = new ArrayList<>();
        for (Inscripcion inscripcion : almacen.values()) {
            if (torneoId.equals(inscripcion.getTorneoId())) {
                resultado.add(inscripcion);
            }
        }
        return resultado;
    }

    @Override
    public boolean existe(UUID torneoId, UUID equipoId) {
        if (torneoId == null || equipoId == null) {
            throw new DatoInvalidoException("Los identificadores torneoId y equipoId son obligatorios.");
        }
        return almacen.values().stream()
                .anyMatch(i -> torneoId.equals(i.getTorneoId()) && equipoId.equals(i.getEquipoId()));
    }
}
