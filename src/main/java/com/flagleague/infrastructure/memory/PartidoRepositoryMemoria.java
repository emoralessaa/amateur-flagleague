package com.flagleague.infrastructure.memory;

import com.flagleague.domain.model.Partido;
import com.flagleague.domain.repository.PartidoRepository;
import com.flagleague.domain.rules.DatoInvalidoException;
import java.util.*;

public class PartidoRepositoryMemoria extends RepositorioMemoriaBase<Partido> implements PartidoRepository {
    public PartidoRepositoryMemoria() {
        super(Partido::getId, "Partido");
    }

    @Override
    public List<Partido> buscarPorTorneo(UUID torneoId) {
        if (torneoId == null) {
            throw new DatoInvalidoException("El torneoId para búsqueda no puede ser nulo.");
        }
        List<Partido> resultado = new ArrayList<>();
        for (Partido partido : almacen.values()) {
            if (torneoId.equals(partido.getTorneoId())) {
                resultado.add(partido);
            }
        }
        return resultado;
    }
}
