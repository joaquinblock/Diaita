# ADR 0004: Organización de la app: Diario, Comida y Gasto, pantallas apiladas y fuentes visibles

- **Estado:** aceptada
- **Fecha:** 2026-11-29

## Resumen

La app tiene tres secciones con un trabajo cada una: Diario (anotar y ver cómo vas), Comida (recetario y medidas) y Gasto. Se anota solo desde el Diario. En el celular no hay modales: cada pantalla interna entra encima de la anterior, con "‹ Pantalla anterior" y la barra de abajo siempre visible. Lo que se puede deshacer no pregunta; las sugerencias que piden decidir son tarjetas en línea en el Diario. Todo número científico lleva un ícono de info con su fuente. Cómo se ve cada pantalla está en [UI.md](../../UI.md), con el mockup como contrato visual.

## Contexto

La app es un contador de calorías más un calculador de gasto energético: van de la mano, pero cada uno tiene sus pantallas. El modelo es el backoffice de Hestia, donde cada ítem del menú es un módulo con sus pantallas adentro, adaptado al celular. La app afirma cosas que el usuario no puede comprobar solo (cuánto gasta, cuál es su meta, si el día estuvo bien) y para confiar tiene que ver de dónde sale cada número.

## Decisión

### 1. Tres secciones

| Sección | Trabajo |
|---|---|
| **Diario** | Registrar lo que comiste y ver cómo vas: la semana entera (L a D), el medidor del día y las comidas por momento ([ADR 0001](0001-gasto-energetico.md), punto 8) |
| **Comida** | Mantener el recetario y las medidas: crear, ver y editar platos; recipientes y medidas ([ADR 0003](0003-alimentos-y-medidas.md)) |
| **Gasto** | El gasto energético y la semana de actividades ([ADR 0001](0001-gasto-energetico.md)) |

- **Perfil** (sexo, edad, peso, altura, trabajo, objetivo y ritmo) va en un ícono arriba a la derecha.
- **Inicio llega cuando haya métricas** (grasa visceral en el tiempo, kcal bajadas), junto con el reporte para la nutricionista. Hasta entonces la app abre en Diario.

### 2. Se anota solo desde el Diario

1. Comida no anota: la ficha de un plato se ve y se edita.
2. **Cada momento de la comida** (desayuno, media mañana, almuerzo, merienda, cena) muestra los platos guardados para ese momento; un toque los anota. Un momento "ya pasó" por orden, no por horario, y se puede tocar igual para anotar tarde.
3. **El momento filtra** qué platos y medidas aparecen al anotar o armar.
4. **La calculadora tiene un solo objetivo según de dónde venís:** desde el Diario, anotar ("Comí esto"); desde algo ya anotado, corregirlo ("Actualizar"); desde Comida, guardar una receta ("Guardar").
5. **Lo que se anota con la calculadora es un plato temporal.** Si es igual a uno guardado, queda vinculado; si no, se puede guardar como plato después de comerlo.
6. **Cada entrada se puede quitar o corregir.** Quitar no pide confirmación: se puede deshacer.

### 3. Pantallas apiladas, sin modales en el celular

