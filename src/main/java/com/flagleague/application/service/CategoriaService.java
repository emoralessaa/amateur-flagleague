package com.flagleague.application.service;

import com.flagleague.domain.enums.Rama;
import com.flagleague.domain.model.Categoria;
import com.flagleague.domain.repository.CategoriaRepository;
import com.flagleague.domain.rules.ReglaNegocioException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class CategoriaService {

    private CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    public Categoria crearCategoria(String nombre, Rama rama, int edadMin, int edadMax) {
        // el constructor revisa la rama y que edadMin no sea mayor que edadMax
        Categoria categoria = new Categoria(nombre, rama, edadMin, edadMax);
        categoriaRepository.guardar(categoria);
        return categoria;
    }

    public List<Categoria> listarCategorias() {
        return categoriaRepository.listar();
    }

    public Categoria buscarCategoria(UUID id) {
        Optional<Categoria> categoria = categoriaRepository.buscarPorId(id);
        if (categoria.isEmpty()) {
            throw new ReglaNegocioException("La categoria no existe");
        }
        return categoria.get();
    }

    public Categoria actualizarCategoria(UUID id, String nombre, Rama rama, int edadMin, int edadMax) {
        Categoria categoria = buscarCategoria(id);
        categoria.actualizarDatos(nombre, rama, edadMin, edadMax);
        categoriaRepository.guardar(categoria);
        return categoria;
    }
}
