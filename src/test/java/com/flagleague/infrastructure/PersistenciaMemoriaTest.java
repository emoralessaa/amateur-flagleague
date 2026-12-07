package com.flagleague.infrastructure;

import com.flagleague.bootstrap.AppBootstrap;
import com.flagleague.domain.enums.*;
import com.flagleague.domain.model.*;
import com.flagleague.domain.repository.EquipoRepository;
import com.flagleague.domain.rules.DatoInvalidoException;
import com.flagleague.domain.rules.ReglaNegocioException;
import com.flagleague.infrastructure.memory.*;
import com.flagleague.infrastructure.seed.DatosDemo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PersistenciaMemoriaTest {

    private TemporadaRepositoryMemoria temporadaRepo;
    private CategoriaRepositoryMemoria categoriaRepo;
    private JugadorRepositoryMemoria jugadorRepo;
    private InscripcionRepositoryMemoria inscripcionRepo;
    private PartidoRepositoryMemoria partidoRepo;
    private EquipoRepositoryMemoria equipoRepo;
    private TorneoRepositoryMemoria torneoRepo;

    @BeforeEach
    void setUp() {
        temporadaRepo = new TemporadaRepositoryMemoria();
        categoriaRepo = new CategoriaRepositoryMemoria();
        jugadorRepo = new JugadorRepositoryMemoria();
        inscripcionRepo = new InscripcionRepositoryMemoria();
        partidoRepo = new PartidoRepositoryMemoria();
        equipoRepo = new EquipoRepositoryMemoria(jugadorRepo, inscripcionRepo, partidoRepo);
        torneoRepo = new TorneoRepositoryMemoria(inscripcionRepo, partidoRepo);
    }

    @Test
    void c01_guardarEquipoValido() {
        Equipo equipo = new Equipo("Águilas Cancún");
        Equipo guardado = equipoRepo.guardar(equipo);

        assertEquals(equipo.getId(), guardado.getId());
        assertEquals(1, equipoRepo.listar().size());
    }

    @Test
    void c02_buscarEquipoExistente() {
        Equipo equipo = new Equipo("Tigres Maya");
        equipoRepo.guardar(equipo);

        Optional<Equipo> encontrado = equipoRepo.buscarPorId(equipo.getId());
        assertTrue(encontrado.isPresent());
        assertEquals("Tigres Maya", encontrado.get().getNombre());
    }

    @Test
    void c03_buscarUuidInexistente() {
        Optional<Equipo> resultado = equipoRepo.buscarPorId(UUID.randomUUID());
        assertTrue(resultado.isEmpty());
    }

    @Test
    void c04_actualizarEquipoConMismoUuid() {
        UUID id = UUID.randomUUID();
        equipoRepo.guardar(new Equipo(id, "Halcones Original", true));

        Equipo actualizado = new Equipo(id, "Halcones Renovado", true);
        equipoRepo.guardar(actualizado);

        assertEquals(1, equipoRepo.listar().size());
        assertEquals("Halcones Renovado", equipoRepo.buscarPorId(id).orElseThrow().getNombre());
    }

    @Test
    void c05_guardarEntidadNulaLanzaExcepcion() {
        assertThrows(DatoInvalidoException.class, () -> equipoRepo.guardar(null));
        assertThrows(DatoInvalidoException.class, () -> equipoRepo.buscarPorId(null));
        assertThrows(DatoInvalidoException.class, () -> equipoRepo.eliminar(null));
    }

    @Test
    void c06_listarDevuelveCopiaDefensivaIndependiente() {
        equipoRepo.guardar(new Equipo("Panteras Sur"));
        equipoRepo.guardar(new Equipo("Titanes Flag"));

        List<Equipo> copia = equipoRepo.listar();
        copia.clear();

        assertEquals(2, equipoRepo.listar().size());
    }

    @Test
    void c07_buscarJugadoresPorEquipoNoMezclaEquipos() {
        Equipo equipoA = equipoRepo.guardar(new Equipo("Equipo A"));
        Equipo equipoB = equipoRepo.guardar(new Equipo("Equipo B"));

        jugadorRepo.guardar(new Jugador(equipoA.getId(), "Carlos", LocalDate.of(2005, 5, 10), Rama.VARONIL));
        jugadorRepo.guardar(new Jugador(equipoA.getId(), "Luis", LocalDate.of(2004, 3, 20), Rama.VARONIL));
        jugadorRepo.guardar(new Jugador(equipoB.getId(), "Mario", LocalDate.of(2003, 8, 15), Rama.VARONIL));

        List<Jugador> jugadoresA = jugadorRepo.buscarPorEquipo(equipoA.getId());
        assertEquals(2, jugadoresA.size());
        assertTrue(jugadoresA.stream().allMatch(j -> j.getEquipoId().equals(equipoA.getId())));
    }

    @Test
    void c08_existeNombreDetectaEquivalenciaNormalizada() {
        equipoRepo.guardar(new Equipo("  Águilas   Cancún "));

        assertTrue(equipoRepo.existeNombre("águilas cancún"));
        assertTrue(equipoRepo.existeNombre("ÁGUILAS CANCÚN"));
        assertFalse(equipoRepo.existeNombre("Tigres Cancún"));
    }

    @Test
    void c09_registrarInscripcionYDetectarDuplicado() {
        UUID torneoX = UUID.randomUUID();
        UUID equipoA = UUID.randomUUID();

        inscripcionRepo.guardar(new Inscripcion(torneoX, equipoA, 1));
        assertTrue(inscripcionRepo.existe(torneoX, equipoA));

        assertThrows(ReglaNegocioException.class, () ->
                inscripcionRepo.guardar(new Inscripcion(torneoX, equipoA, 2))
        );
    }

    @Test
    void c10_consultarInscripcionesPorTorneoNoMezclaTorneos() {
        UUID torneoX = UUID.randomUUID();
        UUID torneoY = UUID.randomUUID();

        inscripcionRepo.guardar(new Inscripcion(torneoX, UUID.randomUUID(), 1));
        inscripcionRepo.guardar(new Inscripcion(torneoY, UUID.randomUUID(), 1));
        inscripcionRepo.guardar(new Inscripcion(torneoY, UUID.randomUUID(), 2));

        List<Inscripcion> delTorneoY = inscripcionRepo.buscarPorTorneo(torneoY);
        assertEquals(2, delTorneoY.size());
        assertTrue(delTorneoY.stream().allMatch(i -> i.getTorneoId().equals(torneoY)));
    }

    @Test
    void c11_consultarPartidosPorTorneoNoMezclaTorneos() {
        UUID torneoX = UUID.randomUUID();
        UUID torneoY = UUID.randomUUID();
        UUID e1 = UUID.randomUUID();
        UUID e2 = UUID.randomUUID();

        partidoRepo.guardar(new Partido(torneoX, e1, e2, LocalDateTime.of(2026, 4, 1, 10, 0), 1, Etapa.LIGA));
        partidoRepo.guardar(new Partido(torneoY, e1, e2, LocalDateTime.of(2026, 4, 2, 10, 0), 1, Etapa.SEMIFINAL));

        List<Partido> partidosX = partidoRepo.buscarPorTorneo(torneoX);
        assertEquals(1, partidosX.size());
        assertEquals(torneoX, partidosX.get(0).getTorneoId());
    }

    @Test
    void c12_eliminarConReferenciaHistoricaEsRechazado() {
        Temporada temp = temporadaRepo.guardar(new Temporada("2026", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31)));
        Categoria cat = categoriaRepo.guardar(new Categoria("Varonil", Rama.VARONIL, 18, 40));
        Torneo torneo = torneoRepo.guardar(new Torneo(temp.getId(), cat.getId(), Modalidad.CINCO, FormatoTorneo.LIGA));
        Equipo equipo = equipoRepo.guardar(new Equipo("Guerreros"));

        inscripcionRepo.guardar(new Inscripcion(torneo.getId(), equipo.getId(), 1));

        assertThrows(ReglaNegocioException.class, () -> equipoRepo.eliminar(equipo.getId()));
        assertThrows(ReglaNegocioException.class, () -> torneoRepo.eliminar(torneo.getId()));
    }

    @Test
    void c13_dosConsumidoresCompartenMismoRepositorioEnSesion() {
        EquipoRepository repoCompartido = equipoRepo;
        EquipoRepository mismoRepoEnOtroServicio = repoCompartido;

        Equipo creado = repoCompartido.guardar(new Equipo("Compartidos FC"));
        assertTrue(mismoRepoEnOtroServicio.buscarPorId(creado.getId()).isPresent());
    }

    @Test
    void c14_datosDemoCargaUnaSolaVezSinDuplicados() {
        DatosDemo demo = new DatosDemo(
                temporadaRepo, categoriaRepo, equipoRepo,
                jugadorRepo, torneoRepo, inscripcionRepo, partidoRepo
        );

        demo.cargar();
        demo.cargar();

        assertEquals(1, temporadaRepo.listar().size());
        assertEquals(2, categoriaRepo.listar().size());
        assertEquals(8, equipoRepo.listar().size());
        assertEquals(48, jugadorRepo.listar().size());
        assertEquals(2, torneoRepo.listar().size());
        assertEquals(8, inscripcionRepo.listar().size());
        assertEquals(4, partidoRepo.listar().size());

        AppBootstrap bootstrap = new AppBootstrap();
        assertEquals(8, bootstrap.getEquipoRepository().listar().size());
        assertEquals(48, bootstrap.getJugadorRepository().listar().size());
    }
}
