package com.flagleague.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.flagleague.domain.enums.EstadoTorneo;
import com.flagleague.domain.enums.Etapa;
import com.flagleague.domain.enums.FormatoTorneo;
import com.flagleague.domain.enums.Modalidad;
import com.flagleague.domain.enums.Rama;
import com.flagleague.domain.enums.TipoAnotacion;
import com.flagleague.domain.model.Anotacion;
import com.flagleague.domain.model.Categoria;
import com.flagleague.domain.model.Inscripcion;
import com.flagleague.domain.model.Partido;
import com.flagleague.domain.model.ReglamentoAnotaciones;
import com.flagleague.domain.model.Temporada;
import com.flagleague.domain.model.Torneo;
import com.flagleague.domain.rules.ReglaNegocioException;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TorneoServiceTest {

    TorneoRepoPrueba torneos;
    TemporadaRepoPrueba temporadas;
    CategoriaRepoPrueba categorias;
    InscripcionRepoPrueba inscripciones;
    PartidoRepoPrueba partidos;
    AnotacionRepoPrueba anotaciones;
    TorneoService service;

    Temporada temporada;
    Categoria categoria;

    @BeforeEach
    public void setUp() {
        torneos = new TorneoRepoPrueba();
        temporadas = new TemporadaRepoPrueba();
        categorias = new CategoriaRepoPrueba();
        inscripciones = new InscripcionRepoPrueba();
        partidos = new PartidoRepoPrueba();
        anotaciones = new AnotacionRepoPrueba();
        service = new TorneoService(torneos, temporadas, categorias, inscripciones, partidos, anotaciones);

        temporada = new Temporada("Otoño 2026", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 15));
        temporadas.guardar(temporada);
        categoria = new Categoria("Libre mixta", Rama.MIXTA, 18, 45);
        categorias.guardar(categoria);
    }

    void inscribir(Torneo t, int cantidad) {
        for (int i = 0; i < cantidad; i++) {
            inscripciones.guardar(new Inscripcion(t.getId(), UUID.randomUUID()));
        }
    }

    @Test
    public void crearTorneo() {
        Torneo t = service.crearTorneo(temporada.getId(), categoria.getId(), Modalidad.CINCO, FormatoTorneo.LIGA, null);
        assertEquals(EstadoTorneo.BORRADOR, t.getEstado());
        assertEquals(1, torneos.listar().size());
    }

    @Test
    public void categoriaQueNoExiste() {
        assertThrows(ReglaNegocioException.class, () -> service.crearTorneo(temporada.getId(), UUID.randomUUID(),
                Modalidad.CINCO, FormatoTorneo.LIGA, null));
        assertEquals(0, torneos.listar().size());
    }

    @Test
    public void temporadaQueNoExiste() {
        assertThrows(ReglaNegocioException.class, () -> service.crearTorneo(UUID.randomUUID(), categoria.getId(),
                Modalidad.CINCO, FormatoTorneo.LIGA, null));
        assertEquals(0, torneos.listar().size());
    }

    @Test
    public void dosTorneosIndependientes() {
        service.crearTorneo(temporada.getId(), categoria.getId(), Modalidad.CINCO, FormatoTorneo.LIGA, null);
        service.crearTorneo(temporada.getId(), categoria.getId(), Modalidad.SIETE, FormatoTorneo.ELIMINACION, null);
        assertEquals(2, service.listarPorTemporada(temporada.getId()).size());
    }

    @Test
    public void iniciarLigaConPocosEquipos() {
        Torneo t = service.crearTorneo(temporada.getId(), categoria.getId(), Modalidad.CINCO, FormatoTorneo.LIGA, null);
        inscribir(t, 3);
        assertThrows(ReglaNegocioException.class, () -> service.iniciarTorneo(t.getId()));
        assertEquals(EstadoTorneo.BORRADOR, t.getEstado());
    }

    @Test
    public void eliminacionNecesitaCuatroUOcho() {
        Torneo t = service.crearTorneo(temporada.getId(), categoria.getId(), Modalidad.CINCO,
                FormatoTorneo.ELIMINACION, null);
        inscribir(t, 6);
        assertThrows(ReglaNegocioException.class, () -> service.iniciarTorneo(t.getId()));
        inscribir(t, 2);
        service.iniciarTorneo(t.getId());
        assertEquals(EstadoTorneo.EN_CURSO, t.getEstado());
    }

    @Test
    public void noCambiarReglamentoConAnotaciones() {
        Torneo t = service.crearTorneo(temporada.getId(), categoria.getId(), Modalidad.CINCO, FormatoTorneo.LIGA, null);
        Partido p = new Partido(t.getId(), UUID.randomUUID(), UUID.randomUUID(), null, 1, Etapa.LIGA);
        partidos.guardar(p);
        anotaciones.guardar(new Anotacion(p.getId(), p.getEquipoLocalId(), TipoAnotacion.TOUCHDOWN, null));

        assertThrows(ReglaNegocioException.class,
                () -> service.cambiarReglamento(t.getId(), new ReglamentoAnotaciones(7, 1, 2, 2)));
    }

    @Test
    public void noEliminarTorneoConInscripciones() {
        Torneo t = service.crearTorneo(temporada.getId(), categoria.getId(), Modalidad.CINCO, FormatoTorneo.LIGA, null);
        inscribir(t, 1);
        assertThrows(ReglaNegocioException.class, () -> service.eliminarTorneo(t.getId()));
        assertEquals(1, torneos.listar().size());
    }
}
