package com.flagleague.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.flagleague.domain.enums.EstadoPartido;
import com.flagleague.domain.enums.Etapa;
import com.flagleague.domain.enums.FormatoTorneo;
import com.flagleague.domain.enums.Modalidad;
import com.flagleague.domain.enums.TipoAnotacion;
import com.flagleague.domain.model.Anotacion;
import com.flagleague.domain.model.Marcador;
import com.flagleague.domain.model.Partido;
import com.flagleague.domain.model.Torneo;
import com.flagleague.domain.rules.CalculadoraMarcadorPorEventos;
import com.flagleague.domain.rules.ReglaNegocioException;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class PartidoServiceTest {

    PartidoRepoPrueba partidos;
    TorneoRepoPrueba torneos;
    AnotacionRepoPrueba anotaciones;
    PartidoService service;

    Torneo torneo;
    UUID local;
    UUID visitante;

    @BeforeEach
    public void setUp() {
        partidos = new PartidoRepoPrueba();
        torneos = new TorneoRepoPrueba();
        anotaciones = new AnotacionRepoPrueba();
        service = new PartidoService(partidos, torneos, anotaciones, new CalculadoraMarcadorPorEventos());

        torneo = new Torneo(UUID.randomUUID(), UUID.randomUUID(), Modalidad.CINCO, FormatoTorneo.LIGA_PLAYOFFS);
        torneo.iniciar();
        torneos.guardar(torneo);
        local = UUID.randomUUID();
        visitante = UUID.randomUUID();
    }

    Partido crearPartido(Etapa etapa) {
        Partido p = new Partido(torneo.getId(), local, visitante, LocalDateTime.of(2026, 10, 3, 10, 0), 1, etapa);
        partidos.guardar(p);
        return p;
    }

    @Test
    public void noAnotarSiNoHaEmpezado() {
        Partido p = crearPartido(Etapa.LIGA);
        assertThrows(ReglaNegocioException.class,
                () -> service.registrarAnotacion(p.getId(), local, TipoAnotacion.TOUCHDOWN, null));
        assertEquals(0, anotaciones.listar().size());
    }

    @Test
    public void dosTouchdownsYConversionDeDos() {
        Partido p = crearPartido(Etapa.LIGA);
        service.iniciarPartido(p.getId());
        service.registrarAnotacion(p.getId(), local, TipoAnotacion.TOUCHDOWN, null);
        service.registrarAnotacion(p.getId(), local, TipoAnotacion.TOUCHDOWN, null);

        Anotacion td = service.listarAnotaciones(p.getId()).get(1);
        service.registrarAnotacion(p.getId(), local, TipoAnotacion.CONVERSION_2, td.getId());

        Marcador m = service.obtenerMarcador(p.getId());
        assertEquals(14, m.getLocal());
        assertEquals(0, m.getVisitante());
    }

    @Test
    public void conversionDelOtroEquipoNoSeGuarda() {
        Partido p = crearPartido(Etapa.LIGA);
        service.iniciarPartido(p.getId());
        service.registrarAnotacion(p.getId(), local, TipoAnotacion.TOUCHDOWN, null);
        Anotacion td = service.listarAnotaciones(p.getId()).get(0);

        assertThrows(ReglaNegocioException.class,
                () -> service.registrarAnotacion(p.getId(), visitante, TipoAnotacion.CONVERSION_1, td.getId()));
        assertEquals(1, anotaciones.listar().size());
    }

    @Test
    public void equipoQueNoJuegaNoAnota() {
        Partido p = crearPartido(Etapa.LIGA);
        service.iniciarPartido(p.getId());
        assertThrows(ReglaNegocioException.class,
                () -> service.registrarAnotacion(p.getId(), UUID.randomUUID(), TipoAnotacion.TOUCHDOWN, null));
    }

    @Test
    public void empateEnLiga() {
        Partido p = crearPartido(Etapa.LIGA);
        service.iniciarPartido(p.getId());
        service.finalizarPartido(p.getId(), null, null);
        assertEquals(EstadoPartido.FINALIZADO, p.getEstado());
    }

    @Test
    public void empateEnSemifinalSinDesempate() {
        Partido p = crearPartido(Etapa.SEMIFINAL);
        service.iniciarPartido(p.getId());
        assertThrows(ReglaNegocioException.class, () -> service.finalizarPartido(p.getId(), null, null));
        assertEquals(EstadoPartido.EN_CURSO, p.getEstado());
    }

    @Test
    public void empateEnSemifinalConDesempate() {
        Partido p = crearPartido(Etapa.SEMIFINAL);
        service.iniciarPartido(p.getId());
        service.finalizarPartido(p.getId(), visitante, "Serie de tiros extra");
        assertEquals(EstadoPartido.FINALIZADO, p.getEstado());
        assertEquals(visitante, p.getGanadorDesempateId());
    }

    @Test
    public void noIniciarDosVeces() {
        Partido p = crearPartido(Etapa.LIGA);
        service.iniciarPartido(p.getId());
        assertThrows(ReglaNegocioException.class, () -> service.iniciarPartido(p.getId()));
    }
}
