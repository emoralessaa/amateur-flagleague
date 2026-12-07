package com.flagleague.domain.rules;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.flagleague.domain.enums.TipoAnotacion;
import com.flagleague.domain.model.Anotacion;
import com.flagleague.domain.model.Marcador;
import com.flagleague.domain.model.Partido;
import com.flagleague.domain.model.ReglamentoAnotaciones;

public class CalculadoraMarcadorPorEventos implements CalculadoraMarcador {

    public CalculadoraMarcadorPorEventos() {
    }

    @Override
    public Marcador calcular(Partido partido, List<Anotacion> anotaciones, ReglamentoAnotaciones reglamento) {
        if (partido == null) {
            throw new DatoInvalidoException("El partido es obligatorio para calcular el marcador.");
        }
        if (anotaciones == null) {
            throw new DatoInvalidoException("La lista de anotaciones no puede ser nula.");
        }
        if (reglamento == null) {
            throw new DatoInvalidoException("El reglamento de anotaciones es obligatorio.");
        }

        UUID partidoId = partido.getId();
        UUID localId = partido.getEquipoLocalId();
        UUID visitanteId = partido.getEquipoVisitanteId();

        // 1. Primera pasada: validar pertenencia al partido/equipos y registrar todos los touchdowns
        Map<UUID, UUID> equipoPorTouchdown = new HashMap<>();
        Set<UUID> idsVistos = new HashSet<>();

        for (Anotacion anotacion : anotaciones) {
            if (anotacion == null) {
                throw new AnotacionInvalidaException("La lista contiene una anotación nula.");
            }
            if (!idsVistos.add(anotacion.getId())) {
                throw new AnotacionInvalidaException("La anotación está duplicada: " + anotacion.getId());
            }
            if (!partidoId.equals(anotacion.getPartidoId())) {
                throw new AnotacionInvalidaException("La anotación no pertenece al partido evaluado.");
            }
            UUID equipoAnotador = anotacion.getEquipoId();
            if (!localId.equals(equipoAnotador) && !visitanteId.equals(equipoAnotador)) {
                throw new AnotacionInvalidaException("El equipo de la anotación no participa en este partido.");
            }
            if (anotacion.getTipo() == TipoAnotacion.TOUCHDOWN) {
                equipoPorTouchdown.put(anotacion.getId(), equipoAnotador);
            }
        }

        // 2. Segunda pasada: validar conversiones y sumar puntos según el reglamento
        Set<UUID> touchdownsConConversion = new HashSet<>();
        int puntosLocal = 0;
        int puntosVisitante = 0;

        for (Anotacion anotacion : anotaciones) {
            int puntos = obtenerPuntos(anotacion, equipoPorTouchdown, touchdownsConConversion, reglamento);
            if (localId.equals(anotacion.getEquipoId())) {
                puntosLocal += puntos;
            } else {
                puntosVisitante += puntos;
            }
        }

        return new Marcador(puntosLocal, puntosVisitante);
    }

    private int obtenerPuntos(Anotacion anotacion,
                              Map<UUID, UUID> equipoPorTouchdown,
                              Set<UUID> touchdownsConConversion,
                              ReglamentoAnotaciones reglamento) {
        return switch (anotacion.getTipo()) {
            case TOUCHDOWN -> reglamento.getPuntosTouchdown();
            case SAFETY -> reglamento.getPuntosSafety();
            case CONVERSION_1 -> {
                validarConversion(anotacion, equipoPorTouchdown, touchdownsConConversion);
                yield reglamento.getPuntosConversion1();
            }
            case CONVERSION_2 -> {
                validarConversion(anotacion, equipoPorTouchdown, touchdownsConConversion);
                yield reglamento.getPuntosConversion2();
            }
        };
    }

    private void validarConversion(Anotacion conversion,
                                   Map<UUID, UUID> equipoPorTouchdown,
                                   Set<UUID> touchdownsConConversion) {
        UUID tdOrigenId = conversion.getTouchdownOrigenId();
        if (tdOrigenId == null || !equipoPorTouchdown.containsKey(tdOrigenId)) {
            throw new AnotacionInvalidaException("La conversión no tiene un touchdown válido en este partido.");
        }
        UUID equipoDelTouchdown = equipoPorTouchdown.get(tdOrigenId);
        if (!equipoDelTouchdown.equals(conversion.getEquipoId())) {
            throw new AnotacionInvalidaException("La conversión no puede vincularse a un touchdown del equipo rival.");
        }
        if (!touchdownsConConversion.add(tdOrigenId)) {
            throw new AnotacionInvalidaException("Un touchdown solo admite una conversión vinculada.");
        }
    }
}
