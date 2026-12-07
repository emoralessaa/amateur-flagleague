package com.flagleague.application.service;

import com.flagleague.domain.model.Temporada;
import com.flagleague.domain.repository.TemporadaRepository;
import com.flagleague.domain.rules.ReglaNegocioException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class TemporadaService {

    private TemporadaRepository temporadaRepository;

    public TemporadaService(TemporadaRepository temporadaRepository) {
        this.temporadaRepository = temporadaRepository;
    }

    public Temporada crearTemporada(String nombre, LocalDate inicio, LocalDate fin) {
        // el constructor ya revisa que inicio no sea despues de fin
        Temporada temporada = new Temporada(nombre, inicio, fin);
        temporadaRepository.guardar(temporada);
        return temporada;
    }

    public List<Temporada> listarTemporadas() {
        return temporadaRepository.listar();
    }

    public Temporada buscarTemporada(UUID id) {
        Optional<Temporada> temporada = temporadaRepository.buscarPorId(id);
        if (temporada.isEmpty()) {
            throw new ReglaNegocioException("La temporada no existe");
        }
        return temporada.get();
    }

    public Temporada actualizarTemporada(UUID id, String nombre, LocalDate inicio, LocalDate fin) {
        Temporada temporada = buscarTemporada(id);
        temporada.actualizarDatos(nombre, inicio, fin);
        temporadaRepository.guardar(temporada);
        return temporada;
    }
}
