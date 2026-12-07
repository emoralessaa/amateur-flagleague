package com.flagleague.application.competition;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.flagleague.application.competition.MotorClasificacion.PartidoLigaCerrado;
import com.flagleague.application.competition.MotorClasificacion.ReglasTabla;
import com.flagleague.application.competition.MotorEliminatorias.CruceGenerado;
import com.flagleague.application.competition.MotorEliminatorias.EtapaEliminatoria;
import com.flagleague.application.competition.MotorEliminatorias.PartidoEliminatorioEstado;
import com.flagleague.application.competition.MotorEliminatorias.SiembraEquipo;

class MotorEliminatoriasTest {

    private final MotorEliminatorias motor = new MotorEliminatorias(new MotorClasificacion());
    private final UUID torneoId = UUID.randomUUID();
    private final UUID e1 = UUID.randomUUID();
    private final UUID e2 = UUID.randomUUID();
    private final UUID e3 = UUID.randomUUID();
    private final UUID e4 = UUID.randomUUID();
    private final UUID e5 = UUID.randomUUID();
    private final UUID e6 = UUID.randomUUID();
    private final UUID e7 = UUID.randomUUID();
    private final UUID e8 = UUID.randomUUID();

    @Test
    void p09_ligaConPendientesNoTieneCampeon() {
        List<PartidoLigaCerrado> partidos = List.of(
                new PartidoLigaCerrado(torneoId, e1, e2, 12, 6, true, true),
                new PartidoLigaCerrado(torneoId, e1, e3, 0, 0, true, false)
        );
        Optional<UUID> campeon = motor.obtenerCampeonLiga(
                torneoId, List.of(e1, e2, e3), partidos, ReglasTabla.porDefecto());
        assertTrue(campeon.isEmpty());
    }

    @Test
    void p10_ligaCerradaConPrimerLugarUnicoDevuelveCampeon() {
        List<PartidoLigaCerrado> partidos = List.of(
                new PartidoLigaCerrado(torneoId, e1, e2, 12, 6, true, true),
                new PartidoLigaCerrado(torneoId, e1, e3, 14, 0, true, true),
                new PartidoLigaCerrado(torneoId, e2, e3, 8, 6, true, true)
        );
        Optional<UUID> campeon = motor.obtenerCampeonLiga(
                torneoId, List.of(e1, e2, e3), partidos, ReglasTabla.porDefecto());
        assertEquals(Optional.of(e1), campeon);
    }

    @Test
    void p12_eliminacionCuatroEquiposGeneraSemifinalesYFinal() {
        List<SiembraEquipo> siembras = List.of(
                new SiembraEquipo(e1, 1), new SiembraEquipo(e2, 2),
                new SiembraEquipo(e3, 3), new SiembraEquipo(e4, 4)
        );
        List<CruceGenerado> semis = motor.generarPrimeraRondaEliminacion(torneoId, siembras, List.of());

        assertEquals(2, semis.size());
        assertEquals(EtapaEliminatoria.SEMIFINAL, semis.get(0).etapa());
        assertEquals(e1, semis.get(0).equipoLocalId());
        assertEquals(e4, semis.get(0).equipoVisitanteId());
        assertEquals(e2, semis.get(1).equipoLocalId());
        assertEquals(e3, semis.get(1).equipoVisitanteId());

        List<PartidoEliminatorioEstado> semisCerradas = List.of(
                new PartidoEliminatorioEstado(torneoId, e1, e4, EtapaEliminatoria.SEMIFINAL, true, 14, 6, null, null),
                new PartidoEliminatorioEstado(torneoId, e2, e3, EtapaEliminatoria.SEMIFINAL, true, 12, 18, null, null)
        );
        List<CruceGenerado> finalCruces = motor.generarSiguienteRonda(torneoId, semisCerradas);

        assertEquals(1, finalCruces.size());
        assertEquals(EtapaEliminatoria.FINAL, finalCruces.get(0).etapa());
        assertEquals(e1, finalCruces.get(0).equipoLocalId());
        assertEquals(e3, finalCruces.get(0).equipoVisitanteId());
    }

