package com.flagleague.application.service;

import com.flagleague.domain.enums.EstadoPartido;
import com.flagleague.domain.enums.EstadoTorneo;
import com.flagleague.domain.enums.Etapa;
import com.flagleague.domain.enums.TipoAnotacion;
import com.flagleague.domain.model.Anotacion;
import com.flagleague.domain.model.Marcador;
import com.flagleague.domain.model.Partido;
import com.flagleague.domain.model.Torneo;
import com.flagleague.domain.repository.AnotacionRepository;
import com.flagleague.domain.repository.PartidoRepository;
import com.flagleague.domain.repository.TorneoRepository;
import com.flagleague.domain.rules.CalculadoraMarcador;
import com.flagleague.domain.rules.ReglaNegocioException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class PartidoService {

    private PartidoRepository partidoRepository;
    private TorneoRepository torneoRepository;
    private AnotacionRepository anotacionRepository;
    private CalculadoraMarcador calculadora;

    public PartidoService(PartidoRepository partidoRepository, TorneoRepository torneoRepository,
                          AnotacionRepository anotacionRepository, CalculadoraMarcador calculadora) {
        this.partidoRepository = partidoRepository;
        this.torneoRepository = torneoRepository;
        this.anotacionRepository = anotacionRepository;
        this.calculadora = calculadora;
    }

    public Partido buscarPartido(UUID id) {
        Optional<Partido> partido = partidoRepository.buscarPorId(id);
        if (partido.isEmpty()) {
            throw new ReglaNegocioException("El partido no existe");
        }
        return partido.get();
    }

    public List<Partido> listarPorTorneo(UUID torneoId) {
        return partidoRepository.buscarPorTorneo(torneoId);
    }

    public Partido iniciarPartido(UUID partidoId) {
        Partido partido = buscarPartido(partidoId);
        Torneo torneo = buscarTorneo(partido.getTorneoId());
        if (partido.getEstado() != EstadoPartido.PROGRAMADO) {
            throw new ReglaNegocioException("El partido ya fue iniciado");
        }
        if (torneo.getEstado() != EstadoTorneo.EN_CURSO) {
            throw new ReglaNegocioException("El torneo no esta en curso");
        }
        partido.iniciar();
        partidoRepository.guardar(partido);
        return partido;
    }

    public Partido registrarAnotacion(UUID partidoId, UUID equipoId, TipoAnotacion tipo, UUID touchdownOrigenId) {
        Partido partido = buscarPartido(partidoId);
        if (partido.getEstado() != EstadoPartido.EN_CURSO) {
            throw new ReglaNegocioException("Solo se puede anotar si el partido esta en curso");
        }
        if (!partido.getEquipoLocalId().equals(equipoId) && !partido.getEquipoVisitanteId().equals(equipoId)) {
            throw new ReglaNegocioException("Ese equipo no juega este partido");
        }
        Torneo torneo = buscarTorneo(partido.getTorneoId());

        Anotacion nueva = new Anotacion(partidoId, equipoId, tipo, touchdownOrigenId);

        // primero reviso que todo cuadre con la calculadora y ya despues la guardo
        List<Anotacion> lista = new ArrayList<>(anotacionRepository.buscarPorPartido(partidoId));
        lista.add(nueva);
        calculadora.calcular(partido, lista, torneo.getReglamento());

        anotacionRepository.guardar(nueva);
        return partido;
    }

    public List<Anotacion> listarAnotaciones(UUID partidoId) {
        return anotacionRepository.buscarPorPartido(partidoId);
    }

    public Marcador obtenerMarcador(UUID partidoId) {
        Partido partido = buscarPartido(partidoId);
        Torneo torneo = buscarTorneo(partido.getTorneoId());
        List<Anotacion> anotaciones = anotacionRepository.buscarPorPartido(partidoId);
        return calculadora.calcular(partido, anotaciones, torneo.getReglamento());
    }

    public Partido finalizarPartido(UUID partidoId, UUID ganadorDesempateId, String motivoDesempate) {
        Partido partido = buscarPartido(partidoId);
        if (partido.getEstado() != EstadoPartido.EN_CURSO) {
            throw new ReglaNegocioException("Solo se puede finalizar un partido en curso");
        }
        Marcador marcador = obtenerMarcador(partidoId);
        boolean empate = marcador.getLocal() == marcador.getVisitante();

        if (partido.getEtapa() == Etapa.LIGA) {
            // en liga se vale empatar
            if (ganadorDesempateId != null) {
                throw new ReglaNegocioException("En liga no hay desempate");
            }
            partido.finalizar();
        } else if (empate) {
            if (ganadorDesempateId == null) {
                throw new ReglaNegocioException("El partido quedo empatado, falta elegir quien gana el desempate");
            }
            if (motivoDesempate == null || motivoDesempate.trim().isEmpty()) {
                throw new ReglaNegocioException("Falta escribir el motivo del desempate");
            }
            partido.finalizar(ganadorDesempateId, motivoDesempate);
        } else {
            UUID ganador;
            if (marcador.getLocal() > marcador.getVisitante()) {
                ganador = partido.getEquipoLocalId();
            } else {
                ganador = partido.getEquipoVisitanteId();
            }
            if (ganadorDesempateId != null && !ganadorDesempateId.equals(ganador)) {
                throw new ReglaNegocioException("El ganador no coincide con el marcador");
            }
            partido.finalizar();
        }
        partidoRepository.guardar(partido);
        return partido;
    }

    private Torneo buscarTorneo(UUID torneoId) {
        Optional<Torneo> torneo = torneoRepository.buscarPorId(torneoId);
        if (torneo.isEmpty()) {
            throw new ReglaNegocioException("El torneo no existe");
        }
        return torneo.get();
    }
}
