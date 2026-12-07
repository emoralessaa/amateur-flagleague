package com.flagleague.integration;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.flagleague.application.competition.ClasificacionService;
import com.flagleague.application.competition.ClasificacionServiceImpl;
import com.flagleague.application.competition.FormatoCompetencia;
import com.flagleague.application.competition.FormatoEliminacion;
import com.flagleague.application.competition.FormatoLiga;
import com.flagleague.application.competition.FormatoLigaPlayoffs;
import com.flagleague.application.service.CalendarioService;
import com.flagleague.application.service.PartidoService;
import com.flagleague.application.service.TorneoService;
import com.flagleague.bootstrap.AppBootstrap;
import com.flagleague.domain.enums.Etapa;
import com.flagleague.domain.enums.FormatoTorneo;
import com.flagleague.domain.enums.Modalidad;
import com.flagleague.domain.enums.Rama;
import com.flagleague.domain.enums.TipoAnotacion;
import com.flagleague.domain.model.Anotacion;
import com.flagleague.domain.model.Categoria;
import com.flagleague.domain.model.FilaPosiciones;
import com.flagleague.domain.model.Inscripcion;
import com.flagleague.domain.model.Partido;
import com.flagleague.domain.model.Temporada;
import com.flagleague.domain.model.Torneo;
import com.flagleague.domain.repository.AnotacionRepository;
import com.flagleague.domain.repository.CategoriaRepository;
import com.flagleague.domain.repository.InscripcionRepository;
import com.flagleague.domain.repository.PartidoRepository;
import com.flagleague.domain.repository.TemporadaRepository;
import com.flagleague.domain.repository.TorneoRepository;
import com.flagleague.domain.rules.CalculadoraMarcador;
import com.flagleague.domain.rules.CalculadoraMarcadorPorEventos;
import com.flagleague.infrastructure.memory.CategoriaRepositoryMemoria;
import com.flagleague.infrastructure.memory.InscripcionRepositoryMemoria;
import com.flagleague.infrastructure.memory.PartidoRepositoryMemoria;
import com.flagleague.infrastructure.memory.RepositorioMemoriaBase;
import com.flagleague.infrastructure.memory.TemporadaRepositoryMemoria;
import com.flagleague.infrastructure.memory.TorneoRepositoryMemoria;

class IntegracionSistemaTest {

    private static final class AnotacionRepositoryMemoria
            extends RepositorioMemoriaBase<Anotacion>
            implements AnotacionRepository {

       AnotacionRepositoryMemoria() {
            super(Anotacion::getId, "anotación");
        }
        @Override
        public List<Anotacion> buscarPorPartido(UUID partidoId) {
            return listar().stream()
                    .filter(a -> partidoId.equals(a.getPartidoId()))
                    .toList();
        }
    }

    private TemporadaRepository temporadaRepo;
    private CategoriaRepository categoriaRepo;
    private InscripcionRepository inscripcionRepo;
    private PartidoRepository partidoRepo;
    private AnotacionRepository anotacionRepo;
    private TorneoRepository torneoRepo;
    private CalculadoraMarcador calculadora;

    private TorneoService torneoService;
    private CalendarioService calendarioService;
    private PartidoService partidoService;
    private ClasificacionService clasificacionService;

    private FormatoCompetencia formatoLiga;
    private FormatoCompetencia formatoEliminacion;
    private FormatoCompetencia formatoLigaPlayoffs;

    private Temporada temporada;
    private Categoria categoria;

