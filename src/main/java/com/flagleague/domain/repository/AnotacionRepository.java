package com.flagleague.domain.repository;

import com.flagleague.domain.model.Anotacion;
import java.util.List;
import java.util.UUID;

public interface AnotacionRepository extends Repository<Anotacion> {
    List<Anotacion> buscarPorPartido(UUID partidoId);
}
