package com.flagleague.infrastructure.memory;

import com.flagleague.domain.model.Categoria;
import com.flagleague.domain.repository.CategoriaRepository;

public class CategoriaRepositoryMemoria extends RepositorioMemoriaBase<Categoria> implements CategoriaRepository {
    public CategoriaRepositoryMemoria() {
        super(Categoria::getId, "Categoria");
    }
}
