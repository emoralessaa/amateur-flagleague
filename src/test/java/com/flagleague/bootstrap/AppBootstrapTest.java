package com.flagleague.bootstrap;

import com.flagleague.application.competition.FormatoEliminacion;
import com.flagleague.application.competition.FormatoLiga;
import com.flagleague.application.competition.FormatoLigaPlayoffs;
import com.flagleague.domain.enums.FormatoTorneo;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AppBootstrapTest {

    @Test
    void debeComponerServiciosEstrategiasYDatosDemoSinJavaFX() {
        AppBootstrap bootstrap = new AppBootstrap();

        assertTrue(bootstrap.estaInicializado());
        assertNotNull(bootstrap.getClasificacionService());
        assertNotNull(bootstrap.getTorneoService());
        assertNotNull(bootstrap.getCalendarioService());
        assertNotNull(bootstrap.getPartidoService());
        assertInstanceOf(FormatoLiga.class, bootstrap.getFormato(FormatoTorneo.LIGA));
        assertInstanceOf(FormatoEliminacion.class, bootstrap.getFormato(FormatoTorneo.ELIMINACION));
        assertInstanceOf(FormatoLigaPlayoffs.class, bootstrap.getFormato(FormatoTorneo.LIGA_PLAYOFFS));
        assertEquals(2, bootstrap.getTorneoRepository().listar().size());
    }
}