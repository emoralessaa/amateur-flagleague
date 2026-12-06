package com.flagleague.application.competition;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.flagleague.application.competition.MotorClasificacion.CriterioDesempate;
import com.flagleague.application.competition.MotorClasificacion.FilaTabla;
import com.flagleague.application.competition.MotorClasificacion.PartidoLigaCerrado;
import com.flagleague.application.competition.MotorClasificacion.ReglasTabla;
import com.flagleague.application.competition.MotorClasificacion.ResultadoClasificacion;

class MotorClasificacionTest {

    private final MotorClasificacion motor = new MotorClasificacion();
    private final UUID torneoA = UUID.randomUUID();
    private final UUID torneoB = UUID.randomUUID();
    private final UUID eqA = UUID.randomUUID();
    private final UUID eqB = UUID.randomUUID();
    private final UUID eqC = UUID.randomUUID();

    @Test
    void p01_clasificacionInicialSinPartidosEnCero() {
        ResultadoClasificacion res = motor.calcular(
                torneoA, List.of(eqA, eqB, eqC), List.of(), ReglasTabla.porDefecto());

        assertEquals(3, res.filas().size());
        for (FilaTabla fila : res.filas()) {
            assertEquals(0, fila.jugados());
            assertEquals(0, fila.puntosTabla());
            assertEquals(0, fila.puntosFavor());
            assertEquals(0, fila.puntosContra());
        }
    }

    @Test
    void p02_ejemploAceptacion310() {
        List<PartidoLigaCerrado> partidos = List.of(
                new PartidoLigaCerrado(torneoA, eqA, eqB, 12, 6, true, true),
                new PartidoLigaCerrado(torneoA, eqA, eqC, 6, 6, true, true),
                new PartidoLigaCerrado(torneoA, eqB, eqC, 8, 0, true, true)
        );

        ResultadoClasificacion res = motor.calcular(
                torneoA, List.of(eqA, eqB, eqC), partidos, ReglasTabla.porDefecto());

        FilaTabla primero = res.filas().get(0);
        FilaTabla segundo = res.filas().get(1);
        FilaTabla tercero = res.filas().get(2);

        assertEquals(eqA, primero.equipoId());
        assertEquals(4, primero.puntosTabla());
        assertEquals(18, primero.puntosFavor());
        assertEquals(12, primero.puntosContra());
        assertEquals(6, primero.diferenciaPuntos());

        assertEquals(eqB, segundo.equipoId());
        assertEquals(3, segundo.puntosTabla());
        assertEquals(2, segundo.diferenciaPuntos());

        assertEquals(eqC, tercero.equipoId());
        assertEquals(1, tercero.puntosTabla());
        assertEquals(-8, tercero.diferenciaPuntos());
        assertFalse(res.desempatePendienteEnPrimero());
    }

    @Test
    void p03_configuracion210RecalculaSinEditarPartidos() {
        List<PartidoLigaCerrado> partidos = List.of(
                new PartidoLigaCerrado(torneoA, eqA, eqB, 12, 6, true, true),
                new PartidoLigaCerrado(torneoA, eqA, eqC, 6, 6, true, true)
        );
        ReglasTabla reglas210 = new ReglasTabla(2, 1, 0, List.of(CriterioDesempate.DIFERENCIA_PUNTOS));

        ResultadoClasificacion res = motor.calcular(torneoA, List.of(eqA, eqB, eqC), partidos, reglas210);
        assertEquals(3, res.filas().get(0).puntosTabla());
    }

    @Test
    void p04_desempatePorDiferenciaDePuntos() {
        List<PartidoLigaCerrado> partidos = List.of(
                new PartidoLigaCerrado(torneoA, eqA, eqC, 12, 6, true, true), // A: +6, 3 pts
                new PartidoLigaCerrado(torneoA, eqB, eqC, 18, 0, true, true)  // B: +18, 3 pts
        );

        ResultadoClasificacion res = motor.calcular(
                torneoA, List.of(eqA, eqB, eqC), partidos, ReglasTabla.porDefecto());

        assertEquals(eqB, res.filas().get(0).equipoId());
        assertEquals(eqA, res.filas().get(1).equipoId());
    }

