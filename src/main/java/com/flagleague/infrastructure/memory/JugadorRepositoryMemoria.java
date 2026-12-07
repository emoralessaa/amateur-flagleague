package com.flagleague.infrastructure.memory;

import com.flagleague.domain.model.Jugador;
import com.flagleague.domain.repository.JugadorRepository;
import com.flagleague.domain.rules.DatoInvalidoException;
import java.util.*;

public class JugadorRepositoryMemoria extends RepositorioMemoriaBase<Jugador> implements JugadorRepository {
    public JugadorRepositoryMemoria() {
        super(Jugador::getId, "Jugador");
    }

    @Override
    public List<Jugador> buscarPorEquipo(UUID equipoId) {
        if (equipoId == null) {
            throw new DatoInvalidoException("El equipoId para búsqueda no puede ser nulo.");
        }
        List<Jugador> resultado = new ArrayList<>();
        for (Jugador jugador : almacen.values()) {
            if (equipoId.equals(jugador.getEquipoId())) {
                resultado.add(jugador);
            }
        }
        return resultado;
    }
}