    @BeforeEach
    void setUp() {
        temporadaRepo = new TemporadaRepositoryMemoria();
        categoriaRepo = new CategoriaRepositoryMemoria();
        inscripcionRepo = new InscripcionRepositoryMemoria();
        partidoRepo = new PartidoRepositoryMemoria();
        anotacionRepo = new AnotacionRepositoryMemoria();
        torneoRepo = new TorneoRepositoryMemoria(inscripcionRepo, partidoRepo);
        calculadora = new CalculadoraMarcadorPorEventos();

        torneoService = new TorneoService(
                torneoRepo, temporadaRepo, categoriaRepo, inscripcionRepo, partidoRepo, anotacionRepo);
        calendarioService = new CalendarioService(torneoRepo, inscripcionRepo, partidoRepo);
        partidoService = new PartidoService(partidoRepo, torneoRepo, anotacionRepo, calculadora);
        clasificacionService = new ClasificacionServiceImpl(
                torneoRepo, inscripcionRepo, partidoRepo, anotacionRepo, calculadora);

        formatoLiga = new FormatoLiga(torneoRepo, calendarioService, clasificacionService);
        formatoEliminacion = new FormatoEliminacion(
                torneoRepo, inscripcionRepo, partidoRepo, anotacionRepo, calendarioService, calculadora);
        formatoLigaPlayoffs = new FormatoLigaPlayoffs(
                torneoRepo, inscripcionRepo, partidoRepo, anotacionRepo, calendarioService, calculadora);

        temporada = new Temporada("Otoño 2026", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 15));
        temporadaRepo.guardar(temporada);
        categoria = new Categoria("Libre Mixta", Rama.MIXTA, 18, 45);
        categoriaRepo.guardar(categoria);
    }

    private List<UUID> inscribirEquipos(UUID torneoId, int cantidad) {
        UUID[] ids = new UUID[cantidad];
        for (int i = 0; i < cantidad; i++) {
            UUID equipoId = UUID.randomUUID();
            inscripcionRepo.guardar(new Inscripcion(torneoId, equipoId, i + 1));
            ids[i] = equipoId;
        }
        return List.of(ids);
    }

    private void jugarYFinalizarConVictoria(Partido p, UUID ganadorId) {
        partidoService.iniciarPartido(p.getId());
        partidoService.registrarAnotacion(p.getId(), ganadorId, TipoAnotacion.TOUCHDOWN, null);
        partidoService.finalizarPartido(p.getId(), null, null);
    }

    @Test
    void int01_dominioServicioYClasificacionIntegrados() {
        Torneo torneo = torneoService.crearTorneo(
                temporada.getId(), categoria.getId(), Modalidad.CINCO, FormatoTorneo.LIGA, null);
        List<UUID> eq = inscribirEquipos(torneo.getId(), 4);
        torneoService.iniciarTorneo(torneo.getId());

        List<Partido> partidos = formatoLiga.generarPrimeraFase(torneo.getId());
        Partido primero = partidos.get(0);

        partidoService.iniciarPartido(primero.getId());
        partidoService.registrarAnotacion(primero.getId(), primero.getEquipoLocalId(), TipoAnotacion.TOUCHDOWN, null);
        Anotacion td = partidoService.listarAnotaciones(primero.getId()).get(0);
        partidoService.registrarAnotacion(primero.getId(), primero.getEquipoLocalId(), TipoAnotacion.CONVERSION_2, td.getId());
        partidoService.finalizarPartido(primero.getId(), null, null);

        List<FilaPosiciones> tabla = clasificacionService.calcular(torneo.getId());
        assertEquals(primero.getEquipoLocalId(), tabla.get(0).getEquipoId());
        assertEquals(8, tabla.get(0).getPuntosFavor());
        assertEquals(3, tabla.get(0).getPuntosTabla());
    }

    @Test
    void int02_repositoriosCompartidosEntreServicios() {
        Torneo torneo = torneoService.crearTorneo(
                temporada.getId(), categoria.getId(), Modalidad.CINCO, FormatoTorneo.LIGA, null);
        inscribirEquipos(torneo.getId(), 4);

        List<Partido> generados = calendarioService.generarCalendarioLiga(torneo.getId());
        assertEquals(6, partidoRepo.buscarPorTorneo(torneo.getId()).size());
        assertEquals(generados.size(), calendarioService.partidosDeEtapa(torneo.getId(), Etapa.LIGA).size());
        assertEquals(4, clasificacionService.calcular(torneo.getId()).size());
    }

    @Test
    void int03_ligaDeCuatroEquiposHastaCampeon() {
        Torneo torneo = torneoService.crearTorneo(
                temporada.getId(), categoria.getId(), Modalidad.CINCO, FormatoTorneo.LIGA, null);
        List<UUID> eq = inscribirEquipos(torneo.getId(), 4);
        torneoService.iniciarTorneo(torneo.getId());

        List<Partido> partidos = formatoLiga.generarPrimeraFase(torneo.getId());
        assertEquals(6, partidos.size());

        UUID favorito = eq.get(0);
        for (Partido p : partidos) {
            UUID ganador = (p.getEquipoLocalId().equals(favorito) || p.getEquipoVisitanteId().equals(favorito))
                    ? favorito
                    : p.getEquipoLocalId();
            jugarYFinalizarConVictoria(p, ganador);
        }

        assertEquals(Optional.of(favorito), formatoLiga.obtenerCampeon(torneo.getId()));
        assertTrue(formatoLiga.generarSiguienteFase(torneo.getId()).isEmpty());
    }

    @Test
    void int04_ligaConPlayoffsCompletaHastaCampeon() {
        Torneo torneo = torneoService.crearTorneo(
                temporada.getId(), categoria.getId(), Modalidad.CINCO, FormatoTorneo.LIGA_PLAYOFFS, null);
        List<UUID> eq = inscribirEquipos(torneo.getId(), 4);
        torneoService.iniciarTorneo(torneo.getId());

        List<Partido> liga = formatoLigaPlayoffs.generarPrimeraFase(torneo.getId());
        for (Partido p : liga) {
            int idxLocal = eq.indexOf(p.getEquipoLocalId());
            int idxVis = eq.indexOf(p.getEquipoVisitanteId());
            UUID ganador = (idxLocal < idxVis) ? p.getEquipoLocalId() : p.getEquipoVisitanteId();
            jugarYFinalizarConVictoria(p, ganador);
        }

        List<Partido> semis = formatoLigaPlayoffs.generarSiguienteFase(torneo.getId());
        assertEquals(2, semis.size());
        assertEquals(Etapa.SEMIFINAL, semis.get(0).getEtapa());
        jugarYFinalizarConVictoria(semis.get(0), semis.get(0).getEquipoLocalId());
        jugarYFinalizarConVictoria(semis.get(1), semis.get(1).getEquipoLocalId());

        List<Partido> finalList = formatoLigaPlayoffs.generarSiguienteFase(torneo.getId());
        assertEquals(1, finalList.size());
        assertEquals(Etapa.FINAL, finalList.get(0).getEtapa());

        UUID campeonEsperado = finalList.get(0).getEquipoLocalId();
        jugarYFinalizarConVictoria(finalList.get(0), campeonEsperado);

        assertEquals(Optional.of(campeonEsperado), formatoLigaPlayoffs.obtenerCampeon(torneo.getId()));
    }

    @Test
    void int05_eliminacion7v7ConDesempateExternoDocumentado() {
        Torneo torneo = torneoService.crearTorneo(
                temporada.getId(), categoria.getId(), Modalidad.SIETE, FormatoTorneo.ELIMINACION, null);
        inscribirEquipos(torneo.getId(), 4);
        torneoService.iniciarTorneo(torneo.getId());

        List<Partido> semis = formatoEliminacion.generarPrimeraFase(torneo.getId());
        assertEquals(2, semis.size());

        Partido semi1 = semis.get(0);
        partidoService.iniciarPartido(semi1.getId());
        partidoService.finalizarPartido(semi1.getId(), semi1.getEquipoVisitanteId(), "Series extra 7v7");

        Partido semi2 = semis.get(1);
        jugarYFinalizarConVictoria(semi2, semi2.getEquipoLocalId());

        List<Partido> finalList = formatoEliminacion.generarSiguienteFase(torneo.getId());
        assertEquals(1, finalList.size());
        assertEquals(semi1.getEquipoVisitanteId(), finalList.get(0).getEquipoLocalId());

        jugarYFinalizarConVictoria(finalList.get(0), semi1.getEquipoVisitanteId());
        assertEquals(Optional.of(semi1.getEquipoVisitanteId()), formatoEliminacion.obtenerCampeon(torneo.getId()));
    }

    @Test
    void int06_aislamientoEntreTorneos5v5Y7v7() {
        Torneo torneoA = torneoService.crearTorneo(
                temporada.getId(), categoria.getId(), Modalidad.CINCO, FormatoTorneo.LIGA, null);
        Torneo torneoB = torneoService.crearTorneo(
                temporada.getId(), categoria.getId(), Modalidad.SIETE, FormatoTorneo.LIGA, null);

        inscribirEquipos(torneoA.getId(), 4);
        inscribirEquipos(torneoB.getId(), 4);
        torneoService.iniciarTorneo(torneoA.getId());
        torneoService.iniciarTorneo(torneoB.getId());

        formatoLiga.generarPrimeraFase(torneoA.getId());
        List<Partido> partidosB = formatoLiga.generarPrimeraFase(torneoB.getId());
        for (Partido p : partidosB) {
            jugarYFinalizarConVictoria(p, p.getEquipoLocalId());
        }

        List<FilaPosiciones> tablaA = clasificacionService.calcular(torneoA.getId());
        for (FilaPosiciones fila : tablaA) {
            assertEquals(0, fila.getJugados());
        }
        assertTrue(formatoLiga.obtenerCampeon(torneoA.getId()).isEmpty());
    }

    @Test
    void int07_reintentosDeGeneracionSinDuplicados() {
        Torneo torneo = torneoService.crearTorneo(
                temporada.getId(), categoria.getId(), Modalidad.CINCO, FormatoTorneo.LIGA, null);
        inscribirEquipos(torneo.getId(), 4);

        List<Partido> primera = formatoLiga.generarPrimeraFase(torneo.getId());
        List<Partido> segunda = formatoLiga.generarPrimeraFase(torneo.getId());

        assertEquals(6, primera.size());
        assertEquals(6, segunda.size());
        assertEquals(6, partidoRepo.buscarPorTorneo(torneo.getId()).size());
    }

    @Test
    void int08_appBootstrapCargaDatosDemoUnaVezYComparteRepositorios() {
        AppBootstrap bootstrap = new AppBootstrap();
        assertTrue(bootstrap.estaInicializado());
        assertFalse(bootstrap.getTorneoRepository().listar().isEmpty());
        assertEquals(2, bootstrap.getTorneoRepository().listar().size());
        assertEquals(8, bootstrap.getEquipoRepository().listar().size());

        int totalInscripciones = bootstrap.getInscripcionRepository().listar().size();
        assertEquals(8, totalInscripciones);
    }
}