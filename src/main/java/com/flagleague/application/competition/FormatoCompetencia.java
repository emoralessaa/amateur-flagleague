package com.flagleague.application.competition;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.flagleague.domain.model.Partido;

public interface FormatoCompetencia {

    List<Partido> generarPrimeraFase(UUID torneoId);

    List<Partido> generarSiguienteFase(UUID torneoId);

    Optional<UUID> obtenerCampeon(UUID torneoId);
}