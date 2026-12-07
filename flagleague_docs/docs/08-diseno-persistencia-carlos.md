# Diseño y Políticas de Persistencia en Memoria — Carlos

## 1. Patrón Repository y Genéricos (`<T>`)

```mermaid
classDiagram
    class Repository~T~ {
        <<interface>>
        +guardar(T entidad) T
        +buscarPorId(UUID id) Optional~T~
        +listar() List~T~
        +eliminar(UUID id) void
    }
    class RepositorioMemoriaBase~T~ {
        <<abstract>>
        #Map~UUID, T~ almacen
        +guardar(T entidad) T
        +buscarPorId(UUID id) Optional~T~
        +listar() List~T~
        +eliminar(UUID id) void
        +limpiar() void
    }
    Repository~T~ <|.. RepositorioMemoriaBase~T~
    Repository~T~ <|-- EquipoRepository
    Repository~T~ <|-- JugadorRepository
    Repository~T~ <|-- InscripcionRepository
    Repository~T~ <|-- PartidoRepository
    RepositorioMemoriaBase~T~ <|-- EquipoRepositoryMemoria
    EquipoRepository <|.. EquipoRepositoryMemoria
    RepositorioMemoriaBase~T~ <|-- JugadorRepositoryMemoria
    JugadorRepository <|.. JugadorRepositoryMemoria
    RepositorioMemoriaBase~T~ <|-- InscripcionRepositoryMemoria
    InscripcionRepository <|.. InscripcionRepositoryMemoria
    RepositorioMemoriaBase~T~ <|-- PartidoRepositoryMemoria
    PartidoRepository <|.. PartidoRepositoryMemoria
```

**Justificación de genéricos:** `Repository<T>` y `RepositorioMemoriaBase<T>` centralizan en una sola clase el almacenamiento en `LinkedHashMap<UUID, T>`, el control de identidad, la validación de nulos y las copias defensivas, evitando duplicar lógica CRUD en 7 clases y manteniendo seguridad de tipos en compilación.

## 2. Políticas de Almacenamiento

1. **Política de `guardar(T entidad)`:** Rechaza entidades o `UUID` nulos con `DatoInvalidoException`. Si el `UUID` es nuevo, inserta el registro; si ya existe, actualiza el valor conservando su identidad lógica y orden de inserción. En `InscripcionRepositoryMemoria` se rechaza duplicar el par `(torneoId, equipoId)` con `ReglaNegocioException`.
2. **Política de `eliminar(UUID id)`:** Rechaza con `ReglaNegocioException` la eliminación física de equipos o torneos que tengan jugadores, inscripciones o partidos asociados para evitar registros huérfanos.
3. **Normalización y aislamiento:** `EquipoRepositoryMemoria.existeNombre` normaliza espacios y mayúsculas (`Locale.ROOT`). `listar()`, `buscarPorEquipo()` y `buscarPorTorneo()` retornan siempre una instancia nueva de `ArrayList` (copia defensiva superficial).
4. **Alcance temporal:** Los datos viven en memoria RAM durante la sesión activa; `AppBootstrap` instancia los 7 repositorios una sola vez y ejecuta `DatosDemo.cargar()` de forma idempotente.
