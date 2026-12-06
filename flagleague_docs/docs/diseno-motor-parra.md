# Diseño técnico — Motor de competencias, clasificación e integración

**Responsable:** Parra  
**Módulo:** `com.flagleague.application.competition` y `com.flagleague.bootstrap`  
**Rama:** `feature/parra-competencias-integracion`

---

## 1. Arquitectura y patrón Strategy (`FormatoCompetencia`)

El motor separa las reglas de cada modalidad de competencia mediante la interfaz `FormatoCompetencia` (`generarPrimeraFase`, `generarSiguienteFase`, `obtenerCampeon`), evitando estructuras condicionales (`switch` o cadenas `if/else`) en la capa de presentación JavaFX.

- **`FormatoLiga`:** delega la generación de la única vuelta al servicio round-robin de `CalendarioService` (Paul). `generarSiguienteFase` retorna `List.of()` sin efectos secundarios. `obtenerCampeon` exige que todos los partidos de liga estén `FINALIZADO` y que el primer lugar sea único.
- **`FormatoEliminacion`:** exige exactamente 4 u 8 equipos con siembras únicas y completas (`1..4` o `1..8`). Genera semifinales (`1 vs 4`, `2 vs 3`) o cuartos (`1 vs 8`, `4 vs 5`, `2 vs 7`, `3 vs 6`), manteniendo a los sembrados 1 y 2 en mitades opuestas del cuadro.
- **`FormatoLigaPlayoffs`:** delega la fase regular a `CalendarioService`. Al finalizar toda la etapa `LIGA` y sin empates irresueltos en los primeros 4 puestos, genera semifinales `1 vs 4` y `2 vs 3`, y posteriormente la `FINAL` (sin partido por tercer lugar en v1.0).

La lógica pura de cálculo y progresión está encapsulada en `MotorClasificacion` y `MotorEliminatorias`, lo que permite probar el comportamiento matemático y de llaves con JUnit 5 sin depender de JavaFX ni de infraestructura.

---

## 2. Cálculo de clasificación y criterios de desempate

`MotorClasificacion` procesa únicamente partidos que cumplan simultáneamente:
1. Pertenecer al `torneoId` solicitado (aislamiento estricto entre torneos y modalidades 5 vs. 5 y 7 vs. 7).
2. Tener etapa `LIGA` (excluyendo `CUARTOS`, `SEMIFINAL` y `FINAL`).
3. Estar en estado `FINALIZADO`.

### Reglas aplicadas
- **Puntuación configurable:** lee `puntosVictoria`, `puntosEmpate` y `puntosDerrota` desde la configuración del torneo (por defecto `3/1/0`).
- **Diferencia de puntos:** calcula `DIF = PF - PC` por equipo.
- **Ordenamiento:** primero por `puntosTabla` descendente y después según la lista ordenada sin duplicados de `CriterioDesempate` (`DIFERENCIA_PUNTOS`, `PUNTOS_FAVOR`, `VICTORIAS`).
- **Invariantes:** en toda tabla consistente, la suma de `PF` equivale a la suma de `PC`, y la suma de `PJ` es el doble de partidos finalizados contados.

### Distinción entre empate deportivo y empate irresuelto
- **Empate deportivo en un partido:** permitido en etapa `LIGA` (otorga puntos de empate). En eliminación directa/playoffs, un partido empatado requiere `ganadorDesempateId` perteneciente al encuentro y `motivoDesempate` no vacío antes de avanzar de ronda.
- **Empate irresuelto en tabla:** si dos o más equipos igualan en `PTS` y en **todos** los criterios configurados, se ordenan por `equipoId` únicamente para estabilidad visual, pero se activan las banderas `desempatePendienteEnPrimero` / `desempatePendienteEnTop4`. Ni `FormatoLiga` ni `FormatoLigaPlayoffs` adjudican campeón o clasificado de forma arbitraria.

---

## 3. Protección contra duplicados (Idempotencia) y errores

- **Primera fase repetida:** si el torneo ya cuenta con partidos generados, `generarPrimeraRondaEliminacion` y `generarSemifinalesPlayoffs` retornan lista vacía sin duplicar cruces.
- **Doble clic en siguiente ronda / final:** `generarSiguienteRonda` verifica la etapa más avanzada existente; si la `FINAL` ya fue generada, retorna `List.of()` sin crear una segunda final.
- **Rondas incompletas:** si existe al menos un partido en la etapa actual sin estado `FINALIZADO`, se rechaza el avance con `IllegalStateException` antes de generar cruces nuevos.
- **Campeón:** `obtenerCampeonEliminatorio` solo retorna `Optional.of(ganadorId)` cuando la `FINAL` existe, está `FINALIZADO` y posee un ganador válido.

---

## 4. Composición única (`AppBootstrap`) e Integración Continua

- `AppBootstrap` centraliza en un solo punto la creación de repositorios en memoria, calculadora de dominio, servicios, estrategias de competencia y la carga única de `DatosDemo`, evitando variables estáticas globales y pasando dependencias por constructor (y `ControllerFactory` hacia JavaFX).
- El flujo `.github/workflows/java-ci.yml` ejecuta `mvn --batch-mode clean test` con JDK 21 en cada `push` y `pull_request` hacia `main`.