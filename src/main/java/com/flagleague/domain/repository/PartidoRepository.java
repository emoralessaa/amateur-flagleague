package com.flagleague.domain.repository;

import com.flagleague.domain.model.Partido;
import java.util.List;
import java.util.UUID;

public interface PartidoRepository extends Repository<Partido> {
    List<Partido> buscarPorTorneo(UUID torneoId);
}
