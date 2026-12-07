package com.flagleague.domain.repository;

import com.flagleague.domain.model.Inscripcion;
import java.util.List;
import java.util.UUID;

public interface InscripcionRepository extends Repository<Inscripcion> {
    List<Inscripcion> buscarPorTorneo(UUID torneoId);
    boolean existe(UUID torneoId, UUID equipoId);
}
