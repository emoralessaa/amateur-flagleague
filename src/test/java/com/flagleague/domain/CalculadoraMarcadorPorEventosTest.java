package com.flagleague.domain;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.flagleague.domain.enums.Etapa;
import com.flagleague.domain.enums.TipoAnotacion;
import com.flagleague.domain.model.Anotacion;
import com.flagleague.domain.model.Equipo;
import com.flagleague.domain.model.Marcador;
import com.flagleague.domain.model.Partido;
import com.flagleague.domain.model.ReglamentoAnotaciones;
import com.flagleague.domain.rules.AnotacionInvalidaException;
import com.flagleague.domain.rules.CalculadoraMarcador;
import com.flagleague.domain.rules.CalculadoraMarcadorPorEventos;

class CalculadoraMarcadorPorEventosTest {

    private CalculadoraMarcador calculadora;
    private ReglamentoAnotaciones reglamentoDefault;
    private Equipo aguilas;
    private Equipo tigres;
    private Partido partido;

    @BeforeEach
    @SuppressWarnings("unused")
    void setUp() {
        calculadora = new CalculadoraMarcadorPorEventos();
        reglamentoDefault = new ReglamentoAnotaciones();
        aguilas = new Equipo("Águilas");
        tigres = new Equipo("Tigres");
        partido = new Partido(
                UUID.randomUUID(),
                aguilas.getId(),
                tigres.getId(),
                LocalDateTime.of(2026, 10, 15, 18, 0),
                1,
                Etapa.LIGA
        );
    }

    @Test
    @DisplayName("A1-T01: 2 touchdowns y una conversión de 2 del mismo equipo suman 14 puntos")
    void calcularDosTouchdownsYConversionDeDos() {
        Anotacion td1 = new Anotacion(partido.getId(), aguilas.getId(), TipoAnotacion.TOUCHDOWN, null);
        Anotacion td2 = new Anotacion(partido.getId(), aguilas.getId(), TipoAnotacion.TOUCHDOWN, null);
        Anotacion conv2 = new Anotacion(partido.getId(), aguilas.getId(), TipoAnotacion.CONVERSION_2, td2.getId());

        Marcador marcador = calculadora.calcular(partido, List.of(td1, td2, conv2), reglamentoDefault);

        assertEquals(14, marcador.getLocal());
        assertEquals(0, marcador.getVisitante());
    }

    @Test
    @DisplayName("A1-T01b: El orden de la lista de anotaciones no altera el cálculo")
    void calcularSinImportarOrdenEnLista() {
        Anotacion td = new Anotacion(partido.getId(), aguilas.getId(), TipoAnotacion.TOUCHDOWN, null);
        Anotacion conv1 = new Anotacion(partido.getId(), aguilas.getId(), TipoAnotacion.CONVERSION_1, td.getId());

        Marcador marcador = calculadora.calcular(partido, List.of(conv1, td), reglamentoDefault);

        assertEquals(7, marcador.getLocal());
        assertEquals(0, marcador.getVisitante());
    }

    @Test
    @DisplayName("A1-T02: Conversión sin touchdown de origen se rechaza")
    void rechazarConversionSinTouchdownDeOrigen() {
        var exSinOrigen = assertThrows(AnotacionInvalidaException.class, () ->
                new Anotacion(partido.getId(), aguilas.getId(), TipoAnotacion.CONVERSION_1, null)
        );
        assertFalse(exSinOrigen.getMessage().isBlank());

        UUID idInexistente = UUID.randomUUID();
        Anotacion conversionHuerfana = new Anotacion(
                partido.getId(), aguilas.getId(), TipoAnotacion.CONVERSION_2, idInexistente);

        var exHuerfana = assertThrows(AnotacionInvalidaException.class, () ->
                calculadora.calcular(partido, List.of(conversionHuerfana), reglamentoDefault)
        );
        assertFalse(exHuerfana.getMessage().isBlank());
    }

