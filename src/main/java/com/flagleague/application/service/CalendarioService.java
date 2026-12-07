package com.flagleague.application.service;

import com.flagleague.domain.enums.EstadoTorneo;
import com.flagleague.domain.enums.Etapa;
import com.flagleague.domain.enums.FormatoTorneo;
import com.flagleague.domain.model.Inscripcion;
import com.flagleague.domain.model.Partido;
import com.flagleague.domain.model.Torneo;
import com.flagleague.domain.repository.InscripcionRepository;
import com.flagleague.domain.repository.PartidoRepository;
import com.flagleague.domain.repository.TorneoRepository;
import com.flagleague.domain.rules.ReglaNegocioException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class CalendarioService {

    private TorneoRepository torneoRepository;
    private InscripcionRepository inscripcionRepository;
    private PartidoRepository partidoRepository;

    public CalendarioService(TorneoRepository torneoRepository, InscripcionRepository inscripcionRepository,
                             PartidoRepository partidoRepository) {
        this.torneoRepository = torneoRepository;
        this.inscripcionRepository = inscripcionRepository;
        this.partidoRepository = partidoRepository;
    }

    // Genera la liga todos contra todos a una vuelta con el metodo circular.
    // El primer equipo se queda fijo y los demas van girando cada jornada.
    // Si son impares se agrega un "null" y quien le toque contra null descansa.
    public List<Partido> generarCalendarioLiga(UUID torneoId) {
        Torneo torneo = buscarTorneo(torneoId);
        if (torneo.getFormato() == FormatoTorneo.ELIMINACION) {
            throw new ReglaNegocioException("Un torneo de eliminacion no tiene fase de liga");
        }
        if (torneo.getEstado() == EstadoTorneo.FINALIZADO) {
            throw new ReglaNegocioException("El torneo ya termino");
        }
        if (!partidosDeEtapa(torneoId, Etapa.LIGA).isEmpty()) {
            throw new ReglaNegocioException("El calendario de liga ya fue generado");
        }

        List<UUID> equipos = new ArrayList<>();
        for (Inscripcion i : inscripcionRepository.buscarPorTorneo(torneoId)) {
            equipos.add(i.getEquipoId());
        }
        if (equipos.size() < 4 || equipos.size() > 8) {
            throw new ReglaNegocioException("La liga necesita entre 4 y 8 equipos inscritos");
        }
        if (equipos.size() % 2 != 0) {
            equipos.add(null);
        }

        int n = equipos.size();
        int jornadas = n - 1;
        List<Partido> partidos = new ArrayList<>();

        for (int jornada = 1; jornada <= jornadas; jornada++) {
            for (int i = 0; i < n / 2; i++) {
                UUID a = equipos.get(i);
                UUID b = equipos.get(n - 1 - i);
                if (a == null || b == null) {
                    continue; // descansa
                }
                // alterno quien es local para que no sea siempre el mismo
                Partido p;
                if (jornada % 2 == 0) {
                    p = new Partido(torneoId, b, a, null, jornada, Etapa.LIGA);
                } else {
                    p = new Partido(torneoId, a, b, null, jornada, Etapa.LIGA);
                }
                partidos.add(p);
            }
            // giro: el ultimo pasa a la posicion 1 y el 0 se queda fijo
            UUID ultimo = equipos.remove(n - 1);
            equipos.add(1, ultimo);
        }

        for (Partido p : partidos) {
            partidoRepository.guardar(p);
        }
        return partidos;
    }

    public Partido programarPartido(UUID torneoId, UUID localId, UUID visitanteId,
                                    LocalDateTime fechaHora, int jornada, Etapa etapa) {
        Torneo torneo = buscarTorneo(torneoId);
        if (torneo.getEstado() == EstadoTorneo.FINALIZADO) {
            throw new ReglaNegocioException("El torneo ya termino");
        }
        if (localId == null || visitanteId == null) {
            throw new ReglaNegocioException("Elige los dos equipos");
        }
        if (localId.equals(visitanteId)) {
            throw new ReglaNegocioException("Un equipo no puede jugar contra si mismo");
        }
        if (etapa == null) {
            throw new ReglaNegocioException("Elige la etapa del partido");
        }
        if (!inscripcionRepository.existe(torneoId, localId) || !inscripcionRepository.existe(torneoId, visitanteId)) {
            throw new ReglaNegocioException("Los dos equipos tienen que estar inscritos en el torneo");
        }
        if (etapa == Etapa.LIGA && jornada < 1) {
            throw new ReglaNegocioException("La jornada tiene que ser 1 o mayor");
        }

        for (Partido p : partidosDeEtapa(torneoId, etapa)) {
            boolean mismoPar = juegan(p, localId) && juegan(p, visitanteId);
            if (mismoPar && p.getJornada() == jornada) {
                throw new ReglaNegocioException("Ese partido ya esta programado en esa jornada");
            }
            if (etapa == Etapa.LIGA && mismoPar) {
                throw new ReglaNegocioException("En liga a una vuelta ese partido ya existe");
            }
            if (p.getJornada() == jornada && (juegan(p, localId) || juegan(p, visitanteId))) {
                throw new ReglaNegocioException("Uno de los equipos ya juega en esa jornada");
            }
        }

        Partido partido = new Partido(torneoId, localId, visitanteId, fechaHora, jornada, etapa);
        partidoRepository.guardar(partido);
        return partido;
    }

    public Partido reprogramarPartido(UUID partidoId, LocalDateTime nuevaFechaHora) {
        Optional<Partido> buscado = partidoRepository.buscarPorId(partidoId);
        if (buscado.isEmpty()) {
            throw new ReglaNegocioException("El partido no existe");
        }
        Partido partido = buscado.get();
        // reprogramar() de Partido solo deja si sigue PROGRAMADO
        partido.reprogramar(nuevaFechaHora);
        partidoRepository.guardar(partido);
        return partido;
    }

    public List<Partido> partidosDeJornada(UUID torneoId, int jornada) {
        List<Partido> resultado = new ArrayList<>();
        for (Partido p : partidosDeEtapa(torneoId, Etapa.LIGA)) {
            if (p.getJornada() == jornada) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    public List<Partido> partidosDeEtapa(UUID torneoId, Etapa etapa) {
        List<Partido> resultado = new ArrayList<>();
        for (Partido p : partidoRepository.buscarPorTorneo(torneoId)) {
            if (p.getEtapa() == etapa) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    private boolean juegan(Partido p, UUID equipoId) {
        return p.getEquipoLocalId().equals(equipoId) || p.getEquipoVisitanteId().equals(equipoId);
    }

    private Torneo buscarTorneo(UUID torneoId) {
        Optional<Torneo> torneo = torneoRepository.buscarPorId(torneoId);
        if (torneo.isEmpty()) {
            throw new ReglaNegocioException("El torneo no existe");
        }
        return torneo.get();
    }
}
