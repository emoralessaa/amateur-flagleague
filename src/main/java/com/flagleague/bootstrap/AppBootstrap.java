package com.flagleague.bootstrap;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.flagleague.application.competition.ClasificacionService;
import com.flagleague.application.competition.ClasificacionServiceImpl;
import com.flagleague.application.competition.FormatoCompetencia;
import com.flagleague.application.competition.FormatoEliminacion;
import com.flagleague.application.competition.FormatoLiga;
import com.flagleague.application.competition.FormatoLigaPlayoffs;
import com.flagleague.application.service.CalendarioService;
import com.flagleague.application.service.PartidoService;
import com.flagleague.application.service.TorneoService;
import com.flagleague.domain.enums.FormatoTorneo;
import com.flagleague.domain.model.Anotacion;
import com.flagleague.domain.repository.AnotacionRepository;
import com.flagleague.domain.repository.CategoriaRepository;
import com.flagleague.domain.repository.EquipoRepository;
import com.flagleague.domain.repository.InscripcionRepository;
import com.flagleague.domain.repository.JugadorRepository;
import com.flagleague.domain.repository.PartidoRepository;
import com.flagleague.domain.repository.TemporadaRepository;
import com.flagleague.domain.repository.TorneoRepository;
import com.flagleague.domain.rules.CalculadoraMarcador;
import com.flagleague.domain.rules.CalculadoraMarcadorPorEventos;
import com.flagleague.domain.rules.ReglaNegocioException;
import com.flagleague.infrastructure.memory.CategoriaRepositoryMemoria;
import com.flagleague.infrastructure.memory.EquipoRepositoryMemoria;
import com.flagleague.infrastructure.memory.InscripcionRepositoryMemoria;
import com.flagleague.infrastructure.memory.JugadorRepositoryMemoria;
import com.flagleague.infrastructure.memory.PartidoRepositoryMemoria;
import com.flagleague.infrastructure.memory.RepositorioMemoriaBase;
import com.flagleague.infrastructure.memory.TemporadaRepositoryMemoria;
import com.flagleague.infrastructure.memory.TorneoRepositoryMemoria;
import com.flagleague.infrastructure.seed.DatosDemo;

import javafx.util.Callback;

public class AppBootstrap {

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

    private boolean inicializado;

    private TemporadaRepository temporadaRepository;
    private CategoriaRepository categoriaRepository;
    private EquipoRepository equipoRepository;
    private JugadorRepository jugadorRepository;
    private TorneoRepository torneoRepository;
    private InscripcionRepository inscripcionRepository;
    private PartidoRepository partidoRepository;
    private AnotacionRepository anotacionRepository;

    private CalculadoraMarcador calculadoraMarcador;
    private TorneoService torneoService;
    private CalendarioService calendarioService;
    private PartidoService partidoService;
    private ClasificacionService clasificacionService;
    private Map<FormatoTorneo, FormatoCompetencia> formatos;
    private DatosDemo datosDemo;

    public AppBootstrap() {
        inicializar();
    }

    private void inicializar() {
        if (inicializado) {
            return;
        }
        // 1. Repositorios en memoria
        this.temporadaRepository = new TemporadaRepositoryMemoria();
        this.categoriaRepository = new CategoriaRepositoryMemoria();
        this.jugadorRepository = new JugadorRepositoryMemoria();
        this.inscripcionRepository = new InscripcionRepositoryMemoria();
        this.partidoRepository = new PartidoRepositoryMemoria();
        this.anotacionRepository = new AnotacionRepositoryMemoria();
        this.equipoRepository = new EquipoRepositoryMemoria(
                jugadorRepository, inscripcionRepository, partidoRepository
        );
        this.torneoRepository = new TorneoRepositoryMemoria(
                inscripcionRepository, partidoRepository
        );

        // 2. Reglas de dominio
        this.calculadoraMarcador = new CalculadoraMarcadorPorEventos();

        // 3. Servicios de aplicación
        this.torneoService = new TorneoService(
                torneoRepository, temporadaRepository, categoriaRepository,
                inscripcionRepository, partidoRepository, anotacionRepository
        );
        this.calendarioService = new CalendarioService(
                torneoRepository, inscripcionRepository, partidoRepository
        );
        this.partidoService = new PartidoService(
                partidoRepository, torneoRepository, anotacionRepository, calculadoraMarcador
        );

        // 4. Motor de clasificación y estrategias de formato
        this.clasificacionService = new ClasificacionServiceImpl(
                torneoRepository, inscripcionRepository, partidoRepository,
                anotacionRepository, calculadoraMarcador
        );
        Map<FormatoTorneo, FormatoCompetencia> mapaFormatos = new EnumMap<>(FormatoTorneo.class);
        mapaFormatos.put(FormatoTorneo.LIGA,
                new FormatoLiga(torneoRepository, calendarioService, clasificacionService));
        mapaFormatos.put(FormatoTorneo.ELIMINACION,
                new FormatoEliminacion(torneoRepository, inscripcionRepository, partidoRepository,
                        anotacionRepository, calendarioService, calculadoraMarcador));
        mapaFormatos.put(FormatoTorneo.LIGA_PLAYOFFS,
                new FormatoLigaPlayoffs(torneoRepository, inscripcionRepository, partidoRepository,
                        anotacionRepository, calendarioService, calculadoraMarcador));
        this.formatos = Map.copyOf(mapaFormatos);

        // 5. Carga única de datos demo
        this.datosDemo = new DatosDemo(
                temporadaRepository, categoriaRepository, equipoRepository,
                jugadorRepository, torneoRepository, inscripcionRepository, partidoRepository
        );
        this.datosDemo.cargar();
        inicializado = true;
    }

    public FormatoCompetencia getFormato(FormatoTorneo formato) {
        FormatoCompetencia estrategia = formatos.get(formato);
        if (estrategia == null) {
            throw new ReglaNegocioException("Formato de competencia no soportado: " + formato);
        }
        return estrategia;
    }

    public Callback<Class<?>, Object> getControllerFactory() {
    return tipo -> {
        try {
            // Cuando Emilio agregue constructores con dependencias en sus 6 controladores,
            // aquí se inyectan los servicios y estrategias correspondientes.
            return tipo.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new IllegalStateException(
                    "No se pudo instanciar el controlador: " + tipo.getName(), e);
        }
    };
}

    public boolean estaInicializado() { return inicializado; }
    public TemporadaRepository getTemporadaRepository() { return temporadaRepository; }
    public CategoriaRepository getCategoriaRepository() { return categoriaRepository; }
    public EquipoRepository getEquipoRepository() { return equipoRepository; }
    public JugadorRepository getJugadorRepository() { return jugadorRepository; }
    public TorneoRepository getTorneoRepository() { return torneoRepository; }
    public InscripcionRepository getInscripcionRepository() { return inscripcionRepository; }
    public PartidoRepository getPartidoRepository() { return partidoRepository; }
    public AnotacionRepository getAnotacionRepository() { return anotacionRepository; }
    public CalculadoraMarcador getCalculadoraMarcador() { return calculadoraMarcador; }
    public TorneoService getTorneoService() { return torneoService; }
    public CalendarioService getCalendarioService() { return calendarioService; }
    public PartidoService getPartidoService() { return partidoService; }
    public ClasificacionService getClasificacionService() { return clasificacionService; }
    public DatosDemo getDatosDemo() { return datosDemo; }
}