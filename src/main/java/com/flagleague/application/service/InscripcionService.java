package com.flagleague.application.service;

import com.flagleague.domain.enums.EstadoTorneo;
import com.flagleague.domain.enums.Modalidad;
import com.flagleague.domain.enums.Rama;
import com.flagleague.domain.model.Categoria;
import com.flagleague.domain.model.Inscripcion;
import com.flagleague.domain.model.Jugador;
import com.flagleague.domain.model.Temporada;
import com.flagleague.domain.model.Torneo;
import com.flagleague.domain.repository.CategoriaRepository;
import com.flagleague.domain.repository.EquipoRepository;
import com.flagleague.domain.repository.InscripcionRepository;
import com.flagleague.domain.repository.JugadorRepository;
import com.flagleague.domain.repository.TemporadaRepository;
import com.flagleague.domain.repository.TorneoRepository;
import com.flagleague.domain.rules.ReglaNegocioException;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class InscripcionService {

    private InscripcionRepository inscripcionRepository;
    private TorneoRepository torneoRepository;
    private EquipoRepository equipoRepository;
    private JugadorRepository jugadorRepository;
    private CategoriaRepository categoriaRepository;
    private TemporadaRepository temporadaRepository;

    public InscripcionService(InscripcionRepository inscripcionRepository, TorneoRepository torneoRepository,
                              EquipoRepository equipoRepository, JugadorRepository jugadorRepository,
                              CategoriaRepository categoriaRepository, TemporadaRepository temporadaRepository) {
        this.inscripcionRepository = inscripcionRepository;
        this.torneoRepository = torneoRepository;
        this.equipoRepository = equipoRepository;
        this.jugadorRepository = jugadorRepository;
        this.categoriaRepository = categoriaRepository;
        this.temporadaRepository = temporadaRepository;
    }

    public Inscripcion inscribirEquipo(UUID torneoId, UUID equipoId) {
        Optional<Torneo> buscado = torneoRepository.buscarPorId(torneoId);
        if (buscado.isEmpty()) {
            throw new ReglaNegocioException("El torneo no existe");
        }
        Torneo torneo = buscado.get();

        if (equipoRepository.buscarPorId(equipoId).isEmpty()) {
            throw new ReglaNegocioException("El equipo no existe");
        }
        if (torneo.getEstado() != EstadoTorneo.BORRADOR) {
            throw new ReglaNegocioException("El torneo ya empezo, no se pueden inscribir equipos");
        }
        if (inscripcionRepository.existe(torneoId, equipoId)) {
            throw new ReglaNegocioException("El equipo ya esta inscrito en este torneo");
        }

        int minimo = 5;
        if (torneo.getModalidad() == Modalidad.SIETE) {
            minimo = 7;
        }
        int elegibles = contarElegibles(torneo, equipoId);
        if (elegibles < minimo) {
            throw new ReglaNegocioException("El equipo solo tiene " + elegibles + " jugadores validos, necesita " + minimo);
        }

        Inscripcion inscripcion = new Inscripcion(torneoId, equipoId);
        inscripcionRepository.guardar(inscripcion);
        return inscripcion;
    }

    public List<Inscripcion> listarInscripciones(UUID torneoId) {
        return inscripcionRepository.buscarPorTorneo(torneoId);
    }

    public int contarElegibles(Torneo torneo, UUID equipoId) {
        Optional<Categoria> buscada = categoriaRepository.buscarPorId(torneo.getCategoriaId());
        if (buscada.isEmpty()) {
            throw new ReglaNegocioException("La categoria del torneo no existe");
        }
        Categoria categoria = buscada.get();
        LocalDate fecha = fechaInicio(torneo);

        int contador = 0;
        List<Jugador> jugadores = jugadorRepository.buscarPorEquipo(equipoId);
        for (Jugador j : jugadores) {
            if (!j.isActivo()) {
                continue;
            }
            // la edad se cuenta al inicio de la temporada del torneo
            int edad = Period.between(j.getFechaNacimiento(), fecha).getYears();
            if (edad < categoria.getEdadMin() || edad > categoria.getEdadMax()) {
                continue;
            }
            if (categoria.getRama() != Rama.MIXTA && j.getRamaRegistro() != categoria.getRama()) {
                continue;
            }
            contador++;
        }
        return contador;
    }

    public LocalDate fechaInicio(Torneo torneo) {
        Optional<Temporada> temporada = temporadaRepository.buscarPorId(torneo.getTemporadaId());
        if (temporada.isEmpty()) {
            throw new ReglaNegocioException("La temporada del torneo no existe");
        }
        return temporada.get().getInicio();
    }
}
