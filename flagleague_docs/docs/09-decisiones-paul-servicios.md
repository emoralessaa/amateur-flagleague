# Decisiones técnicas — Servicios (Paul)

## Servicios que hice

| Servicio | Qué hace |
|---|---|
| `TemporadaService` | Crear, listar, buscar y actualizar temporadas. |
| `CategoriaService` | Crear, listar, buscar y actualizar categorías (rama y rango de edad). |
| `EquipoService` | Crear equipos sin nombres repetidos, cambiar nombre y dar de baja. |
| `JugadorService` | Registrar jugadores en un equipo que exista, actualizar y desactivar. |
| `TorneoService` | Crear torneos, iniciarlos, cambiar configuración y reglamento. |
| `InscripcionService` | Inscribir equipos revisando duplicados y jugadores elegibles. |
| `CalendarioService` | Generar la liga todos contra todos, programar y reprogramar partidos. |
| `PartidoService` | Iniciar partidos, registrar anotaciones, sacar el marcador y finalizar. |

Ningún servicio usa JavaFX ni crea repositorios con `new`. Todos reciben las interfaces de repositorio en el constructor, así en las pruebas puedo pasar repositorios de prueba (`EquipoRepoPrueba`, etc.) y en la app se pasan los de Carlos desde `AppBootstrap`.

## Diagrama de dependencias

```mermaid
graph LR
    TemporadaService --> TemporadaRepository
    CategoriaService --> CategoriaRepository
    EquipoService --> EquipoRepository
    EquipoService --> InscripcionRepository
    EquipoService --> PartidoRepository
    JugadorService --> JugadorRepository
    JugadorService --> EquipoRepository
    TorneoService --> TorneoRepository
    TorneoService --> TemporadaRepository
    TorneoService --> CategoriaRepository
    TorneoService --> InscripcionRepository
    TorneoService --> PartidoRepository
    TorneoService --> AnotacionRepository
    InscripcionService --> InscripcionRepository
    InscripcionService --> TorneoRepository
    InscripcionService --> EquipoRepository
    InscripcionService --> JugadorRepository
    InscripcionService --> CategoriaRepository
    InscripcionService --> TemporadaRepository
    CalendarioService --> TorneoRepository
    CalendarioService --> InscripcionRepository
    CalendarioService --> PartidoRepository
    PartidoService --> PartidoRepository
    PartidoService --> TorneoRepository
    PartidoService --> AnotacionRepository
    PartidoService --> CalculadoraMarcador
```

## Calendario de liga (round-robin)

Uso el **método circular**:

1. Saco la lista de equipos inscritos en el torneo.
2. Si son impares agrego un `null`. Al equipo que le toque contra `null` descansa esa jornada y no se crea partido.
3. Con `n` lugares hay `n - 1` jornadas. En cada jornada emparejo la posición `i` con la `n - 1 - i`.
4. Después de cada jornada el equipo de la posición 0 se queda fijo y los demás giran una posición (el último pasa a la posición 1).
5. En jornadas pares cambio quién es local para que no sea siempre el mismo.

Así cada par de equipos se enfrenta una sola vez y nadie juega dos veces en la misma jornada.

| Equipos | Partidos | Jornadas | Descansos |
|---:|---:|---:|---|
| 4 | 6 | 3 | 0 |
| 5 | 10 | 5 | 1 por jornada |
| 6 | 15 | 5 | 0 |
| 7 | 21 | 7 | 1 por jornada |
| 8 | 28 | 7 | 0 |

Complejidad: se crean `n(n-1)/2` partidos y el giro es lineal, así que es O(n²), que para 8 equipos es nada.

- Solo se aceptan de 4 a 8 equipos.
- Si el torneo ya tiene partidos de liga se rechaza la segunda generación, para no duplicar ni borrar resultados.
- Los partidos se crean `PROGRAMADO` y **sin fecha** (`fechaHora = null`). La fecha se pone después con `reprogramarPartido`, porque generar los cruces no es lo mismo que tener cancha y hora.
- Un torneo de `ELIMINACION` no genera liga; los cruces de eliminatoria los decide Parra y los registra con `programarPartido`.

## Validaciones entre entidades

- **Inscripción:** el torneo y el equipo existen, el torneo está en `BORRADOR`, el equipo no está inscrito ya, y tiene al menos 5 (modalidad `CINCO`) o 7 (`SIETE`) jugadores elegibles.
- **Jugador elegible:** activo, con edad dentro del rango de la categoría y rama igual a la de la categoría (en `MIXTA` cualquiera).
- **Fecha para la edad:** se usa el inicio de la temporada del torneo (`Temporada.getInicio()`), porque `Torneo` no tiene fecha propia.
- **Programar partido:** equipos distintos, los dos inscritos en ese torneo, no repetir el partido en la misma jornada, en liga no repetirlo en ninguna jornada y que un equipo no juegue dos veces en la misma jornada.
- **Iniciar torneo:** liga o liga+playoffs con 4 a 8 equipos; eliminación con 4 u 8.

## Estados

- Partido: `PROGRAMADO → EN_CURSO → FINALIZADO`. Las transiciones las hacen los métodos de `Partido` (Yan); el servicio revisa antes que el torneo esté `EN_CURSO` para poder iniciar.
- Solo se reprograma un partido que sigue `PROGRAMADO`.
- Al finalizar: en `LIGA` se permite empate. En `CUARTOS`, `SEMIFINAL` o `FINAL` empatados se pide ganador del desempate y motivo; si no hay empate el ganador sale del marcador. Todo se valida antes de cambiar el estado, así si hay error el partido sigue `EN_CURSO`.

## Anotaciones

- Se guardan en `AnotacionRepository`, no dentro de `Partido`.
- Antes de guardar una anotación nueva la junto con las que ya hay y se las paso a `CalculadoraMarcador`. Si la calculadora lanza error (conversión sin touchdown, touchdown del rival, conversión repetida) no se guarda nada.
- El marcador nunca se guarda: `obtenerMarcador` lo calcula cada vez con las anotaciones.
- La UI saca el id del touchdown para una conversión con `listarAnotaciones(partidoId)`.
- El reglamento de puntos no se puede cambiar si el torneo ya tiene anotaciones.

## Bajas

- Equipo con inscripciones o partidos: se desactiva (`activo = false`). Sin historial: se borra.
- Jugadores: solo se desactivan.
- Torneo: solo se borra si sigue en `BORRADOR` y no tiene inscripciones ni partidos.

## Pruebas

47 pruebas en `src/test/java/com/flagleague/application/service`, usando repositorios de prueba nuevos en cada test (`@BeforeEach`). Cubren todos los casos A2-T01 a A2-T16 de la guía más algunos extra (6 y 7 equipos, reprogramar, torneos separados, reglamento bloqueado).