    @Test
    void p05_desempatePorPuntosAFavorCuandoDiferenciaEsIgual() {
        List<PartidoLigaCerrado> partidos = List.of(
                new PartidoLigaCerrado(torneoA, eqA, eqC, 12, 6, true, true), // A: DIF +6, PF 12
                new PartidoLigaCerrado(torneoA, eqB, eqC, 18, 12, true, true) // B: DIF +6, PF 18
        );

        ResultadoClasificacion res = motor.calcular(
                torneoA, List.of(eqA, eqB, eqC), partidos, ReglasTabla.porDefecto());

        assertEquals(eqB, res.filas().get(0).equipoId());
        assertEquals(eqA, res.filas().get(1).equipoId());
    }

    @Test
    void p06_p07_p08_ignoraNoFinalizadosSemifinalesYOtrosTorneos() {
        List<PartidoLigaCerrado> partidos = List.of(
                new PartidoLigaCerrado(torneoA, eqA, eqB, 20, 0, true, false),  // no finalizado (P-06)
                new PartidoLigaCerrado(torneoA, eqA, eqB, 20, 0, false, true),  // semifinal (P-07)
                new PartidoLigaCerrado(torneoB, eqA, eqB, 20, 0, true, true)    // otro torneo (P-08)
        );

        ResultadoClasificacion res = motor.calcular(
                torneoA, List.of(eqA, eqB), partidos, ReglasTabla.porDefecto());

        assertEquals(0, res.filas().get(0).jugados());
        assertEquals(0, res.filas().get(1).jugados());
    }

    @Test
    void p11_detectaEmpateIrresueltoEnPrimerLugar() {
        List<PartidoLigaCerrado> partidos = List.of(
                new PartidoLigaCerrado(torneoA, eqA, eqC, 12, 6, true, true),
                new PartidoLigaCerrado(torneoA, eqB, eqC, 12, 6, true, true)
        );

        ResultadoClasificacion res = motor.calcular(
                torneoA, List.of(eqA, eqB, eqC), partidos, ReglasTabla.porDefecto());

        assertTrue(res.desempatePendienteEnPrimero());
    }
    @Test
    void extra_criteriosDeDesempateRepetidosRechazados() {
        assertThrows(IllegalArgumentException.class, () -> new ReglasTabla(
                3, 1, 0,
                List.of(CriterioDesempate.DIFERENCIA_PUNTOS, CriterioDesempate.DIFERENCIA_PUNTOS)
        ));
    }

    @Test
    void extra_torneos5v5Y7v7SimultaneosAisladosEInvariantePuntos() {
        UUID eqD = UUID.randomUUID();
        List<PartidoLigaCerrado> partidos = List.of(
                new PartidoLigaCerrado(torneoA, eqA, eqB, 14, 6, true, true),  // torneo 5v5
                new PartidoLigaCerrado(torneoB, eqC, eqD, 21, 14, true, true)  // torneo 7v7
        );

        ResultadoClasificacion resA = motor.calcular(
                torneoA, List.of(eqA, eqB), partidos, ReglasTabla.porDefecto());
        ResultadoClasificacion resB = motor.calcular(
                torneoB, List.of(eqC, eqD), partidos, ReglasTabla.porDefecto());

        assertEquals(1, resA.filas().get(0).jugados());
        assertEquals(14, resA.filas().get(0).puntosFavor());
        assertEquals(6, resA.filas().get(1).puntosFavor());

        int sumaPFA = resA.filas().stream().mapToInt(FilaTabla::puntosFavor).sum();
        int sumaPCA = resA.filas().stream().mapToInt(FilaTabla::puntosContra).sum();
        assertEquals(sumaPFA, sumaPCA);

        assertEquals(21, resB.filas().get(0).puntosFavor());
        assertEquals(14, resB.filas().get(1).puntosFavor());
    }
}