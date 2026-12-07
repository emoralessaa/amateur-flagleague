package com.flagleague.application.competition;

import java.util.List;
import java.util.UUID;

import com.flagleague.domain.model.FilaPosiciones;

public interface ClasificacionService {

    List<FilaPosiciones> calcular(UUID torneoId);
}