    @Test
    void p13_eliminacionOchoEquiposGeneraCuartosSemisYFinal() {
        List<SiembraEquipo> siembras = List.of(
                new SiembraEquipo(e1, 1), new SiembraEquipo(e2, 2),
                new SiembraEquipo(e3, 3), new SiembraEquipo(e4, 4),
                new SiembraEquipo(e5, 5), new SiembraEquipo(e6, 6),
                new SiembraEquipo(e7, 7), new SiembraEquipo(e8, 8)
        );
        List<CruceGenerado> cuartos = motor.generarPrimeraRondaEliminacion(torneoId, siembras, List.of());

        assertEquals(4, cuartos.size());
        assertEquals(e1, cuartos.get(0).equipoLocalId());
        assertEquals(e8, cuartos.get(0).equipoVisitanteId());
        assertEquals(e4, cuartos.get(1).equipoLocalId());
        assertEquals(e5, cuartos.get(1).equipoVisitanteId());
        assertEquals(e2, cuartos.get(2).equipoLocalId());
        assertEquals(e7, cuartos.get(2).equipoVisitanteId());
        assertEquals(e3, cuartos.get(3).equipoLocalId());
        assertEquals(e6, cuartos.get(3).equipoVisitanteId());

        List<PartidoEliminatorioEstado> cuartosCerrados = List.of(
                new PartidoEliminatorioEstado(torneoId, e1, e8, EtapaEliminatoria.CUARTOS, true, 20, 0, null, null),
                new PartidoEliminatorioEstado(torneoId, e4, e5, EtapaEliminatoria.CUARTOS, true, 14, 6, null, null),
                new PartidoEliminatorioEstado(torneoId, e2, e7, EtapaEliminatoria.CUARTOS, true, 18, 12, null, null),
                new PartidoEliminatorioEstado(torneoId, e3, e6, EtapaEliminatoria.CUARTOS, true, 6, 12, null, null)
        );
        List<CruceGenerado> semis = motor.generarSiguienteRonda(torneoId, cuartosCerrados);
        assertEquals(2, semis.size());
        assertEquals(EtapaEliminatoria.SEMIFINAL, semis.get(0).etapa());
        assertEquals(e1, semis.get(0).equipoLocalId());
        assertEquals(e4, semis.get(0).equipoVisitanteId());
        assertEquals(e2, semis.get(1).equipoLocalId());
        assertEquals(e6, semis.get(1).equipoVisitanteId());
    }

    @Test
    void p14_rechazaAvanceConPartidoPendiente() {
        List<PartidoEliminatorioEstado> semis = List.of(
                new PartidoEliminatorioEstado(torneoId, e1, e4, EtapaEliminatoria.SEMIFINAL, true, 14, 6, null, null),
                new PartidoEliminatorioEstado(torneoId, e2, e3, EtapaEliminatoria.SEMIFINAL, false, 0, 0, null, null)
        );
        assertThrows(IllegalStateException.class, () -> motor.generarSiguienteRonda(torneoId, semis));
    }

    @Test
    void p15_empateSinDesempateExternoNoPermiteAvanzar() {
        List<PartidoEliminatorioEstado> semis = List.of(
                new PartidoEliminatorioEstado(torneoId, e1, e4, EtapaEliminatoria.SEMIFINAL, true, 12, 12, null, null),
                new PartidoEliminatorioEstado(torneoId, e2, e3, EtapaEliminatoria.SEMIFINAL, true, 14, 6, null, null)
        );
        assertThrows(IllegalStateException.class, () -> motor.generarSiguienteRonda(torneoId, semis));
    }

    @Test
    void p16_desempateExternoValidoAvanzaSinCambiarMarcador() {
        List<PartidoEliminatorioEstado> semis = List.of(
                new PartidoEliminatorioEstado(torneoId, e1, e4, EtapaEliminatoria.SEMIFINAL, true, 12, 12, e4, "Series extra en cancha"),
                new PartidoEliminatorioEstado(torneoId, e2, e3, EtapaEliminatoria.SEMIFINAL, true, 14, 6, null, null)
        );
        List<CruceGenerado> finalCruces = motor.generarSiguienteRonda(torneoId, semis);
        assertEquals(1, finalCruces.size());
        assertEquals(e4, finalCruces.get(0).equipoLocalId());
        assertEquals(e2, finalCruces.get(0).equipoVisitanteId());
    }

