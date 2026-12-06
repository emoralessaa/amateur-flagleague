package com.flagleague.domain;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.flagleague.domain.enums.CriterioDesempate;
import com.flagleague.domain.enums.Rama;
import com.flagleague.domain.model.Categoria;
import com.flagleague.domain.model.ConfiguracionTorneo;
import com.flagleague.domain.model.Temporada;
import com.flagleague.domain.rules.DatoInvalidoException;

class CategoriaYTemporadaTest {

    @Test
    @DisplayName("A1-T11: Categoría con edad mínima superior a máxima se rechaza")
    void rechazarCategoriaConEdadMinimaMayorQueMaxima() {
        var ex = assertThrows(DatoInvalidoException.class, () ->
                new Categoria("Juvenil", Rama.MIXTA, 22, 18)
        );
        assertFalse(ex.getMessage().isBlank());
    }

    @Test
    @DisplayName("A1-T12: Nombre vacío o fecha incoherente de temporada se rechaza")
    void rechazarTemporadaConNombreVacioOFechasIncoherentes() {
        LocalDate inicio = LocalDate.of(2026, 9, 1);
        LocalDate fin = LocalDate.of(2026, 12, 15);

        var exNombre = assertThrows(DatoInvalidoException.class, () ->
                new Temporada("   ", inicio, fin)
        );
        assertFalse(exNombre.getMessage().isBlank());

        var exFechas = assertThrows(DatoInvalidoException.class, () ->
                new Temporada("Otoño 2026", fin, inicio)
        );
        assertFalse(exFechas.getMessage().isBlank());
    }

    @Test
    @DisplayName("Extra: ConfiguracionTorneo rechaza criterios de desempate duplicados")
    void rechazarCriteriosDuplicadosEnConfiguracion() {
        var ex = assertThrows(DatoInvalidoException.class, () ->
                new ConfiguracionTorneo(3, 1, 0, List.of(
                        CriterioDesempate.VICTORIAS,
                        CriterioDesempate.VICTORIAS
                ))
        );
        assertFalse(ex.getMessage().isBlank());
    }
}

