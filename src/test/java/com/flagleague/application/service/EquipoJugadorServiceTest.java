package com.flagleague.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.flagleague.domain.enums.Rama;
import com.flagleague.domain.model.Equipo;
import com.flagleague.domain.model.Inscripcion;
import com.flagleague.domain.model.Jugador;
import com.flagleague.domain.rules.ReglaNegocioException;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class EquipoJugadorServiceTest {

    EquipoRepoPrueba equipos;
    JugadorRepoPrueba jugadores;
    InscripcionRepoPrueba inscripciones;
    EquipoService equipoService;
    JugadorService jugadorService;

    @BeforeEach
    public void setUp() {
        equipos = new EquipoRepoPrueba();
        jugadores = new JugadorRepoPrueba();
        inscripciones = new InscripcionRepoPrueba();
        equipoService = new EquipoService(equipos, inscripciones, new PartidoRepoPrueba());
        jugadorService = new JugadorService(jugadores, equipos);
    }

    @Test
    public void jugadorEnEquipoQueNoExiste() {
        assertThrows(ReglaNegocioException.class,
                () -> jugadorService.registrarJugador(UUID.randomUUID(), "Luis", LocalDate.of(2001, 5, 5), Rama.VARONIL));
        assertEquals(0, jugadores.listar().size());
    }

    @Test
    public void nombreRepetido() {
        equipoService.crearEquipo("Tiburones");
        assertThrows(ReglaNegocioException.class, () -> equipoService.crearEquipo("tiburones"));
    }

    @Test
    public void equipoSinPartidosSeBorra() {
        Equipo e = equipoService.crearEquipo("Pumas");
        assertTrue(equipoService.darDeBaja(e.getId()));
        assertTrue(equipos.buscarPorId(e.getId()).isEmpty());
    }

    @Test
    public void equipoInscritoSoloSeDesactiva() {
        Equipo e = equipoService.crearEquipo("Linces");
        inscripciones.guardar(new Inscripcion(UUID.randomUUID(), e.getId()));
        assertFalse(equipoService.darDeBaja(e.getId()));
        assertFalse(equipos.buscarPorId(e.getId()).get().isActivo());
    }

    @Test
    public void desactivarJugador() {
        Equipo e = equipoService.crearEquipo("Aguilas");
        Jugador j = jugadorService.registrarJugador(e.getId(), "Mario", LocalDate.of(1999, 3, 3), Rama.VARONIL);
        jugadorService.desactivarJugador(j.getId());
        assertEquals(1, jugadorService.listarPorEquipo(e.getId()).size());
        assertFalse(jugadorService.buscarJugador(j.getId()).isActivo());
    }
}