    @Test
    void p17_generarDosVecesMismaRondaNoDuplica() {
        List<SiembraEquipo> siembras = List.of(
                new SiembraEquipo(e1, 1), new SiembraEquipo(e2, 2),
                new SiembraEquipo(e3, 3), new SiembraEquipo(e4, 4)
        );
        List<PartidoEliminatorioEstado> yaCreadas = List.of(
                new PartidoEliminatorioEstado(torneoId, e1, e4, EtapaEliminatoria.SEMIFINAL, false, 0, 0, null, null)
        );
        assertTrue(motor.generarPrimeraRondaEliminacion(torneoId, siembras, yaCreadas).isEmpty());

        List<PartidoEliminatorioEstado> finalYaCreada = List.of(
                new PartidoEliminatorioEstado(torneoId, e1, e2, EtapaEliminatoria.FINAL, false, 0, 0, null, null)
        );
        assertTrue(motor.generarSiguienteRonda(torneoId, finalYaCreada).isEmpty());
    }

    @Test
    void p18_ligaConPlayoffsClasifica14Y23YObtieneCampeon() {
        List<PartidoLigaCerrado> liga = List.of(
                new PartidoLigaCerrado(torneoId, e1, e2, 12, 6, true, true),
                new PartidoLigaCerrado(torneoId, e1, e3, 14, 0, true, true),
                new PartidoLigaCerrado(torneoId, e1, e4, 20, 0, true, true),
                new PartidoLigaCerrado(torneoId, e2, e3, 12, 6, true, true),
                new PartidoLigaCerrado(torneoId, e2, e4, 14, 0, true, true),
                new PartidoLigaCerrado(torneoId, e3, e4, 12, 6, true, true)
        );

        List<CruceGenerado> semis = motor.generarSemifinalesPlayoffs(
                torneoId, List.of(e1, e2, e3, e4), liga, List.of(), ReglasTabla.porDefecto());

        assertEquals(2, semis.size());
        assertEquals(e1, semis.get(0).equipoLocalId());
        assertEquals(e4, semis.get(0).equipoVisitanteId());
        assertEquals(e2, semis.get(1).equipoLocalId());
        assertEquals(e3, semis.get(1).equipoVisitanteId());

        List<PartidoEliminatorioEstado> finalCerrada = List.of(
                new PartidoEliminatorioEstado(torneoId, e1, e2, EtapaEliminatoria.FINAL, true, 18, 12, null, null)
        );
        assertEquals(Optional.of(e1), motor.obtenerCampeonEliminatorio(torneoId, finalCerrada));
    }
    @Test
    void extra_siembrasDuplicadasEnEliminacionRechazadas() {
        List<SiembraEquipo> siembrasInvalidas = List.of(
                new SiembraEquipo(e1, 1),
                new SiembraEquipo(e2, 1),
                new SiembraEquipo(e3, 3),
                new SiembraEquipo(e4, 4)
        );
        assertThrows(IllegalArgumentException.class,
                () -> motor.generarPrimeraRondaEliminacion(torneoId, siembrasInvalidas, List.of()));
    }

    @Test
    void extra_playoffsSinCuartaPlazaRechazados() {
        List<PartidoLigaCerrado> liga3Equipos = List.of(
                new PartidoLigaCerrado(torneoId, e1, e2, 12, 6, true, true),
                new PartidoLigaCerrado(torneoId, e1, e3, 14, 0, true, true),
                new PartidoLigaCerrado(torneoId, e2, e3, 8, 6, true, true)
        );
        assertThrows(IllegalStateException.class, () -> motor.generarSemifinalesPlayoffs(
                torneoId, List.of(e1, e2, e3), liga3Equipos, List.of(), ReglasTabla.porDefecto()));
    }

    @Test
    void extra_ganadorDesempateAjenoAlPartidoNoPermiteAvanzar() {
        List<PartidoEliminatorioEstado> semis = List.of(
                new PartidoEliminatorioEstado(
                        torneoId, e1, e4, EtapaEliminatoria.SEMIFINAL, true, 12, 12, e8, "Error de equipo"),
                new PartidoEliminatorioEstado(
                        torneoId, e2, e3, EtapaEliminatoria.SEMIFINAL, true, 14, 6, null, null)
        );
        assertThrows(IllegalStateException.class, () -> motor.generarSiguienteRonda(torneoId, semis));
    }

    @Test
    void extra_finalProgramadaSinFinalizarNoEntregaCampeon() {
        List<PartidoEliminatorioEstado> finalPendiente = List.of(
                new PartidoEliminatorioEstado(
                        torneoId, e1, e2, EtapaEliminatoria.FINAL, false, 18, 12, null, null)
        );
        assertTrue(motor.obtenerCampeonEliminatorio(torneoId, finalPendiente).isEmpty());
    }
}
