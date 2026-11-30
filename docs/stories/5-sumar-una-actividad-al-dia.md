# 5: Sumar una actividad al día

**Tipo:** Story
**Estado:** borrador
**Funcionalidad:** Épica 2, gasto energético (Fase 1), #2

## Historia
Como **usuario**,
quiero **cargar una sesión de gimnasio o una salida a correr en un día**,
para **saber cuánto más gasto ese día que uno sin entrenar**.

## Contexto
Cada actividad suma ΔPAL = (MET − PAL base) × minutos ÷ 1440, y el gasto del día es basal × (PAL base + Σ ΔPAL) ([ADR 0001](../adr/0001-gasto-energetico.md), punto 3.3). Depende de #4. No tiene pantalla.

- **Gimnasio:** se carga duración, RPE y descanso (más de 3 min, 1–3 min, menos de 1 min). El MET sale del [Compendio 2024](../fuentes/calculo-energetico.md#compendio-2024): más de 3 min → 5,0 (02052); 1–3 min con RPE ≤ 6 → 3,5 (02054); 1–3 min con RPE ≥ 7 → 6,0 (02050); menos de 1 min → 5,8 (02055).
- **Running:** se carga ritmo (min/km) y duración. velocidad = 1000 ÷ ritmo (m/min); MET = (0,2 × velocidad + 3,5) ÷ 3,5 ([ACSM](../fuentes/calculo-energetico.md#acsm-ecuaciones)). La ecuación vale para correr, desde unos 134 m/min (~7:28 min/km).

## Criterios de aceptación
- **CA1: Gimnasio**
  Dado el perfil de ejemplo con trabajo sentado
  Cuando cargo 60 min de gimnasio con descanso de 1–3 min y RPE 8
  Entonces la sesión suma 385,2476693 kcal ("385 kcal") y el gasto del día da 3199,230645 ("3.199 kcal")
  Y el MET es 5,0 con descanso de más de 3 min; 3,5 con 1–3 min y RPE 6; 6,0 con 1–3 min y RPE 7; y 5,8 con menos de 1 min
- **CA2: Running**
  Dado el mismo perfil
  Cuando cargo 60 min de running a 5:30 min/km
  Entonces el MET es 11,38961039 ("11,4") y la salida suma 836,6248087 kcal ("837 kcal"), sin aviso
- **CA3: Running lento**
  Dado una salida a correr
  Cuando el ritmo es 7:29 min/km, no trae aviso
  Y cuando es 7:30 min/km o más lento, la actividad se calcula igual y trae un `warning`: "Con ritmos de 7:30 min/km o más lentos, la ecuación de running pierde precisión: la estimación puede tener más desvío."
- **CA4: Actividades guardadas, quitadas y aisladas por fecha**
  Dado que cargué las actividades de CA1 y CA2 el 30/11/2026
  Cuando la app abre de nuevo sobre la misma base
  Entonces siguen las dos, el gasto del 30/11 da 4035,855454 ("4.036 kcal") y el del 1/12 sigue en 2813,982976
  Y si quito las dos, el 30/11 vuelve a 2813,982976
- **CA5: Datos inválidos y límites de cada actividad**
  Dado una duración de 0, negativa, de más de 1440 min, NaN o Infinity; un RPE que no es entero de 1 a 10; un ritmo fuera de 2:30–15:00 min/km, NaN o Infinity; o un descanso que no es ninguna de las tres opciones
  Cuando se valida la actividad
  Entonces la validación marca qué campo falla y la actividad no se puede guardar
  Y los límites 1 y 1440 min, RPE 1 y 10, y ritmo 2:30 y 15:00 min/km pasan sin error
- **CA6: El día no tiene más de 1440 minutos**
  Dado un día con 1320 min de actividades cargadas
  Cuando intento guardar otra de 121 min
  Entonces no se guarda y el error dice que ese día quedan 120 min libres
  Y una de 120 min se guarda sin error

## Fuera de alcance
- Caminata, pilates y el resto de las tarjetas con rango del Compendio.
- Caminata detectada por los pasos de Health Connect.
- Actividades con MET menor o igual al PAL base: hoy no pueden pasar (el MET mínimo es 3,5 y el PAL máximo, 2,0). Se deciden, con sus tests, cuando llegue la primera actividad suave ([ADR 0001](../adr/0001-gasto-energetico.md), pendiente).
- La pantalla.

## Notas técnicas
- El aviso de edad (#3, CA6) sigue llegando al gasto del día, como en #4. El aviso de running va en la actividad, no en el día.
- La duración de cada actividad se valida en el esquema Zod (en la UI, al escribir). La suma del día se valida al guardar, porque necesita leer las otras actividades de esa fecha.
- Una actividad pertenece a un día del calendario local (`YYYY-MM-DD`), sin hora ni zona horaria.
- El ritmo se guarda en segundos por km (150–900), para no operar con minutos decimales.
- Los valores sin redondear se comparan con `toBeCloseTo(valor, 5)`.
- El rango de ritmo y el umbral de 7:30 son criterio de la app.

## Definition of Done
- [ ] Cada criterio tiene un test que pasa
- [ ] Review aprobada
- [ ] Documentación afectada actualizada
