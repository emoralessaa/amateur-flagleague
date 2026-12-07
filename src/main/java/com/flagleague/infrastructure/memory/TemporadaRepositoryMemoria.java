package com.flagleague.infrastructure.memory;

import com.flagleague.domain.model.Temporada;
import com.flagleague.domain.repository.TemporadaRepository;

public class TemporadaRepositoryMemoria extends RepositorioMemoriaBase<Temporada> implements TemporadaRepository {
    public TemporadaRepositoryMemoria() {
        super(Temporada::getId, "Temporada");
    }
}
