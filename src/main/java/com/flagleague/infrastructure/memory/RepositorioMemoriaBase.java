package com.flagleague.infrastructure.memory;

import com.flagleague.domain.repository.Repository;
import com.flagleague.domain.rules.DatoInvalidoException;
import java.util.*;
import java.util.function.Function;

public abstract class RepositorioMemoriaBase<T> implements Repository<T> {

    protected final Map<UUID, T> almacen = new LinkedHashMap<>();
    private final Function<T, UUID> extractorId;
    private final String nombreEntidad;

    protected RepositorioMemoriaBase(Function<T, UUID> extractorId, String nombreEntidad) {
        if (extractorId == null) {
            throw new DatoInvalidoException("El extractor de identificador es obligatorio.");
        }
        this.extractorId = extractorId;
        this.nombreEntidad = nombreEntidad;
    }

    @Override
    public T guardar(T entidad) {
        if (entidad == null) {
            throw new DatoInvalidoException("No se puede guardar una entidad nula de tipo " + nombreEntidad + ".");
        }
        UUID id = extractorId.apply(entidad);
        if (id == null) {
            throw new DatoInvalidoException("El identificador UUID de " + nombreEntidad + " no puede ser nulo.");
        }
        validarAntesDeGuardar(entidad, id);
        almacen.put(id, entidad);
        return entidad;
    }

    protected void validarAntesDeGuardar(T entidad, UUID id) {}

    @Override
    public Optional<T> buscarPorId(UUID id) {
        if (id == null) {
            throw new DatoInvalidoException("El identificador UUID para búsqueda no puede ser nulo.");
        }
        return Optional.ofNullable(almacen.get(id));
    }

    @Override
    public List<T> listar() {
        return new ArrayList<>(almacen.values());
    }

    @Override
    public void eliminar(UUID id) {
        if (id == null) {
            throw new DatoInvalidoException("El identificador UUID para eliminación no puede ser nulo.");
        }
        validarAntesDeEliminar(id);
        almacen.remove(id);
    }

    protected void validarAntesDeEliminar(UUID id) {}

    public void limpiar() {
        almacen.clear();
    }
}
