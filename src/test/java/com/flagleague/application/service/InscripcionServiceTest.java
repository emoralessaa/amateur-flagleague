package com.flagleague.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.flagleague.domain.enums.FormatoTorneo;
import com.flagleague.domain.enums.Modalidad;
import com.flagleague.domain.enums.Rama;
import com.flagleague.domain.model.Categoria;
import com.flagleague.domain.model.Equipo;
import com.flagleague.domain.model.Jugador;
import com.flagleague.domain.model.Temporada;
import com.flagleague.domain.model.Torneo;
import com.flagleague.domain.rules.ReglaNegocioException;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class InscripcionServiceTest {

    InscripcionRepoPrueba inscripciones;
    TorneoRepoPrueba torneos;
    EquipoRepoPrueba equipos;
    JugadorRepoPrueba jugadores;
    CategoriaRepoPrueba categorias;
    TemporadaRepoPrueba temporadas;
    InscripcionService service;

    Temporada temporada;
    Categoria categoria;
    Equipo equipo;

    @BeforeEach
    public void setUp() {
        inscripciones = new InscripcionRepoPrueba();
        torneos = new TorneoRepoPrueba();
        equipos = new EquipoRepoPrueba();
        jugadores = new JugadorRepoPrueba();
        categorias = new CategoriaRepoPrueba();
        temporadas = new TemporadaRepoPrueba();
        service = new InscripcionService(inscripciones, torneos, equipos, jugadores, categorias, temporadas);

        temporada = new Temporada("Otoño 2026", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 15));
        temporadas.guardar(temporada);
        categoria = new Categoria("Libre varonil", Rama.VARONIL, 18, 40);
        categorias.guardar(categoria);
        equipo = new Equipo("Halcones");
        equipos.guardar(equipo);
    }

    Torneo crearTorneo(Modalidad modalidad) {
        Torneo t = new Torneo(temporada.getId(), categoria.getId(), modalidad, FormatoTorneo.LIGA);
        torneos.guardar(t);
        return t;
    }

    void agregarJugadores(int cantidad) {
        for (int i = 1; i <= cantidad; i++) {
            jugadores.guardar(new Jugador(equipo.getId(), "Jugador " + i, LocalDate.of(2000, 1, 1), Rama.VARONIL));
        }
    }

    @Test
    public void inscribirConCincoEnTorneoDeCinco() {
        Torneo torneo = crearTorneo(Modalidad.CINCO);
        agregarJugadores(5);
        service.inscribirEquipo(torneo.getId(), equipo.getId());
        assertEquals(1, inscripciones.listar().size());
    }

    @Test
    public void noInscribirConCincoEnTorneoDeSiete() {
        Torneo torneo = crearTorneo(Modalidad.SIETE);
        agregarJugadores(5);
        assertThrows(ReglaNegocioException.class, () -> service.inscribirEquipo(torneo.getId(), equipo.getId()));
        assertEquals(0, inscripciones.listar().size());
    }

    @Test
    public void noInscribirDosVeces() {
        Torneo torneo = crearTorneo(Modalidad.CINCO);
        agregarJugadores(5);
        service.inscribirEquipo(torneo.getId(), equipo.getId());
        assertThrows(ReglaNegocioException.class, () -> service.inscribirEquipo(torneo.getId(), equipo.getId()));
        assertEquals(1, inscripciones.listar().size());
    }

    @Test
    public void jugadorInactivoNoCuenta() {
        Torneo torneo = crearTorneo(Modalidad.CINCO);
        agregarJugadores(5);
        jugadores.listar().get(0).desactivar();
        assertThrows(ReglaNegocioException.class, () -> service.inscribirEquipo(torneo.getId(), equipo.getId()));
    }

    @Test
    public void edadSeCuentaAlInicioDeLaTemporada() {
        Torneo torneo = crearTorneo(Modalidad.CINCO);
        agregarJugadores(4);
        // cumple 18 un dia despues de que empieza la temporada
        jugadores.guardar(new Jugador(equipo.getId(), "Menor", LocalDate.of(2008, 9, 2), Rama.VARONIL));
        assertEquals(4, service.contarElegibles(torneo, equipo.getId()));
        assertThrows(ReglaNegocioException.class, () -> service.inscribirEquipo(torneo.getId(), equipo.getId()));
    }

    @Test
    public void jugadoraNoCuentaEnVaronil() {
        Torneo torneo = crearTorneo(Modalidad.CINCO);
        agregarJugadores(4);
        jugadores.guardar(new Jugador(equipo.getId(), "Ana", LocalDate.of(2000, 1, 1), Rama.FEMENIL));
        assertEquals(4, service.contarElegibles(torneo, equipo.getId()));
    }

    @Test
    public void noInscribirSiElTorneoYaEmpezo() {
        Torneo torneo = crearTorneo(Modalidad.CINCO);
        agregarJugadores(5);
        torneo.iniciar();
        assertThrows(ReglaNegocioException.class, () -> service.inscribirEquipo(torneo.getId(), equipo.getId()));
    }
}
