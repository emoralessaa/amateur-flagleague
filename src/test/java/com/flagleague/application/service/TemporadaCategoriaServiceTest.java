package com.flagleague.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.flagleague.domain.enums.Rama;
import com.flagleague.domain.model.Categoria;
import com.flagleague.domain.model.Temporada;
import com.flagleague.domain.rules.ReglaNegocioException;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TemporadaCategoriaServiceTest {

    TemporadaRepoPrueba temporadas;
    CategoriaRepoPrueba categorias;
    TemporadaService temporadaService;
    CategoriaService categoriaService;

    @BeforeEach
    public void setUp() {
        temporadas = new TemporadaRepoPrueba();
        categorias = new CategoriaRepoPrueba();
        temporadaService = new TemporadaService(temporadas);
        categoriaService = new CategoriaService(categorias);
    }

    @Test
    public void dosTemporadas() {
        temporadaService.crearTemporada("Primavera 2026", LocalDate.of(2026, 2, 1), LocalDate.of(2026, 5, 30));
        temporadaService.crearTemporada("Otoño 2026", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 15));
        assertEquals(2, temporadaService.listarTemporadas().size());
    }

    @Test
    public void temporadaConFechasAlReves() {
        assertThrows(ReglaNegocioException.class, () -> temporadaService.crearTemporada("Mal",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 1, 1)));
        assertEquals(0, temporadas.listar().size());
    }

    @Test
    public void categoriaConEdadesAlReves() {
        assertThrows(ReglaNegocioException.class, () -> categoriaService.crearCategoria("Mal", Rama.FEMENIL, 30, 18));
        assertEquals(0, categorias.listar().size());
    }

    @Test
    public void actualizarCategoria() {
        Categoria c = categoriaService.crearCategoria("Juvenil", Rama.VARONIL, 15, 17);
        categoriaService.actualizarCategoria(c.getId(), "Juvenil", Rama.VARONIL, 14, 17);
        assertEquals(14, categoriaService.buscarCategoria(c.getId()).getEdadMin());
    }

    @Test
    public void buscarTemporadaQueNoExiste() {
        Temporada t = temporadaService.crearTemporada("Otoño", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 1));
        assertEquals(t, temporadaService.buscarTemporada(t.getId()));
        assertThrows(ReglaNegocioException.class, () -> temporadaService.buscarTemporada(java.util.UUID.randomUUID()));
    }
}