    @Test
    @DisplayName("A1-T03: Dos conversiones vinculadas al mismo touchdown se rechazan")
    void rechazarDosConversionesParaMismoTouchdown() {
        Anotacion td = new Anotacion(partido.getId(), aguilas.getId(), TipoAnotacion.TOUCHDOWN, null);
        Anotacion conv1 = new Anotacion(partido.getId(), aguilas.getId(), TipoAnotacion.CONVERSION_1, td.getId());
        Anotacion conv2 = new Anotacion(partido.getId(), aguilas.getId(), TipoAnotacion.CONVERSION_2, td.getId());

        var ex = assertThrows(AnotacionInvalidaException.class, () ->
                calculadora.calcular(partido, List.of(td, conv1, conv2), reglamentoDefault)
        );
        assertFalse(ex.getMessage().isBlank());
    }

    @Test
    @DisplayName("A1-T04: Conversión vinculada a touchdown de otro equipo se rechaza")
    void rechazarConversionVinculadaATouchdownRival() {
        Anotacion tdAguilas = new Anotacion(partido.getId(), aguilas.getId(), TipoAnotacion.TOUCHDOWN, null);
        Anotacion convTigres = new Anotacion(partido.getId(), tigres.getId(), TipoAnotacion.CONVERSION_1, tdAguilas.getId());

        var ex = assertThrows(AnotacionInvalidaException.class, () ->
                calculadora.calcular(partido, List.of(tdAguilas, convTigres), reglamentoDefault)
        );
        assertFalse(ex.getMessage().isBlank());
    }

    @Test
    @DisplayName("A1-T05: Anotación con partidoId ajeno se rechaza")
    void rechazarAnotacionDeOtroPartido() {
        UUID otroPartidoId = UUID.randomUUID();
        Anotacion tdAjeno = new Anotacion(otroPartidoId, aguilas.getId(), TipoAnotacion.TOUCHDOWN, null);

        var ex = assertThrows(AnotacionInvalidaException.class, () ->
                calculadora.calcular(partido, List.of(tdAjeno), reglamentoDefault)
        );
        assertFalse(ex.getMessage().isBlank());
    }

    @Test
    @DisplayName("A1-T06: Anotación de un equipo que no participa en el partido se rechaza")
    void rechazarAnotacionDeEquipoAjenoAlPartido() {
        Equipo equipoExterno = new Equipo("Panteras");
        Anotacion tdExterno = new Anotacion(partido.getId(), equipoExterno.getId(), TipoAnotacion.TOUCHDOWN, null);

        var ex = assertThrows(AnotacionInvalidaException.class, () ->
                calculadora.calcular(partido, List.of(tdExterno), reglamentoDefault)
        );
        assertFalse(ex.getMessage().isBlank());
    }

    @Test
    @DisplayName("A1-T07: Safety del visitante incrementa el marcador visitante según el reglamento")
    void calcularSafetyDelVisitante() {
        Anotacion safetyVisitante = new Anotacion(partido.getId(), tigres.getId(), TipoAnotacion.SAFETY, null);

        Marcador marcador = calculadora.calcular(partido, List.of(safetyVisitante), reglamentoDefault);

        assertEquals(0, marcador.getLocal());
        assertEquals(2, marcador.getVisitante());
    }

    @Test
    @DisplayName("A1-T08: Reglamento personalizado refleja los valores configurados")
    void calcularConReglamentoPersonalizado() {
        ReglamentoAnotaciones reglamentoEspecial = new ReglamentoAnotaciones(7, 1, 3, 2);
        Anotacion td = new Anotacion(partido.getId(), aguilas.getId(), TipoAnotacion.TOUCHDOWN, null);
        Anotacion conv2 = new Anotacion(partido.getId(), aguilas.getId(), TipoAnotacion.CONVERSION_2, td.getId());
        Anotacion safety = new Anotacion(partido.getId(), tigres.getId(), TipoAnotacion.SAFETY, null);

        Marcador marcador = calculadora.calcular(partido, List.of(td, conv2, safety), reglamentoEspecial);

        assertEquals(10, marcador.getLocal());
        assertEquals(2, marcador.getVisitante());
    }
}