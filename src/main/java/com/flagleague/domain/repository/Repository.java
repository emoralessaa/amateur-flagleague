package com.flagleague.domain.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface Repository<T> {
    T guardar(T entidad);
    Optional<T> buscarPorId(UUID id);
    List<T> listar();
    void eliminar(UUID id);
}