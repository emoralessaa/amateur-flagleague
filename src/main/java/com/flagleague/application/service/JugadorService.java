package com.flagleague.application.service;

import com.flagleague.domain.enums.Rama;
import com.flagleague.domain.model.Jugador;
import com.flagleague.domain.repository.EquipoRepository;
import com.flagleague.domain.repository.JugadorRepository;
import com.flagleague.domain.rules.ReglaNegocioException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class JugadorService {

    private JugadorRepository jugadorRepository;
    private EquipoRepository equipoRepository;

    public JugadorService(JugadorRepository jugadorRepository, EquipoRepository equipoRepository) {
        this.jugadorRepository = jugadorRepository;
        this.equipoRepository = equipoRepository;
    }

    public Jugador registrarJugador(UUID equipoId, String nombre, LocalDate nacimiento, Rama rama) {
        if (equipoId == null || equipoRepository.buscarPorId(equipoId).isEmpty()) {
            throw new ReglaNegocioException("El equipo no existe");
        }
        Jugador jugador = new Jugador(equipoId, nombre, nacimiento, rama);
        jugadorRepository.guardar(jugador);
        return jugador;
    }

    public List<Jugador> listarPorEquipo(UUID equipoId) {
        return jugadorRepository.buscarPorEquipo(equipoId);
    }

    public Jugador buscarJugador(UUID id) {
        Optional<Jugador> jugador = jugadorRepository.buscarPorId(id);
        if (jugador.isEmpty()) {
            throw new ReglaNegocioException("El jugador no existe");
        }
        return jugador.get();
    }

    public Jugador actualizarJugador(UUID id, String nombre, LocalDate nacimiento, Rama rama) {
        Jugador jugador = buscarJugador(id);
        jugador.actualizarDatos(nombre, nacimiento, rama);
        jugadorRepository.guardar(jugador);
        return jugador;
    }

    // los jugadores no se borran, solo se desactivan
    public Jugador desactivarJugador(UUID id) {
        Jugador jugador = buscarJugador(id);
        jugador.desactivar();
        jugadorRepository.guardar(jugador);
        return jugador;
    }
}
