package com.flagleague.application.service;

import com.flagleague.domain.enums.EstadoTorneo;
import com.flagleague.domain.enums.FormatoTorneo;
import com.flagleague.domain.enums.Modalidad;
import com.flagleague.domain.model.ConfiguracionTorneo;
import com.flagleague.domain.model.Partido;
import com.flagleague.domain.model.ReglamentoAnotaciones;
import com.flagleague.domain.model.Torneo;
import com.flagleague.domain.repository.AnotacionRepository;
import com.flagleague.domain.repository.CategoriaRepository;
import com.flagleague.domain.repository.InscripcionRepository;
import com.flagleague.domain.repository.PartidoRepository;
import com.flagleague.domain.repository.TemporadaRepository;
import com.flagleague.domain.repository.TorneoRepository;
import com.flagleague.domain.rules.ReglaNegocioException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class TorneoService {

    private TorneoRepository torneoRepository;
    private TemporadaRepository temporadaRepository;
    private CategoriaRepository categoriaRepository;
    private InscripcionRepository inscripcionRepository;
    private PartidoRepository partidoRepository;
    private AnotacionRepository anotacionRepository;

    public TorneoService(TorneoRepository torneoRepository, TemporadaRepository temporadaRepository,
                         CategoriaRepository categoriaRepository, InscripcionRepository inscripcionRepository,
                         PartidoRepository partidoRepository, AnotacionRepository anotacionRepository) {
        this.torneoRepository = torneoRepository;
        this.temporadaRepository = temporadaRepository;
        this.categoriaRepository = categoriaRepository;
        this.inscripcionRepository = inscripcionRepository;
        this.partidoRepository = partidoRepository;
        this.anotacionRepository = anotacionRepository;
    }

    public Torneo crearTorneo(UUID temporadaId, UUID categoriaId, Modalidad modalidad,
                              FormatoTorneo formato, ConfiguracionTorneo configuracion) {
        if (temporadaId == null || temporadaRepository.buscarPorId(temporadaId).isEmpty()) {
            throw new ReglaNegocioException("La temporada no existe");
        }
        if (categoriaId == null || categoriaRepository.buscarPorId(categoriaId).isEmpty()) {
            throw new ReglaNegocioException("La categoria no existe");
        }
        if (modalidad == null) {
            throw new ReglaNegocioException("Elige la modalidad (5 o 7)");
        }
        if (formato == null) {
            throw new ReglaNegocioException("Elige el formato del torneo");
        }
        if (configuracion == null) {
            configuracion = new ConfiguracionTorneo();
        }
        Torneo torneo = new Torneo(temporadaId, categoriaId, modalidad, formato, configuracion);
        torneoRepository.guardar(torneo);
        return torneo;
    }

    public List<Torneo> listarTorneos() {
        return torneoRepository.listar();
    }

    public List<Torneo> listarPorTemporada(UUID temporadaId) {
        List<Torneo> resultado = new ArrayList<>();
        for (Torneo t : torneoRepository.listar()) {
            if (t.getTemporadaId().equals(temporadaId)) {
                resultado.add(t);
            }
        }
        return resultado;
    }

    public Torneo buscarTorneo(UUID id) {
        Optional<Torneo> torneo = torneoRepository.buscarPorId(id);
        if (torneo.isEmpty()) {
            throw new ReglaNegocioException("El torneo no existe");
        }
        return torneo.get();
    }

    public Torneo iniciarTorneo(UUID torneoId) {
        Torneo torneo = buscarTorneo(torneoId);
        int equipos = inscripcionRepository.buscarPorTorneo(torneoId).size();

        if (torneo.getFormato() == FormatoTorneo.ELIMINACION) {
            if (equipos != 4 && equipos != 8) {
                throw new ReglaNegocioException("Un torneo de eliminacion necesita 4 u 8 equipos inscritos");
            }
        } else {
            if (equipos < 4 || equipos > 8) {
                throw new ReglaNegocioException("Una liga necesita entre 4 y 8 equipos inscritos");
            }
        }
        torneo.iniciar();
        torneoRepository.guardar(torneo);
        return torneo;
    }

    public Torneo cambiarConfiguracion(UUID torneoId, ConfiguracionTorneo configuracion) {
        Torneo torneo = buscarTorneo(torneoId);
        torneo.actualizarConfiguracion(configuracion);
        torneoRepository.guardar(torneo);
        return torneo;
    }

    // el reglamento de puntos no se puede cambiar si ya hay anotaciones en el torneo
    public Torneo cambiarReglamento(UUID torneoId, ReglamentoAnotaciones reglamento) {
        Torneo torneo = buscarTorneo(torneoId);
        if (tieneAnotaciones(torneoId)) {
            throw new ReglaNegocioException("Ya hay anotaciones en este torneo, no se puede cambiar el reglamento");
        }
        torneo.actualizarReglamento(reglamento);
        torneoRepository.guardar(torneo);
        return torneo;
    }

    public boolean tieneAnotaciones(UUID torneoId) {
        for (Partido p : partidoRepository.buscarPorTorneo(torneoId)) {
            if (!anotacionRepository.buscarPorPartido(p.getId()).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    // si ya tiene inscripciones o partidos no se borra
    public void eliminarTorneo(UUID torneoId) {
        Torneo torneo = buscarTorneo(torneoId);
        if (torneo.getEstado() != EstadoTorneo.BORRADOR
                || !inscripcionRepository.buscarPorTorneo(torneoId).isEmpty()
                || !partidoRepository.buscarPorTorneo(torneoId).isEmpty()) {
            throw new ReglaNegocioException("El torneo ya tiene historial, no se puede eliminar");
        }
        torneoRepository.eliminar(torneoId);
    }
}
