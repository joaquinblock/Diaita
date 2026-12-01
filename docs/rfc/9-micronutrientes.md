# RFC 9: ¿Sumamos más nutrientes a `alimento` (sodio, grasas saturadas, vitaminas, minerales)?

- **Estado:** en discusión
- **Surgió en:** #9

## Contexto

Hoy `alimento` guarda 6 nutrientes por 100 g o 100 ml: calorías, proteínas, grasas, carbohidratos disponibles, azúcares y fibra. Todas las vistas (`v_plato_nutricion`, `v_comida_nutricion` y `v_dia_nutricion`) suman solo esos 6.

La migración 1 todavía no salió, así que sumar columnas ahora no cuesta nada: se edita la migración. Cuando salga, hará falta una migración nueva (`ALTER TABLE alimento ADD COLUMN ...`). Eso también es barato, pero cada columna nueva tiene que llegar a las vistas, al catálogo y a los CSV.

Cada nutriente que se suma tiene un costo: hay que cargarlo en los 59 alimentos y tiene que tener una fuente. Si el dato no está, queda PENDIENTE, y un total con pendientes es solo un mínimo (`README.md`, reglas).

## Preguntas para charlar

1. **¿Qué nutrientes sumamos?**
   - **Opción A: ninguno por ahora.**
     - Pro: no hay más carga ni más pendientes.
     - Contra: la app no puede avisar sobre el sodio ni sobre las grasas saturadas, que son los dos que más importan para la salud después de las calorías.
   - **Opción B: los que el rótulo argentino trae siempre y faltan: grasas saturadas, grasas trans y sodio.**
     - Pro: los trae todo envase, porque el rotulado nutricional obligatorio del CAA exige energía, carbohidratos, proteínas, grasas totales, saturadas y trans, fibra y sodio. Además, la Ley 27.642 (etiquetado frontal) pone sellos por exceso de sodio y de grasas saturadas, y USDA también los tiene.
     - Contra: 3 columnas más para cargar en los 59 alimentos.
   - **Opción C: micronutrientes completos:**
     - Vitaminas A, B1, B2, B3, B6, B9 (folato), B12, C, D, E y K.
     - Minerales: calcio, hierro, magnesio, potasio, zinc y fósforo.
     - Además, colesterol y omega-3.
     - Pro: con USDA, el cuadro nutricional queda completo.
     - Contra: los rótulos casi nunca los traen, así que en los productos envasados quedarían casi todos PENDIENTE. Para leerlos haría falta comparar contra la ingesta diaria recomendada (IDR), que hoy la app no tiene, y la carga se multiplica por 4.
   - **Recomendación: B ahora, y C solo si aparece una meta concreta** (por ejemplo "llego al hierro" o "me falta calcio"). Un número de vitamina sin una meta con qué compararlo no ayuda a decidir qué comer.

2. **¿Columnas en `alimento` o una tabla aparte?**
   - **Opción A: una columna por nutriente**, como ahora.
     - Pro: las vistas siguen siendo un `SUM` directo, y `STRICT` y los CHECK cuidan cada valor.
     - Contra: cada nutriente nuevo es una migración y un cambio en las 3 vistas.
   - **Opción B: tabla `alimento_nutriente (alimento_id, nutriente, cantidad, fuente)`.**
     - Pro: se suman nutrientes sin migración, con una fuente por valor.
     - Contra: las vistas tienen que pivotear, los CHECK por nutriente se complican y el catálogo y el backup se vuelven más complejos.
   - **Recomendación: A mientras sean pocos (B de la pregunta 1).** Si algún día se va por los micronutrientes completos (C), conviene la tabla aparte.

3. **¿Cuándo?**
   - **Opción A: en la migración 1, ya.**
     - Pro: no hace falta una migración extra.
     - Contra: mezcla datos nuevos en el ticket 9, que es un enabler técnico, y alarga sus tests y sus vistas.
   - **Opción B: en un ticket propio, antes de la épica 4 (Comida),** junto con la carga de los datos en los CSV.
     - Pro: el ticket 9 no crece, y el dato llega junto con su fuente.
     - Contra: hace falta una migración 2.
   - **Recomendación: B.**

## Acuerdos
<!-- Se completa después de la charla. -->
