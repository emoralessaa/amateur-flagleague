package com.flagleague.domain;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.flagleague.domain.enums.EstadoPartido;
import com.flagleague.domain.enums.Etapa;
import com.flagleague.domain.model.Equipo;
import com.flagleague.domain.model.Partido;
import com.flagleague.domain.rules.DatoInvalidoException;
import com.flagleague.domain.rules.ReglaNegocioException;

class PartidoTest {

    @Test
    @DisplayName("A1-T09: Construir un partido con el mismo local y visitante se rechaza")
    void rechazarPartidoConMismoEquipoLocalYVisitante() {
        Equipo equipo = new Equipo("Halcones");
        UUID torneoId = UUID.randomUUID();
        LocalDateTime fecha = LocalDateTime.of(2026, 10, 20, 19, 0);

        var ex = assertThrows(DatoInvalidoException.class, () ->
                new Partido(torneoId, equipo.getId(), equipo.getId(), fecha, 1, Etapa.LIGA)
        );
        assertFalse(ex.getMessage().isBlank());
    }

    @Test
    @DisplayName("A1-T10: Intentar modificar un partido finalizado se rechaza")
    void rechazarModificacionDePartidoFinalizado() {
        Equipo local = new Equipo("Halcones");
        Equipo visitante = new Equipo("Lobos");
        Partido partido = new Partido(
                UUID.randomUUID(),
                local.getId(),
                visitante.getId(),
                LocalDateTime.of(2026, 10, 20, 19, 0),
                1,
                Etapa.LIGA
        );

        assertEquals(EstadoPartido.PROGRAMADO, partido.getEstado());
        partido.iniciar();
        assertEquals(EstadoPartido.EN_CURSO, partido.getEstado());
        partido.finalizar();
        assertEquals(EstadoPartido.FINALIZADO, partido.getEstado());

        var exIniciar = assertThrows(ReglaNegocioException.class, partido::iniciar);
        assertFalse(exIniciar.getMessage().isBlank());

        var exReprogramar = assertThrows(ReglaNegocioException.class, () ->
                partido.reprogramar(LocalDateTime.of(2026, 10, 25, 20, 0))
        );
        assertFalse(exReprogramar.getMessage().isBlank());
    }
}
