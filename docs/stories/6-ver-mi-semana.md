# 6: Ver el gasto de mi semana

**Tipo:** Story
**Estado:** borrador
**Funcionalidad:** Épica 2, gasto energético (Fase 1), #2

## Historia
Como **usuario**,
quiero **ver el gasto de cada día de la semana y el promedio**,
para **saber cuánto comer en promedio sin que los días de entrenamiento me desordenen la cuenta**.

## Contexto
Gasto semanal promedio = suma del gasto de los 7 días ÷ 7 ([ADR 0001](../adr/0001-gasto-energetico.md), punto 3.4). La semana va de lunes a domingo, como el Diario ([ADR 0004](../adr/0004-organizacion-de-la-app.md)). Depende de #5. No tiene pantalla.

## Criterios de aceptación
- **CA1: Semana con tres días de gimnasio**
  Dado el perfil de ejemplo con trabajo sentado y la sesión de gimnasio de #5 el lunes, el miércoles y el viernes
  Cuando se pide el gasto de la semana
  Entonces el lunes, el miércoles y el viernes dan 3199,230645; los otros cuatro, 2813,982976; y el promedio, 2979,08912 ("2.979 kcal")
- **CA2: Semana sin actividades**
  Dado el mismo perfil y ninguna actividad en la semana
  Cuando se pide el gasto de la semana
  Entonces los siete días y el promedio dan 2813,982976
- **CA3: Qué semana devuelve cada día**
  Dado el jueves 3/12/2026, el lunes 30/11/2026 o el domingo 6/12/2026
  Cuando se pide la semana de ese día
  Entonces devuelve del lunes 30/11 al domingo 6/12/2026, siete fechas distintas y seguidas
- **CA4: Cruce de año y cambio de horario**
  Dado el jueves 31/12/2026, o una semana con cambio de horario de verano en la zona del dispositivo (por ejemplo, el 29/3/2026 en `Europe/Madrid`)
  Cuando se pide su semana
  Entonces devuelve siete fechas distintas y seguidas, de lunes a domingo: del 28/12/2026 al 3/1/2027, y del 23/3 al 29/3/2026
- **CA5: Actividades fuera de la semana**
  Dado una actividad el domingo 29/11/2026 y otra el lunes 7/12/2026
  Cuando se pide la semana del 30/11 al 6/12/2026
  Entonces ninguna de las dos suma
- **CA6: Sin perfil y aviso de edad**
  Dado que no hay perfil cargado
  Cuando se pide el gasto de la semana
  Entonces no se calcula y el error dice que falta completar el perfil
  Y con un perfil de 36 años o más, la semana trae el mismo `warning` de edad (#3, CA6)

## Fuera de alcance
- La meta de calorías y el objetivo: dependen de la Fase 2 y del perfil completo.
- La pantalla.

## Notas técnicas
- **Fechas de calendario puras.** El lunes y los siete días se calculan sobre componentes de calendario en UTC (`Date.UTC(año, mes - 1, día)` y `setUTCDate`) o sobre strings `YYYY-MM-DD`; nunca sumando `24 * 60 * 60 * 1000` ms a una fecha local, que repite o saltea un día en los cambios de horario.
- **Sin mezclar UTC y local:** `new Date("2026-11-30")` es medianoche UTC, que en UTC−3 cae el 29/11 a las 21:00, y `getDate()` da 29. Solo se convierte a fecha local en un lugar: al tomar "hoy" del reloj.
- La fecha de hoy llega desde afuera (un reloj inyectable), para que los tests no dependan de la fecha real. El test de CA4 fija la zona horaria (`TZ=Europe/Madrid`) para que el cambio de horario ocurra de verdad.
- Los valores sin redondear se comparan con `toBeCloseTo(valor, 5)`.

## Definition of Done
- [ ] Cada criterio tiene un test que pasa
- [ ] Review aprobada
- [ ] Documentación afectada actualizada
