# 4: Ver lo que gasto en un día sin entrenar

**Tipo:** Story
**Estado:** terminado
**Funcionalidad:** Épica 2, gasto energético (Fase 1), #2

## Historia
Como **usuario**,
quiero **elegir qué tan exigente es mi trabajo**,
para **saber cuánto gasto en un día normal sin entrenar, sin tener que adivinar un multiplicador de actividad**.

## Contexto
El PAL base sale del trabajo y cubre el día sin el ejercicio ([ADR 0001](../adr/0001-gasto-energetico.md), punto 3.2). Gasto del día = basal × PAL base. Depende de #3. No tiene pantalla: se verifica con tests sobre el cálculo, la validación y el repositorio del perfil.

Son **cuatro niveles de exigencia física**, con ejemplos orientativos para que el usuario ubique su propia dinámica laboral:

| Nivel | Ejemplos orientativos | PAL base |
|---|---|---|
| Sentado | Oficina, PC | 1,4 |
| De pie o liviano | Docente, comercio | 1,6 |
| En movimiento | Repositor, enfermería | 1,8 |
| Físico pesado | Albañil, carga | 2,0 |

## Criterios de aceptación
- **CA1: Gasto exacto y redondeo solo al mostrar**
  Dado el perfil de ejemplo de #3 (hombre, 80 kg, 1,78 m, 26 años) con trabajo sentado
  Cuando se calcula el gasto de un día sin actividades
  Entonces el cálculo devuelve 2813,982976 sin redondear, y el formateador lo muestra como "2.814 kcal"
- **CA2: Cada nivel con su PAL**
  Dado el mismo perfil
  Cuando se elige cada uno de los cuatro niveles
  Entonces el gasto del día da 2813,982976 ("2.814"), 3215,980544 ("3.216"), 3617,978112 ("3.618") y 4019,97568 ("4.020") kcal
- **CA3: El trabajo se guarda con el perfil**
  Dado que guardé el perfil con trabajo sentado y después lo cambié a de pie
  Cuando la app abre de nuevo sobre la misma base
  Entonces hay un único perfil, con trabajo de pie
- **CA4: Trabajo inválido**
  Dado un trabajo que no es ninguno de los cuatro niveles, vacío o `null`
  Cuando se valida el perfil
  Entonces la validación marca el campo trabajo y el perfil no se puede guardar
- **CA5: Perfil guardado sin trabajo**
  Dado un perfil guardado antes de esta story, sin trabajo
  Cuando se lee el perfil
  Entonces se lee sin error, con trabajo `null`, para que el usuario lo complete
  Y si se pide el gasto del día, no se calcula y el error dice que falta elegir el trabajo
- **CA6: El aviso de edad se propaga**
  Dado un perfil de 36 años o más, cuya basal trae `warning` (#3, CA6)
  Cuando se calcula el gasto del día
  Entonces el resultado trae el mismo `warning`; con 35 años, no trae ninguno

## Fuera de alcance
- **Un catálogo de profesiones o un buscador de oficios.** La app no convierte profesiones en PAL: ofrece los cuatro niveles con ejemplos orientativos y el usuario elige el que más se parece a su día.
- Las actividades del día: van en #5.
- La pantalla.

## Notas técnicas
- El cálculo devuelve el valor sin redondear; solo el formateador redondea, para no arrastrar errores al encadenar con #5 y #6. En Vitest se compara con `toBeCloseTo(valor, 5)`: en IEEE 754, 2009,98784 × 1,4 da 2813,9829760000004.
- Los niveles son un `as const` con su PAL: una sola fuente de verdad para la validación Zod y el cálculo.
- La lectura del repositorio no valida con el esquema de guardado: mapea la fila de SQLite y devuelve `workType: null` si falta. La validación corre solo al guardar.

## Definition of Done
- [ ] Cada criterio tiene un test que pasa
- [ ] Review aprobada
- [ ] Documentación afectada actualizada
