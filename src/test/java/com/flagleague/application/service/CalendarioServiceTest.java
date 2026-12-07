package com.flagleague.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.flagleague.domain.enums.EstadoPartido;
import com.flagleague.domain.enums.Etapa;
import com.flagleague.domain.enums.FormatoTorneo;
import com.flagleague.domain.enums.Modalidad;
import com.flagleague.domain.model.Inscripcion;
import com.flagleague.domain.model.Partido;
import com.flagleague.domain.model.Torneo;
import com.flagleague.domain.rules.ReglaNegocioException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class CalendarioServiceTest {

    TorneoRepoPrueba torneos;
    InscripcionRepoPrueba inscripciones;
    PartidoRepoPrueba partidos;
    CalendarioService service;
    Torneo torneo;

    @BeforeEach
    public void setUp() {
        torneos = new TorneoRepoPrueba();
        inscripciones = new InscripcionRepoPrueba();
        partidos = new PartidoRepoPrueba();
        service = new CalendarioService(torneos, inscripciones, partidos);

        torneo = new Torneo(UUID.randomUUID(), UUID.randomUUID(), Modalidad.CINCO, FormatoTorneo.LIGA);
        torneos.guardar(torneo);
    }

    List<UUID> inscribir(int cantidad) {
        List<UUID> equipos = new ArrayList<>();
        for (int i = 0; i < cantidad; i++) {
            UUID id = UUID.randomUUID();
            inscripciones.guardar(new Inscripcion(torneo.getId(), id));
            equipos.add(id);
        }
        return equipos;
    }

    // revisa todo lo que debe cumplir un calendario de n equipos
    void revisarCalendario(int n, int partidosEsperados, int jornadasEsperadas) {
        inscribir(n);
        List<Partido> lista = service.generarCalendarioLiga(torneo.getId());

        assertEquals(partidosEsperados, lista.size());

        Set<String> pares = new HashSet<>();
        int maxJornada = 0;
        for (Partido p : lista) {
            assertEquals(EstadoPartido.PROGRAMADO, p.getEstado());
            assertEquals(Etapa.LIGA, p.getEtapa());
            String a = p.getEquipoLocalId().toString();
            String b = p.getEquipoVisitanteId().toString();
            String par;
            if (a.compareTo(b) < 0) {
                par = a + b;
            } else {
                par = b + a;
            }
            assertTrue(pares.add(par), "Hay un partido repetido");
            if (p.getJornada() > maxJornada) {
                maxJornada = p.getJornada();
            }
        }
        assertEquals(jornadasEsperadas, maxJornada);

        // cada equipo juega maximo una vez por jornada
        for (int j = 1; j <= maxJornada; j++) {
            Set<UUID> juegan = new HashSet<>();
            for (Partido p : service.partidosDeJornada(torneo.getId(), j)) {
                assertTrue(juegan.add(p.getEquipoLocalId()));
                assertTrue(juegan.add(p.getEquipoVisitanteId()));
            }
            if (n % 2 == 0) {
                assertEquals(n, juegan.size());
            } else {
                assertEquals(n - 1, juegan.size()); // uno descansa
            }
        }
    }

    @Test
    public void ligaDeCuatro() {
        revisarCalendario(4, 6, 3);
    }

    @Test
    public void ligaDeCinco() {
        revisarCalendario(5, 10, 5);
    }

    @Test
    public void ligaDeSeis() {
        revisarCalendario(6, 15, 5);
    }

    @Test
    public void ligaDeSiete() {
        revisarCalendario(7, 21, 7);
    }

    @Test
    public void ligaDeOcho() {
        revisarCalendario(8, 28, 7);
    }

    @Test
    public void noGenerarDosVeces() {
        inscribir(4);
        service.generarCalendarioLiga(torneo.getId());
        assertThrows(ReglaNegocioException.class, () -> service.generarCalendarioLiga(torneo.getId()));
        assertEquals(6, partidos.listar().size());
    }

    @Test
    public void noGenerarConTresEquipos() {
        inscribir(3);
        assertThrows(ReglaNegocioException.class, () -> service.generarCalendarioLiga(torneo.getId()));
    }

    @Test
    public void partidoContraSiMismo() {
        List<UUID> e = inscribir(4);
        assertThrows(ReglaNegocioException.class,
                () -> service.programarPartido(torneo.getId(), e.get(0), e.get(0), null, 1, Etapa.LIGA));
    }

    @Test
    public void partidoConEquipoNoInscrito() {
        List<UUID> e = inscribir(4);
        assertThrows(ReglaNegocioException.class,
                () -> service.programarPartido(torneo.getId(), e.get(0), UUID.randomUUID(), null, 1, Etapa.LIGA));
    }

    @Test
    public void noRepetirPartidoEnLiga() {
        List<UUID> e = inscribir(4);
        service.programarPartido(torneo.getId(), e.get(0), e.get(1), null, 1, Etapa.LIGA);
        assertThrows(ReglaNegocioException.class,
                () -> service.programarPartido(torneo.getId(), e.get(1), e.get(0), null, 2, Etapa.LIGA));
    }

    @Test
    public void equipoNoJuegaDosVecesEnLaMismaJornada() {
        List<UUID> e = inscribir(4);
        service.programarPartido(torneo.getId(), e.get(0), e.get(1), null, 1, Etapa.LIGA);
        assertThrows(ReglaNegocioException.class,
                () -> service.programarPartido(torneo.getId(), e.get(0), e.get(2), null, 1, Etapa.LIGA));
    }

    @Test
    public void reprogramarPartido() {
        List<UUID> e = inscribir(4);
        Partido p = service.programarPartido(torneo.getId(), e.get(0), e.get(1), null, 1, Etapa.LIGA);
        LocalDateTime fecha = LocalDateTime.of(2026, 10, 10, 9, 0);
        service.reprogramarPartido(p.getId(), fecha);
        assertEquals(fecha, partidos.buscarPorId(p.getId()).get().getFechaHora());
    }

    @Test
    public void noReprogramarPartidoIniciado() {
        List<UUID> e = inscribir(4);
        Partido p = service.programarPartido(torneo.getId(), e.get(0), e.get(1), null, 1, Etapa.LIGA);
        p.iniciar();
        assertThrows(ReglaNegocioException.class,
                () -> service.reprogramarPartido(p.getId(), LocalDateTime.of(2026, 10, 10, 9, 0)));
    }

    @Test
    public void otroTorneoNoSeMezcla() {
        inscribir(4);
        Torneo otro = new Torneo(UUID.randomUUID(), UUID.randomUUID(), Modalidad.SIETE, FormatoTorneo.LIGA);
        torneos.guardar(otro);
        service.generarCalendarioLiga(torneo.getId());
        assertTrue(partidos.buscarPorTorneo(otro.getId()).isEmpty());
        assertFalse(partidos.buscarPorTorneo(torneo.getId()).isEmpty());
    }
}
