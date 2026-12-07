package com.flagleague.bootstrap;

import com.flagleague.domain.repository.*;
import com.flagleague.infrastructure.memory.*;
import com.flagleague.infrastructure.seed.DatosDemo;

public class AppBootstrap {

    private boolean inicializado;
    private TemporadaRepository temporadaRepository;
    private CategoriaRepository categoriaRepository;
    private EquipoRepository equipoRepository;
    private JugadorRepository jugadorRepository;
    private TorneoRepository torneoRepository;
    private InscripcionRepository inscripcionRepository;
    private PartidoRepository partidoRepository;
    private DatosDemo datosDemo;

    public AppBootstrap() {
        inicializar();
    }

    private void inicializar() {
        if (inicializado) {
            return;
        }
        this.temporadaRepository = new TemporadaRepositoryMemoria();
        this.categoriaRepository = new CategoriaRepositoryMemoria();
        this.jugadorRepository = new JugadorRepositoryMemoria();
        this.inscripcionRepository = new InscripcionRepositoryMemoria();
        this.partidoRepository = new PartidoRepositoryMemoria();
        this.equipoRepository = new EquipoRepositoryMemoria(
                jugadorRepository, inscripcionRepository, partidoRepository
        );
        this.torneoRepository = new TorneoRepositoryMemoria(
                inscripcionRepository, partidoRepository
        );

        this.datosDemo = new DatosDemo(
                temporadaRepository, categoriaRepository, equipoRepository,
                jugadorRepository, torneoRepository, inscripcionRepository, partidoRepository
        );
        this.datosDemo.cargar();
        inicializado = true;
    }

    public boolean estaInicializado() { return inicializado; }
    public TemporadaRepository getTemporadaRepository() { return temporadaRepository; }
    public CategoriaRepository getCategoriaRepository() { return categoriaRepository; }
    public EquipoRepository getEquipoRepository() { return equipoRepository; }
    public JugadorRepository getJugadorRepository() { return jugadorRepository; }
    public TorneoRepository getTorneoRepository() { return torneoRepository; }
    public InscripcionRepository getInscripcionRepository() { return inscripcionRepository; }
    public PartidoRepository getPartidoRepository() { return partidoRepository; }
    public DatosDemo getDatosDemo() { return datosDemo; }
}
