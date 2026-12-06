# Reporte de integración y matriz de incidencias — Parra

**Proyecto:** FlagLeague Manager  
**Responsable de integración:** Parra  
**Rama:** `feature/parra-competencias-integracion`

---

## 1. Decisiones y contratos pendientes de cierre con el equipo

| ID | Tema pendiente | Impacto en integración | Módulos involucrados | Estado |
|---|---|---|---|---|
| AC-01 | Representación de `DESEMPATE_PENDIENTE` | `FilaPosiciones` del UML no expone bandera de empate irresuelto; se propone método/resultado auxiliar en `ClasificacionService`. | Yan, Emilio, Parra | Propuesto / Por aprobar |
| AC-02 | Consulta de `Anotacion` por partido | Se requiere `AnotacionRepository.buscarPorPartido(UUID)` o consulta equivalente en `PartidoService` para calcular marcadores. | Yan, Paul, Carlos, Parra | Propuesto / Por aprobar |
| AC-03 | `CalculadoraMarcador` como interfaz | UML 02 la muestra como clase; contrato 03 la define como interfaz (`CalculadoraMarcadorPorEventos`). Seguir contrato 03. | Yan, Paul, Parra | Propuesto / Por aprobar |
| AC-04 | Fecha de inicio del torneo (`RN-02`) | Confirmar si `Torneo` agrega `fechaInicio` o si se toma `Temporada.inicio` para validar edades al inscribir. | Yan, Paul, Carlos | Propuesto / Por aprobar |
| AC-05 | Asignación de `ordenSiembra` | Definir cómo `InscripcionService` asigna siembras `1..4` o `1..8` para `FormatoEliminacion`. | Paul, Parra | Propuesto / Por aprobar |
| AC-06 | Inyección a controladores JavaFX | Conectar `AppBootstrap` con `FXMLLoader.setControllerFactory(...)` en `MainApp`. | Emilio, Parra | Propuesto / Por aprobar |

---

## 2. Cobertura de pruebas del motor e integración

### Pruebas unitarias del motor (`MotorClasificacionTest` y `MotorEliminatoriasTest`)
- **Obligatorias (`P-01` a `P-18`):** implementadas y pasando con `mvn clean test` (sin JavaFX).
- **Límite adicionales:** criterios repetidos, aislamiento 5 vs. 5 y 7 vs. 7, siembras duplicadas, playoffs con menos de 4 equipos, desempate externo con equipo ajeno y final programada sin ganador.

### Escenarios de integración (Sección 13 de la guía)

| Escenario | Descripción | Estado actual |
|---|---|---|
| INT-01 | Dominio–servicio: TD de Paul → marcador de Yan → tabla de Parra | Pendiente de integración (`domain/` y `service/` vacíos en `main`) |
| INT-02 | Repositorios compartidos entre dos servicios | Pendiente de integración (`infrastructure/` vacío en `main`) |
| INT-03 | Liga de 4 equipos completa (6 partidos → campeón) | Pendiente de integración con `CalendarioService` y `PartidoService` |
| INT-04 | Liga con playoffs (6 partidos → semis 1-4/2-3 → final) | Pendiente de integración con `CalendarioService` y `PartidoService` |
| INT-05 | Eliminación 7 vs. 7 con desempate externo documentado | Pendiente de integración con `domain/` y `service/` |
| INT-06 | Aislamiento entre torneo A y torneo B con servicios reales | Pendiente de integración con repositorios reales |
| INT-07 | Reintentos de generación sin duplicados con servicios reales | Pendiente de integración con `CalendarioService` |
| INT-08 | Arranque completo `AppBootstrap` + `DatosDemo` + JavaFX | Parcial (`AppBootstrapTest` base en verde; falta conectar `DatosDemo` y FXML) |

---

## 3. Matriz de incidencias

| ID | Fecha | Reproducción | Módulo origen | Severidad | Responsable de corrección | PR vinculado | Prueba de regresión | Estado |
|---|---|---|---|---|---|---|---|---|
| INC-01 | 2026-12-06 | Al intentar compilar `FormatoCompetencia` y `ClasificacionService`, `domain/model` aún no contiene `Partido` ni `FilaPosiciones`. | Dominio (`domain/`) | Alta (bloqueo de acoplamiento) | Yan (subir modelos base) / Parra (desacopló núcleo en `MotorClasificacion` y `MotorEliminatorias`) | — | `MotorClasificacionTest`, `MotorEliminatoriasTest` | Mitigado en rama; pendiente de integración |