1. **Toda pantalla interna entra encima de la anterior**, como la pila de navegación de iOS y Material 3. Lo que era modal (armador, detalle del plato, cargar una medida, editar un recipiente) es una pantalla.
2. **Arriba a la izquierda va "‹ Pantalla anterior"** con el nombre de la pantalla a la que vuelve ("‹ Diario", "‹ Panqueque"); debajo, el título grande, y un subtítulo cuando hace falta. La derecha queda para las acciones.
3. **Sin miga de pan:** en el celular su costo supera su beneficio ([NN/g](https://www.nngroup.com/articles/breadcrumbs/), [Visa](https://design.visa.com/components/breadcrumbs/usage/), [Census Bureau](https://census.gov/library/working-papers/2024/adrm/rsm2024-01.html)).
4. **La barra de abajo se ve siempre**, también en las pantallas internas. Tocar la pestaña en la que estás vuelve al principio de la sección.

### 4. Avisos y decisiones, sin modales

Nada interrumpe al usuario con una ventana encima. Cada aviso o decisión va donde está lo que afecta, y la forma sale de una sola pregunta: **¿se puede deshacer?**

| Situación | Ejemplos | Cómo se resuelve |
|---|---|---|
| **Acción que se puede deshacer** | Quitar una entrada del Diario, borrar un plato, un recipiente o una medida, quitar una actividad | Se hace al toque, sin preguntar. Abajo, encima de la barra, aparece un aviso con **Deshacer** durante 4 segundos ([UI.md](../../UI.md)) |
| **Cambio de un dato que mueve los números** | Edad, peso, altura, trabajo, objetivo, ritmo | En su pantalla, **antes de guardar** se ve ahí mismo qué cambia: "Tu meta pasa de 2.590 a 2.810 kcal", "El plan pasa de 12 a 19 semanas". Se guarda sin preguntar y el aviso trae **Deshacer** |
| **Sugerencia que pide decidir** | Revisión semanal, llegada a la meta, plan de más de 4 meses, pausa, recuperar una sesión salteada | **Tarjeta en línea** en el Diario, arriba del medidor del día. Dos botones con el verbo de cada camino ("Pasar a mantenimiento", "Seguir en déficit"), nunca "Sí" y "No". Queda hasta que se decide, o hasta que se pospone si la decisión lo permite. "Ver por qué" abre la cuenta en una pantalla apilada |
| **Aviso sobre un número o un dato** | Edad fuera del rango de Ten Haaf, running lento, peso objetivo bajo IMC 18,5, semana sin datos suficientes para ajustar | Texto en línea, pegado al número o al campo que afecta, con su ícono de info (punto 5). No bloquea y no se descarta: es parte del dato |
| **Resumen** | "Así cerró ayer" | Tarjeta en línea que se puede descartar y después queda en el historial ([ADR 0001](0001-gasto-energetico.md), punto 8) |
| **Error de validación** | Peso fuera de rango, ritmo inválido | Debajo del campo, mientras se escribe, sin esperar a Guardar |
| **Acción sin vuelta atrás** | Borrar todos los datos | Pantalla apilada que dice qué se pierde, con el botón destructivo nombrado por su verbo ("Borrar todo") y lejos de la acción principal (Fitts). Es la única que pide confirmación (Nielsen 3 y 5) |

- **Si conviven varias tarjetas**, las de decisión van primero y solo una se destaca (Von Restorff). Las demás se ven, en estilo discreto.
- **El mismo tipo de aviso se ve igual en toda la app** (similitud, Nielsen 4): quien aprendió la tarjeta de la revisión semanal ya sabe leer la de llegada.

### 5. Cada número científico muestra su fuente

1. Todo número o regla que salga de un cálculo (gasto, PAL, MET, meta, zonas, densidades) lleva un **ícono de info** chico y discreto.
2. Al tocarlo (o pasar el mouse en la PC) se despliega ahí mismo, debajo del título, qué se toma y la fuente de [`docs/fuentes/calculo-energetico.md`](../fuentes/calculo-energetico.md).
3. Si el valor es **criterio de la app**, o se usa fuera del rango validado (Ten Haaf después de los 35 años), lo dice.
4. El área táctil mide **44 × 44 px** aunque el ícono se vea chico (Fitts, WCAG 2.5.5).

## Alternativas descartadas

| Alternativa | Por qué no |
|---|---|
| Barra por pantallas sueltas (Inicio para armar, Gasto, Reporte) | No tenía lugar para anotar lo que comiste |
| Inicio con la semana y el medidor, y Comida › Hoy para anotar | El mismo día en dos lugares |
| Anotar también desde Comida | Dos caminos para lo mismo |
| La calculadora con anotar y guardar a la vez | No queda claro para qué entraste |
| Preguntar si guardar antes de anotar | Obliga a decidir antes de saber si lo vas a repetir |
| "Ya pasó" por horario fijo | Obliga a configurar horarios y falla en días corridos |
| Modales y paneles desde abajo | En el celular tapan la barra y no dicen dónde estás |
| Confirmar antes de quitar o borrar ("¿Seguro?") | Se acepta sin leer por costumbre, y Deshacer ya cubre el error ([NN/g](https://www.nngroup.com/articles/confirmation-dialog/)). Se reserva para lo que no tiene vuelta atrás |
| Botones "Sí" y "No" en las sugerencias | Obligan a releer la pregunta para saber qué hace cada uno |
| La sugerencia como pantalla que aparece sola al abrir la app | Interrumpe al que entró a anotar una comida |
| Miga de pan junto a la flecha | Ocupa espacio, se corta y en apps casi no se usa |
| Flecha sola, sin nombre | No dice adónde volvés |
| Esconder la barra en las pantallas internas | Obliga a volver paso a paso para cambiar de sección |

## Consecuencias

- Cada sección responde una pregunta: "¿qué comí y cómo voy?", "¿qué preparo?", "¿cuánto gasté?".
- En el modelo, una entrada del día guarda sus propias cantidades y, opcionalmente, el plato al que corresponde.
- Cada decisión nueva deja su fuente en el documento de fuentes antes de llegar a la pantalla.
- **Negativa:** si mirás un plato en Comida y te lo comés, hay que ir al Diario para anotarlo.
- **Negativa:** para volver varios pasos hay que tocar varias veces "‹" o la pestaña de abajo.
- **Negativa:** la barra siempre visible ocupa alto de pantalla.
- **Negativa:** si alguien anota la cena antes que el almuerzo, el almuerzo queda como salteado.

## Pendiente

- Cuánto de la meta del día le toca a cada comida.
- Qué muestra el reporte para la nutricionista.
