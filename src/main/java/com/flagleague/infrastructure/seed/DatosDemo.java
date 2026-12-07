package com.flagleague.infrastructure.seed;

import com.flagleague.domain.enums.*;
import com.flagleague.domain.model.*;
import com.flagleague.domain.repository.*;
import com.flagleague.infrastructure.memory.RepositorioMemoriaBase;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class DatosDemo {

    public static final UUID TEMPORADA_2026_ID = UUID.fromString("10000000-0000-0000-0000-000000000001");
    public static final UUID CATEGORIA_VARONIL_ID = UUID.fromString("20000000-0000-0000-0000-000000000001");
    public static final UUID CATEGORIA_MIXTA_ID = UUID.fromString("20000000-0000-0000-0000-000000000002");
    public static final UUID TORNEO_LIGA_5V5_ID = UUID.fromString("50000000-0000-0000-0000-000000000001");
    public static final UUID TORNEO_ELIM_7V7_ID = UUID.fromString("50000000-0000-0000-0000-000000000002");

    private final TemporadaRepository temporadaRepository;
    private final CategoriaRepository categoriaRepository;
    private final EquipoRepository equipoRepository;
    private final JugadorRepository jugadorRepository;
    private final TorneoRepository torneoRepository;
    private final InscripcionRepository inscripcionRepository;
    private final PartidoRepository partidoRepository;
    private boolean cargado;

    public DatosDemo(
            TemporadaRepository temporadaRepository,
            CategoriaRepository categoriaRepository,
            EquipoRepository equipoRepository,
            JugadorRepository jugadorRepository,
            TorneoRepository torneoRepository,
            InscripcionRepository inscripcionRepository,
            PartidoRepository partidoRepository
    ) {
        this.temporadaRepository = Objects.requireNonNull(temporadaRepository);
        this.categoriaRepository = Objects.requireNonNull(categoriaRepository);
        this.equipoRepository = Objects.requireNonNull(equipoRepository);
        this.jugadorRepository = Objects.requireNonNull(jugadorRepository);
        this.torneoRepository = Objects.requireNonNull(torneoRepository);
        this.inscripcionRepository = Objects.requireNonNull(inscripcionRepository);
        this.partidoRepository = Objects.requireNonNull(partidoRepository);
    }

    public void cargar() {
        if (cargado || temporadaRepository.buscarPorId(TEMPORADA_2026_ID).isPresent()) {
            cargado = true;
            return;
        }

        temporadaRepository.guardar(new Temporada(
                TEMPORADA_2026_ID, "Temporada Primavera-Otoño 2026",
                LocalDate.of(2026, 1, 15), LocalDate.of(2026, 12, 15)
        ));

        categoriaRepository.guardar(new Categoria(CATEGORIA_VARONIL_ID, "Libre Varonil", Rama.VARONIL, 18, 45));
        categoriaRepository.guardar(new Categoria(CATEGORIA_MIXTA_ID, "Libre Mixta", Rama.MIXTA, 18, 45));

        List<String> nombresEquipos = List.of(
                "Águilas Cancún", "Tigres Maya", "Halcones Caribe", "Panteras Sur",
                "Relámpagos Mix", "Titanes Flag", "Huracanes Costa", "Guerreros Sol"
        );

        UUID[] equipoIds = new UUID[8];
        for (int i = 0; i < 8; i++) {
            equipoIds[i] = UUID.fromString(String.format("30000000-0000-0000-0000-%012d", i + 1));
            equipoRepository.guardar(new Equipo(equipoIds[i], nombresEquipos.get(i), true));
        }

        int jugadorSeq = 1;
        for (int i = 0; i < 8; i++) {
            int plantillaSize = (i < 4) ? 5 : 7;
            for (int j = 1; j <= plantillaSize; j++) {
                UUID jugId = UUID.fromString(String.format("40000000-0000-0000-0000-%012d", jugadorSeq++));
                Rama ramaJugador = (i < 4) ? Rama.VARONIL : (j % 2 == 0 ? Rama.FEMENIL : Rama.VARONIL);
                LocalDate nacimiento = LocalDate.of(2001 + (j % 4), (j % 12) + 1, 10);
                jugadorRepository.guardar(new Jugador(
                        jugId, equipoIds[i], "Jugador " + (i + 1) + "-" + j, nacimiento, ramaJugador, true
                ));
            }
        }

        torneoRepository.guardar(new Torneo(
                TORNEO_LIGA_5V5_ID, TEMPORADA_2026_ID, CATEGORIA_VARONIL_ID,
                Modalidad.CINCO, FormatoTorneo.LIGA_PLAYOFFS, new ConfiguracionTorneo(), new ReglamentoAnotaciones()
        ));
        torneoRepository.guardar(new Torneo(
                TORNEO_ELIM_7V7_ID, TEMPORADA_2026_ID, CATEGORIA_MIXTA_ID,
                Modalidad.SIETE, FormatoTorneo.ELIMINACION, new ConfiguracionTorneo(), new ReglamentoAnotaciones()
        ));

        for (int i = 0; i < 4; i++) {
            UUID inscLiga = UUID.fromString(String.format("60000000-0000-0000-0000-%012d", i + 1));
            inscripcionRepository.guardar(new Inscripcion(inscLiga, TORNEO_LIGA_5V5_ID, equipoIds[i], i + 1));

            UUID inscElim = UUID.fromString(String.format("60000000-0000-0000-0000-%012d", i + 5));
            inscripcionRepository.guardar(new Inscripcion(inscElim, TORNEO_ELIM_7V7_ID, equipoIds[i + 4], i + 1));
        }

        partidoRepository.guardar(new Partido(
                UUID.fromString("70000000-0000-0000-0000-000000000001"),
                TORNEO_LIGA_5V5_ID, equipoIds[0], equipoIds[1], LocalDateTime.of(2026, 3, 14, 10, 0), 1, Etapa.LIGA
        ));
        partidoRepository.guardar(new Partido(
                UUID.fromString("70000000-0000-0000-0000-000000000002"),
                TORNEO_LIGA_5V5_ID, equipoIds[2], equipoIds[3], LocalDateTime.of(2026, 3, 14, 11, 30), 1, Etapa.LIGA
        ));
        partidoRepository.guardar(new Partido(
                UUID.fromString("70000000-0000-0000-0000-000000000003"),
                TORNEO_ELIM_7V7_ID, equipoIds[4], equipoIds[7], LocalDateTime.of(2026, 3, 21, 10, 0), 1, Etapa.SEMIFINAL
        ));
        partidoRepository.guardar(new Partido(
                UUID.fromString("70000000-0000-0000-0000-000000000004"),
                TORNEO_ELIM_7V7_ID, equipoIds[5], equipoIds[6], LocalDateTime.of(2026, 3, 21, 11, 30), 1, Etapa.SEMIFINAL
        ));

        cargado = true;
    }

    public void reiniciarParaPruebas() {
        limpiarSiEsMemoria(partidoRepository);
        limpiarSiEsMemoria(inscripcionRepository);
        limpiarSiEsMemoria(torneoRepository);
        limpiarSiEsMemoria(jugadorRepository);
        limpiarSiEsMemoria(equipoRepository);
        limpiarSiEsMemoria(categoriaRepository);
        limpiarSiEsMemoria(temporadaRepository);
        cargado = false;
        cargar();
    }

    private void limpiarSiEsMemoria(Repository<?> repo) {
        if (repo instanceof RepositorioMemoriaBase<?> base) {
            base.limpiar();
        }
    }
}
