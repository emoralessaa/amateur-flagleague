package com.flagleague.application.competition;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.flagleague.application.service.CalendarioService;
import com.flagleague.domain.enums.EstadoPartido;
import com.flagleague.domain.enums.Etapa;
import com.flagleague.domain.enums.FormatoTorneo;
import com.flagleague.domain.model.FilaPosiciones;
import com.flagleague.domain.model.Partido;
import com.flagleague.domain.model.Torneo;
import com.flagleague.domain.repository.TorneoRepository;
import com.flagleague.domain.rules.ReglaNegocioException;

public class FormatoLiga implements FormatoCompetencia {

    private final TorneoRepository torneoRepository;
    private final CalendarioService calendarioService;
    private final ClasificacionService clasificacionService;

    public FormatoLiga(
            TorneoRepository torneoRepository,
            CalendarioService calendarioService,
            ClasificacionService clasificacionService
    ) {
        this.torneoRepository = Objects.requireNonNull(torneoRepository);
        this.calendarioService = Objects.requireNonNull(calendarioService);
        this.clasificacionService = Objects.requireNonNull(clasificacionService);
    }

    @Override
    public List<Partido> generarPrimeraFase(UUID torneoId) {
        Torneo torneo = buscarTorneo(torneoId);
        if (torneo.getFormato() != FormatoTorneo.LIGA) {
            throw new ReglaNegocioException("El torneo no corresponde al formato LIGA.");
        }
        List<Partido> existentes = calendarioService.partidosDeEtapa(torneoId, Etapa.LIGA);
        if (!existentes.isEmpty()) {
            return existentes;
        }
        return calendarioService.generarCalendarioLiga(torneoId);
    }

    @Override
    public List<Partido> generarSiguienteFase(UUID torneoId) {
        buscarTorneo(torneoId);
        return List.of();
    }

    @Override
    public Optional<UUID> obtenerCampeon(UUID torneoId) {
        buscarTorneo(torneoId);
        List<Partido> partidosLiga = calendarioService.partidosDeEtapa(torneoId, Etapa.LIGA);
        if (partidosLiga.isEmpty() || partidosLiga.stream().anyMatch(p -> p.getEstado() != EstadoPartido.FINALIZADO)) {
            return Optional.empty();
        }
        List<FilaPosiciones> tabla = clasificacionService.calcular(torneoId);
        if (tabla.isEmpty() || tabla.get(0).isDesempatePendiente()) {
            return Optional.empty();
        }
        return Optional.of(tabla.get(0).getEquipoId());
    }

    private Torneo buscarTorneo(UUID torneoId) {
        if (torneoId == null) {
            throw new ReglaNegocioException("El torneoId es obligatorio.");
        }
        return torneoRepository.buscarPorId(torneoId)
                .orElseThrow(() -> new ReglaNegocioException("El torneo no existe."));
    }
}