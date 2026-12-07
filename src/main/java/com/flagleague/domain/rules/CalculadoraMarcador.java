package com.flagleague.domain.rules;

import java.util.List;

import com.flagleague.domain.model.Anotacion;
import com.flagleague.domain.model.Marcador;
import com.flagleague.domain.model.Partido;
import com.flagleague.domain.model.ReglamentoAnotaciones;

public interface CalculadoraMarcador {
    Marcador calcular(
        Partido partido,
        List<Anotacion> anotaciones,
        ReglamentoAnotaciones reglamento
    );
}
