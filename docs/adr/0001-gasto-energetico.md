# ADR 0001: Gasto energético

- **Estado:** aceptada. El [0007](0007-historial-de-peso-y-objetivo.md) reemplaza el pesaje del día (punto 2), cuándo se reinicia la ventana (4.2), la EMA (4.3 y 6.4) y que el % de grasa no se guarde (5.1.1)
- **Fecha:** 2026-11-29

## Resumen

El gasto se calcula en dos fases. En la **Fase 1**, desde el día 1, sale de fórmulas: basal de Ten Haaf × PAL del día, donde el PAL suma el trabajo y cada actividad con su MET. En la **Fase 2**, a partir de las 2 semanas, la app compara lo que comiste con cómo se movió tu peso (TDEE empírico) y recalibra el total cada semana. Desde ahí, las fórmulas solo **reparten** el gasto entre los días; el peso **decide el total**. Los datos llegan de Health Connect cuando están; si no, los carga el usuario en la app.

## Contexto

La app es para gente que entrena. Las calculadoras comunes usan un multiplicador fijo ("moderadamente activo = 1,55") que no distingue una semana con entrenamientos de una sin ellos, y elegir esa categoría es "quizás lo más difícil" de usar las ecuaciones ([NASEM](../fuentes/calculo-energetico.md#nasem-2023)). Sumar el costo de cada actividad sirve para ordenar los días, pero contra agua doblemente marcada se queda corto ([diario de 7 días](../fuentes/calculo-energetico.md#diario-7-dias-2008)), y el cuerpo compensa en promedio un 28 % del gasto del ejercicio, con mucha diferencia entre personas ([Careau](../fuentes/calculo-energetico.md#careau-2021)). Ninguna fórmula baja de ±10–15 % de error: hay que medir con el peso.

## Decisión

### 1. Las fases

| Fase | Desde cuándo | Qué calcula | Para qué |
|---|---|---|---|
| **1. Gasto teórico** | Día 1 | Basal × PAL del día, con MET por actividad (punto 3) | Estimar el total al arrancar y repartirlo entre los días según la carga |
| **2. Recalibración** | 14 días con datos válidos; después, cada 7 días | TDEE empírico: comida + tendencia del peso (punto 4) | Decidir el total de la semana |

En la Fase 2 el total sale del TDEE empírico. La Fase 1 sigue corriendo para repartir ese total entre los días y para explicar cada número en el ícono de info.

### 2. De dónde sale cada dato

Health Connect primero; si no está, lo carga el usuario en Nutrición. Nutrición lee todo detrás de un repositorio (`FuenteDeActividad`): hoy con JSON de prueba con la forma exacta de los registros de Health Connect, y con Capacitor, de Health Connect ([ADR 0002](0002-plataforma.md)). Solo cambia esa implementación.

| Dato | Con Health Connect | Sin Health Connect |
|---|---|---|
| Peso | `WeightRecord`, de la balanza vía la app del fabricante | El usuario lo carga a mano |
| Fecha de nacimiento (de ahí sale la edad), sexo, altura, trabajo, objetivo | — | Perfil, cargado una vez |
| Comida | — | Diario de la app |
| Sesiones (gimnasio, running, caminata, pádel) | `ExerciseSessionRecord` y `PlannedExerciseSessionRecord`, más el JSON de la app de entrenamiento | Tarjetas del salvavidas de Nutrición |
| Pasos | `StepsRecord`: solo los bloques de caminata (punto 3.3) | No se cargan; la caminata va como tarjeta con su duración |
| Calorías del reloj | Solo para comparar, nunca para calcular: 10 a 40 % de error ([relevamiento](../integraciones/health-connect.md#qué-tan-exacto-es-cada-dato)) | — |

- **Un pesaje por día:** si hay varios, cuenta el primero del día. Es criterio de la app: en ayunas el peso varía menos.
- **Las sesiones planificadas y cumplidas** llegan de la app de entrenamiento cuando exista (punto 9).

### 3. Fase 1: gasto teórico

El ejemplo de toda esta sección es un hombre de 80 kg, 1,78 m y 26 años, con trabajo de oficina y 1 hora de gimnasio intenso.

#### 3.1 Basal: Ten Haaf

Es la energía que el cuerpo gasta en reposo durante 24 horas. Se calcula con la ecuación de Ten Haaf, la más precisa en deportistas ([Ten Haaf](../fuentes/calculo-energetico.md#ten-haaf-2014), [O'Neill](../fuentes/calculo-energetico.md#oneill-2023)), en kcal/día:

$$
\text{Basal} = 11{,}936 \times \text{peso (kg)} + 587{,}728 \times \text{altura (m)} - 8{,}129 \times \text{edad} + 191{,}027 \times \text{sexo} + 29{,}279
$$

con sexo = 1 para hombres y 0 para mujeres. El peso es el último de la tendencia.

- **Ejemplo:** 954,9 + 1.046,2 − 211,4 + 191,0 + 29,3 = **2.010 kcal/día**.

#### 3.2 PAL base: el trabajo y la vida cotidiana

El PAL base cubre el día sin el ejercicio. Se toma la parte baja de cada rango, porque el ejercicio se suma aparte ([Black](../fuentes/calculo-energetico.md#black-1996), [EFSA](../fuentes/calculo-energetico.md#efsa-2013)):

| Trabajo | PAL base |
|---|---|
| Sentado (oficina, PC) | 1,4 |
| De pie o liviano (docente, comercio) | 1,6 |
| En movimiento (repositor, enfermería) | 1,8 |
| Físico pesado (albañil, carga) | 2,0 |

Los pasos sueltos del día (ir a la cocina, al colectivo) ya están acá y no se suman aparte.

#### 3.3 MET: lo que suma cada actividad

El PAL y el MET no compiten: sumar los MET de cada actividad es la forma de armar el PAL del día ([FAO](../fuentes/calculo-energetico.md#fao-2004)). Cada actividad suma:

$$
\Delta\text{PAL} = \frac{(\text{MET} - \text{PAL base}) \times \text{minutos}}{1440}
$$

- **¿Por qué se resta el PAL base y no 1?** Porque sin entrenar, esos minutos se habrían pasado al nivel de un día normal, no en reposo. Restar 1 cuenta dos veces la parte cotidiana de esos minutos.
- **No se aplica un factor de compensación** (× 0,72): el 28 % de Careau es un promedio, y la Fase 2 mide la compensación de cada persona.
- **Ejemplo** (60 min a 6 MET, oficina): (6 − 1,4) × 60 ÷ 1440 = **+0,19**, que son 0,19 × 2.010 = **385 kcal**.

El MET sale de cada tipo de actividad:

| Actividad | Qué se carga | Cómo sale el MET |
|---|---|---|
| Running | Ritmo (min/km) y duración | Ecuación del ACSM en llano ([ACSM](../fuentes/calculo-energetico.md#acsm-ecuaciones)) |
| Gimnasio | Duración, RPE y descanso. Con la app de entrenamiento salen de las series | Código del Compendio según el descanso y las repeticiones |
| Caminata de Health Connect | Nada: se detecta en los pasos | Por la cadencia o la velocidad |
| Caminata como tarjeta, pilates y el resto | Duración y RPE | Dentro del rango del Compendio, según el RPE |

**Running:**

$$
\text{velocidad (m/min)} = \frac{1000}{\text{ritmo (min/km)}} \qquad \text{MET} = \frac{0{,}2 \times \text{velocidad} + 3{,}5}{3{,}5}
$$

- **Ejemplo:** 5:30 min/km son 182 m/min, y el MET da **≈ 11,4**.

**Gimnasio.** El descanso y las repeticiones eligen el código del [Compendio 2024](../fuentes/calculo-energetico.md#compendio-2024); el RPE ubica la intensidad dentro de él. El gasto depende sobre todo de la densidad de la sesión, no del esfuerzo de cada serie:

| Lo que registró la sesión | Código | MET |
|---|---|---|
| Descanso de 3 min o más, 1–5 reps | 02052 | 5,0 |
| Descanso de 1–3 min, 6–15 reps, RPE ≤ 6 | 02054 | 3,5 |
| Descanso de 1–3 min, 6–15 reps, RPE ≥ 7 | 02050 | 6,0 |
| Descanso de menos de 60 s o superseries | 02055 | 5,8 |
| Circuito con kettlebell o parte aeróbica, sin pausa | 02040 | 7,5 |
| Peso corporal, general / intenso | 02056 / 02057 | 3,0 / 6,5 |

En el salvavidas, el descanso se pregunta con tres opciones: más de 3 min, 1–3 min, menos de 1 min.

**Caminata de Health Connect.** De los `StepsRecord` del día se toman solo los bloques de **≥ 15 minutos seguidos a ≥ 100 pasos/min** que no se superponen con una sesión ni con una tarjeta. Así, los pasos de una salida a correr no se cuentan dos veces. ≥ 100 pasos/min es intensidad moderada (~3 MET) y ≥ 130, vigorosa (~6 MET) ([Tudor-Locke](../fuentes/calculo-energetico.md#tudor-locke-2019)):

$$
\text{cadencia} = \frac{\text{pasos del bloque}}{\text{minutos del bloque}}
$$

Si hay un `DistanceRecord`, el MET sale de la velocidad con el Compendio; si no, vale 3 MET desde 100 pasos/min y 6 MET desde 130.

- **Ejemplo:** 30 min a 110 pasos/min, oficina: (3 − 1,4) × 30 ÷ 1440 = +0,033, que son **67 kcal**.

**Caminata como tarjeta, pilates y el resto:**

$$
\text{MET} = \text{MET}_{\min} + \frac{(\text{RPE} - 1) \times (\text{MET}_{\max} - \text{MET}_{\min})}{9}
$$

#### 3.4 Gasto del día y de la semana

$$
\text{PAL del día} = \text{PAL base} + \sum \Delta\text{PAL de cada actividad}
$$

$$
\text{Gasto del día} = \text{Basal} \times \text{PAL del día} \qquad \text{Gasto semanal promedio} = \frac{\sum \text{gasto de los 7 días}}{7}
$$

- **Ejemplo:** 2.010 × (1,4 + 0,19) = **3.199 kcal** el día con gimnasio, y 2.010 × 1,4 = **2.814 kcal** un día sin entrenar.

> **Es solo el punto de partida.** El error esperable es de ±10–15 %. La Fase 2 lo corrige con el cuerpo de cada uno.

### 4. Fase 2: recalibración con el peso (TDEE empírico)

Cuando ya registrás comidas y pesajes, la app deja de depender de la teoría: compara lo que comiste con cómo se movió tu peso.

#### 4.1 La fórmula

$$
\text{TDEE empírico} = \text{ingesta promedio} - \frac{\Delta W \times 7.700}{D}
$$

con D los días de la ventana y ΔW el cambio de peso en esa ventana (punto 4.3). Es balance de energía: si el peso no se movió, gastaste lo que comiste.

- **Ejemplo:** en 21 días comiste en promedio 2.700 kcal y la tendencia bajó 0,9 kg. TDEE = 2.700 − (−0,9 × 7.700 ÷ 21) = 2.700 + 330 = **3.030 kcal/día**.

#### 4.2 Cuándo se recalibra

- **Check-in cada 7 días**, con una tarjeta que muestra el cálculo; el usuario lo acepta o lo pospone.
- **El primero llega con 14 días** de datos válidos. Después, la ventana es de los últimos **21 días**.
- **Datos mínimos:** ≥ 3 pesajes por semana y comida registrada en ≥ 6 de cada 7 días de la ventana (12 de 14, 18 de 21). Si no alcanza, esa semana no se ajusta y la tarjeta dice por qué.
- **Un día sin registrar nunca cuenta como 0 kcal**, ni se rellena con el promedio. Suelen ser días en que se comió de más: rellenarlos haría creer que gastás menos y la app recortaría de más.
- **Después de un cambio de objetivo o del comienzo de una pausa**, los pesajes de los primeros 7 días no entran en la recta: es cuando el glucógeno y el agua suben o bajan de golpe (punto 6.3). La ventana vuelve a empezar y la primera revisión llega con 14 días válidos, o sea al día 21. Los 7 días son criterio de la app.
  - **Por qué no alcanza con pausar el ajuste:** si 1 kg de agua entra en los primeros 3 días y después el peso queda plano, la recta de 14 días lee +0,07 kg/día, unas 560 kcal/día de gasto de menos.

#### 4.3 El cambio de peso: regresión lineal

La balanza oscila de un día para otro por agua, sodio, glucógeno y contenido intestinal. Por eso ΔW no es "último peso − primer peso", sino la pendiente de una recta ajustada a todos los pesajes de la ventana:

$$
\Delta W = \text{pendiente (kg/día)} \times D
$$

La regresión tolera días sin pesaje y no necesita un valor inicial. Para **dibujar** la tendencia y para decidir **la llegada a la meta** (punto 6.4) se usa una media móvil exponencial, como en [Hacker's Diet](../fuentes/calculo-energetico.md#hackers-diet):

$$
\text{EMA}_{\text{hoy}} = \alpha \times \text{peso}_{\text{hoy}} + (1 - \alpha) \times \text{EMA}_{\text{ayer}} \qquad \alpha = \frac{2}{N + 1},\ N = 20 \Rightarrow \alpha \approx 0{,}1
$$

#### 4.4 El 7.700

1 kg de grasa corporal tiene unas 7.700 kcal ([Wishnofsky](../fuentes/calculo-energetico.md#kcal-por-kg)). En gente con poca grasa el valor real es más bajo, ~5.900 kcal/kg con 20 kg de grasa ([Hall](../fuentes/calculo-energetico.md#hall-2008)), porque con lo que se baja se va también algo de masa magra.

Se queda igual: como la meta convierte el ritmo a kcal con la misma constante (punto 5.1), el error se cancela y el bucle llega al ritmo que pediste. Lo único que queda inflado es el número que se muestra: el TDEE y el déficit en kcal salen ~100–150 kcal/día altos en gente magra. El ícono de info lo dice.

#### 4.5 Frenos

1. **Zona muerta de 100 kcal/día:** si el TDEE nuevo difiere del vigente en menos de eso, no cambia nada. El ruido de la estimación es de ~140–280 kcal/día; con una zona más chica, la meta cambiaría por agua.
2. **Tope de ±150 kcal/día por semana**, aunque la cuenta pida más.
3. **Piso:** la meta nunca baja de 0,8 × basal (punto 5.4).

- **Ejemplo:** con un TDEE vigente de 2.900, el empírico de 3.030 pasa la zona muerta (+130) y queda en **3.030**. Si el empírico diera 3.250 (+350), subiría solo a **3.050**. Si diera 2.960 (+60), no cambiaría.

### 5. Meta

#### 5.1 Meta diaria promedio según el objetivo

| Objetivo | Meta diaria promedio |
|---|---|
| Bajar | Gasto − déficit |
| Ganar músculo | Gasto + superávit |
| Mantener | Gasto × 1,00 |

El gasto es el de la Fase 2 cuando existe; si no, el de la Fase 1. Para bajar o ganar, el usuario elige un **ritmo R en % del peso por semana**:

| Objetivo | Ritmo R | Por defecto |
|---|---|---|
| Bajar | 0,25 a 1 ([Helms](../fuentes/calculo-energetico.md#helms-2014)) | 0,5 |
| Ganar músculo | 0,25 a 0,5 ([Iraki](../fuentes/calculo-energetico.md#iraki-2019)) | 0,25, porque Iraki pide ir más conservador a los avanzados |

El déficit y el superávit salen de la misma fórmula:

$$
\text{Déficit (kcal/día)} = \frac{\text{peso} \times \frac{R}{100} \times 7.700}{7} = \text{peso} \times R \times 11
$$

- **Ejemplo:** 80 kg a 0,5 % por semana = 0,4 kg/semana = **440 kcal/día** de déficit. Con el TDEE de 3.030, la meta queda en **2.590 kcal/día**. Para ganar a 0,25 %, el superávit es de **220 kcal/día**.
- El 7.700 tampoco es exacto para el tejido que se gana, pero el error se cancela igual que al bajar (punto 4.4).

#### 5.1.1 Objetivo desde el % de grasa

El objetivo es siempre un **peso en kg**. Si el usuario conoce su % de grasa, un atajo opcional lo calcula conservando la masa magra:

$$
\text{Peso objetivo} = \frac{\text{peso} \times (1 - \%\text{ grasa actual})}{1 - \%\text{ grasa objetivo}}
$$

- **Ejemplo:** 80 kg con 20 % de grasa son 64 kg de masa magra; con 12 % de grasa, el peso objetivo es 64 ÷ 0,88 = **72,7 kg**.
- **El % de grasa no se guarda:** solo sirve para la cuenta.
- **Supone que no se pierde masa magra**, y algo se pierde (punto 4.4): el objetivo real queda un poco más abajo. El ícono de info lo dice como criterio de la app.

#### 5.2 Reparto por tipo de día

El carbo sigue a la carga de cada día ([Impey](../fuentes/calculo-energetico.md#impey-2018), [ACSM 2016](../fuentes/calculo-energetico.md#acsm-2016)), pero la semana suma lo mismo:

| Tipo de día | Peso |
|---|---|
| Descanso | 0,92 |
| Moderado | 1,00 |
| Fuerte | 1,08 |

$$
\text{Meta semanal} = \text{meta diaria promedio} \times 7 \qquad \text{Meta del día} = \text{meta semanal} \times \frac{\text{peso del día}}{\sum \text{pesos de los 7 días}}
$$

- El descanso que va antes de un día fuerte pesa 1,00: el carbo de esa noche recarga el glucógeno ([Burke](../fuentes/calculo-energetico.md#burke-2017)).
- **Tope:** ningún día se aleja más de ±8 % del promedio; lo que sobra se reparte entre los otros días. Ejemplo con 6 descansos y 1 fuerte: sin tope, el fuerte daría +14,5 %; con tope queda en +8 % y cada descanso en −1,3 %.
- La proteína es la misma todos los días; lo que se mueve es el carbo. Es **2,0 g/kg de peso al bajar** y **1,8 g/kg al mantener o ganar**. Con 15–20 % de grasa, los 2,0 g/kg de peso son 2,35–2,5 g/kg de masa magra, dentro de los 2,3–3,1 de [Helms](../fuentes/calculo-energetico.md#helms-2014), sin pedir el % de grasa; los 1,8 caen dentro de los 1,6–2,2 de [Schoenfeld y Aragon](../fuentes/calculo-energetico.md#schoenfeld-aragon-2018).

#### 5.3 Piso

La meta nunca baja de 0,8 × basal. El peso objetivo lo pone el usuario, con un aviso si queda bajo IMC 18,5 ([OMS](../fuentes/calculo-energetico.md#oms-imc)).

### 6. Duración del déficit

1. **No hay un número fijo de semanas.** Ninguna fuente dice "N semanas para la persona X". La duración sale de cuánto hay que bajar y a qué ritmo:

   $$
   \text{Semanas} = \frac{\text{peso actual} - \text{peso objetivo}}{\text{peso} \times \frac{R}{100}}
   $$

   - **Ejemplo:** de 80 a 75,3 kg (del 20 % al 15 % de grasa conservando la masa magra) a 0,5 % por semana: 4,7 ÷ 0,4 = **~12 semanas**.
2. **Aviso, no candado**, si el plan pasa de 4 meses: una tarjeta en línea en el Diario ([ADR 0004](0004-organizacion-de-la-app.md), punto 4). Es lo máximo observado en gente que entrena: 12 semanas en [ICECAP](../fuentes/calculo-energetico.md#icecap-2021) y 2 a 4 meses en culturistas ([Helms](../fuentes/calculo-energetico.md#helms-2014)). El ícono de info aclara que cuanto más magro estás, más lento conviene ir.
3. **Pausa opcional** de 1–2 semanas en mantenimiento, ofrecida para el hambre y el ánimo, no como obligación. En gente que entrena las pausas no hacen perder más grasa ([ICECAP](../fuentes/calculo-energetico.md#icecap-2021)). Al empezarla, la app avisa que el peso puede subir 0,5–1,5 kg por glucógeno y agua, no por grasa: cada gramo de glucógeno retiene ~3 g de agua ([Olsson y Saltin](../fuentes/calculo-energetico.md#olsson-saltin-1970)). El rango de 0,5–1,5 kg es criterio de la app.
4. **Al llegar al objetivo**, aparece una tarjeta en línea en el Diario con dos caminos: "Pasar a mantenimiento" (el TDEE empírico vigente) o seguir con el objetivo ([ADR 0004](0004-organizacion-de-la-app.md), punto 4). Sugiere sostener el mantenimiento 1–2 semanas mientras se estabiliza el glucógeno.
   - **Cuándo se llega:** cuando la EMA del peso (punto 4.3) cruza el peso objetivo, nunca por un pesaje suelto. Vale para bajar y para ganar.
   - **No vuelve a saltar:** una vez que el usuario pasa a mantenimiento, el objetivo queda cumplido aunque el peso suba 0,5–1,5 kg por agua.

### 7. Sesión salteada

1. **Recuperarla se decide en la app de entrenamiento** ("¿Querés recuperarla? Elegí el día"); sin ella, lo propone el salvavidas.
2. Si se recupera, el día elegido pasa a fuerte y su meta sube (punto 5.2).
3. **Si no se recupera, los días que quedan no cambian.** Saltear 75 min de gimnasio son ~400 kcal, ~57 por día en la semana: menos que el error de la estimación.
4. Si se avisa antes ("hoy no voy"), el día pasa a descanso y su carbo va a los días que quedan con entrenamiento. La semana suma lo mismo.
5. El plato del día es una sugerencia ("Hoy tenés gimnasio pesado: te conviene un plato fuerte"); elegir otro no es un error.
6. Saltear una vez es ruido; saltear siempre lo corrige la Fase 2.
7. **Saltear varias en la misma semana tampoco recalcula los días que quedan.** El veredicto de cada día lo muestra con el gasto real, y la Fase 2 lo corrige. Con 3 sesiones salteadas, el déficit de esa semana sale ~170 kcal/día más chico.
8. **Un desvío de la comida no se compensa al día siguiente**, ni en calorías ni en carbos: lo absorbe la recalibración semanal.

### 8. Veredicto del día

1. **Durante el día, el medidor compara lo comido con la meta planificada**, en gris, y dice cuánto falta. Solo hay sugerencias.
2. **El día se cierra** con "Cerrar el día" o solo a las 00:00. Cargar la cena no lo cierra. Un día cerrado se puede reabrir, y el veredicto se recalcula.
3. **Al cerrar, el veredicto usa el gasto real:** el de las sesiones cumplidas, no el de las planificadas, con las fórmulas de la Fase 1. El balance de la semana usa el mismo gasto real. Funciona para los dos lados: un día puede bajar o subir de zona.
4. **Zonas.** Hay un solo verde, que es la meta, y el rojo está en los dos extremos. Amarillo y naranja son criterio de la app.

   **Bajar.** El déficit del día se pasa a % del peso por semana y se compara con el ritmo R:

   $$
   \text{Ritmo del día (\%/semana)} = \frac{\text{déficit} \times 7}{7.700 \times \text{peso}} \times 100 = \frac{\text{déficit}}{\text{peso} \times 11}
   $$

   | Zona | Rango |
   |---|---|
   | Rojo | Superávit, o más de 1 % por semana ([Helms](../fuentes/calculo-energetico.md#helms-2014)) |
   | Naranja | De 0 a R − 0,25, o de R + 0,25 a 1 |
   | Amarillo | De R − 0,25 a R − 0,1, o de R + 0,1 a R + 0,25 |
   | Verde | R ± 0,1 |

   Los tramos se recortan en 0 y en 1 %. Con R = 0,5 y 80 kg, el verde va de 350 a 530 kcal de déficit.

   **Ganar músculo** (contra el gasto del día): verde de +10 a +20 % ([Iraki](../fuentes/calculo-energetico.md#iraki-2019)); amarillo de +5 a +10 % o de +20 a +25 %; naranja de 0 a +5 % o de +25 a +35 %; rojo por debajo del gasto o más de +35 %.

   **Mantener:** verde ±5 % del gasto, amarillo ±5–10 %, naranja ±10–15 %, rojo más allá.
5. **El veredicto siempre dice la causa**, separando las dos que dan el mismo número: "Comiste 300 kcal más de lo planificado" o "Salteaste el gimnasio: gastaste ~400 kcal menos". El tono es de espejo: datos y causa, sin "¡bien hecho!" ni "fallaste". El color nunca va solo.
6. **La revisión se ve al día siguiente:** la primera vez que se abre la app aparece una tarjeta "Así cerró ayer" con el balance, que se puede descartar. Después queda en el historial.

### 9. Nutrición y la app de entrenamiento

A largo plazo hay dos apps propias: Nutrición (esta, que se llama **Diaita**, nombre provisorio) y una de entrenamiento (**Kratos**) que junta todas las disciplinas (gimnasio, running, caminata, pádel). Todavía no existe, pero la integración se diseña ya, con datos simulados.

```mermaid
flowchart LR
    E["App de entrenamiento"] -- "escribe el plan y las sesiones [Health Connect API]" --> HC["Health Connect"]
    E -- "RPE, descansos y series [JSON unido por clientRecordId]" --> N["Nutrición"]
    R["Reloj y balanza"] -- "sesiones, pasos y peso [app del fabricante]" --> HC
    HC -- "lee con permiso [Capacitor]" --> N
```

| Quién | Es dueño de | Hace |
|---|---|---|
| **App de entrenamiento** | El plan de la semana y las sesiones | Planifica, registra series, descansos y RPE, pregunta "¿cumpliste?" y propone recuperar una sesión salteada |
| **Nutrición** | La comida, el gasto y la meta | Lee el plan y las sesiones, calcula el MET y el PAL, reparte la meta según la carga y da el veredicto. Nunca mueve sesiones |
| **Health Connect** | El lugar común | Junta lo que escriben las dos apps, el reloj y la balanza |

1. **Lo planificado y lo cumplido se toman del modelo de Health Connect**, sin estados propios:

   | Estado | Cómo se reconoce |
   |---|---|
   | Planificada | `PlannedExerciseSessionRecord` sin `completedExerciseSessionId`, con fecha futura |
   | Cumplida | Tiene `completedExerciseSessionId`, que apunta a la sesión real |
   | Salteada | Sin sesión que la cumpla y con la fecha ya pasada |

2. **Lo que Health Connect no tiene** (RPE, descansos, series) viaja en un JSON propio unido a la sesión por `metadata.clientRecordId`. Nada en `notes`, que es texto que el usuario ve y otras apps pueden pisar.
3. **El contrato lleva hechos, no cálculos:** tipo, horario, duración, distancia, series, descansos, RPE. No se mandan el MET, el PAL ni el tipo de día: dos fuentes de verdad para el mismo número.
4. **Duplicados:** si el reloj y la app de entrenamiento registran la misma sesión (horarios superpuestos), gana la app de entrenamiento, que trae el RPE.
5. **"¿Cumpliste?" lo pregunta quien planificó.** Si el plan vino de la app de entrenamiento, pregunta ella; Nutrición lo pregunta solo para las tarjetas de su salvavidas.
6. **El salvavidas sigue en Nutrición:** sin la app de entrenamiento, el usuario arma su semana con tarjetas (punto 3.3), y Nutrición hace lo que haría la otra: preguntar si cumpliste y proponer recuperar una sesión.
7. **Hasta que haya Capacitor**, la integración se construye y se prueba con JSON de prueba con la forma exacta de los registros ([entrenamientos](https://developer.android.com/health-and-fitness/health-connect/experiences/workouts), [planes de entrenamiento](https://developer.android.com/health-and-fitness/health-connect/features/training-plans)).

## Alternativas descartadas

| Alternativa | Por qué no |
|---|---|
| Mifflin-St Jeor | Sub- o sobreestima la basal en deportistas ([O'Neill](../fuentes/calculo-energetico.md#oneill-2023)). Queda para una versión para quien no entrena ([Mifflin](../fuentes/calculo-energetico.md#mifflin-1990)) |
| Katch-McArdle | Pide el % de grasa, que casi nadie tiene medido |
| PAL 1,20 para oficina | Es el nivel de una persona en cama o en una silla ([Black](../fuentes/calculo-energetico.md#black-1996)): subestima el gasto un 15–20 % |
| MET − 1 en vez de MET − PAL base | Cuenta dos veces la parte cotidiana de los minutos de la actividad |
| × 0,72 fijo por compensación | El 28 % es un promedio y es mayor con más grasa, o sea menor en nuestro público. Sumado a un PAL bajo y a que el método ya se queda corto, castiga dos veces |
| MET corregido por la basal ([Byrne](../fuentes/calculo-energetico.md#byrne-2005)) | El error al estimar tiempos e intensidad es mayor que la corrección |
| Multiplicador fijo semanal | Ignora que las semanas cambian |
| Gimnasio solo por RPE en un rango continuo | Ignora la densidad: le da más gasto a la fuerza con pausas largas que a las superseries |
| EMA para calcular el ΔW | Necesita valor inicial y decidir qué hacer con los días sin pesaje. El retardo es parecido al de la regresión |
| Zona muerta de 50 kcal | Más chica que el ruido: cambiaría la meta por agua |
| Promedio 50/50 entre el TDEE vigente y el empírico | Hace lo mismo que la zona muerta; con las dos, un cambio real de 200 kcal quedaría frenado |
| Rellenar los días sin registrar con el promedio | La app creería que gastás menos y recortaría de más |
| Recorte extra de 100–150 kcal en la meseta | Sin fuente, y la Fase 2 ya lo hace: si la pérdida se frena, el TDEE empírico baja |
| Piso de 30 kcal/kg de masa magra | Pide el % de grasa, y el IOC 2023 ya no lo trata como un umbral fijo |
| Déficit fijo de −400 kcal | A 60 kg es mucho más agresivo que a 90 kg |
| Bloques de 8–12 semanas, máximo 16, más cortos si estás magro | Ningún número tiene fuente. [MATADOR](../fuentes/calculo-energetico.md#matador-2018) fue en hombres con obesidad, con 2 semanas de dieta y 2 de pausa; no prueba bloques de 8–12 |
| Consolidación obligatoria de 3–4 semanas | Sin fuente; el repunte de glucógeno se estabiliza mucho antes |
| Meta igual al gasto de cada día, o la misma meta todos los días | Saltos de 500 kcal entre días, o no acompaña al entrenamiento |
| Prorratear una sesión salteada entre los días que quedan | Precisión falsa dentro del ruido; si se saltea el sábado, todo el recorte cae el domingo |
| Ganar con gasto × 1,15 fijo | Con 3.000 kcal de gasto son +450 kcal/día, ~1,7 kg por mes: rápido para un natural, y sin duración ni llegada |
| Guardar el % de grasa del atajo | Nadie lo usa después (YAGNI) |
| Llegar a la meta con el pesaje del día | Una mañana con poca agua dispara el aviso y al día siguiente el peso vuelve a estar afuera |
| Pasar a mantenimiento solo, sin preguntar | El usuario puede querer seguir; la tarjeta le deja elegir |
| Pausar el ajuste 14 días al cambiar de objetivo | La recta igual lee el repunte de agua si los pesajes de esos días entran |
| Proteína configurable | Nadie lo pidió; un valor por objetivo, con su fuente |
| Compensar al día siguiente lo que se comió de más | Empuja a restringir y a compensar; la Fase 2 ya corrige la semana |
| Veredicto contra la meta planificada | Deja en verde un día con 400 kcal menos de gasto |
| Recalcular en vivo apenas se sabe que no entrenó | Juzga mientras come y lo empuja a compensar ese mismo día |
| Calorías del reloj para calcular | 10 a 40 % de error |
| Estados propios `planned`/`completed`/`skipped`, metadatos en `notes`, mandar el MET calculado | Repiten lo que Health Connect ya modela, son frágiles o crean dos fuentes de verdad |
| Pasar la semana entre apps por deep links (`web+nutriapp://`) | No se pudo confirmar que Chrome en Android soporte `registerProtocolHandler`, y una semana entera no entra cómoda en una URL |
| Que Nutrición decida a qué día se mueve una sesión salteada | Adivinaría: el plan es de quien entrena |
| Detectar caminatas con `ActivityRecognitionClient` o estimar la distancia por la zancada | Pide código nativo propio, o suma un supuesto que Health Connect ya resuelve |
| Cargar los pasos a mano sin Health Connect | Un número copiado a mano que no dice si fue caminata o movimiento suelto |

## Consecuencias

- El gasto refleja la semana real del usuario. Cualquier sesgo de la Fase 1 (MET, basal, compensación) termina corregido por el peso, siempre que los días queden bien ordenados entre sí.
- Se puede construir y probar toda la integración desde ya, con JSON de prueba, sin la app de entrenamiento ni Capacitor.
- **Negativa:** las primeras 2 a 3 semanas el total es una estimación con ±10–15 % de error.
- **Negativa:** Ten Haaf se validó en deportistas recreativos de 18 a 35 años. Fuera de ese rango, el ícono de info lo avisa.
- **Negativa:** con el 7.700, el TDEE y el déficit que se muestran quedan ~100–150 kcal/día altos en gente magra.
- **Negativa:** son **criterio de la app**, y el ícono de info lo dice:
  - los escalones del PAL base, que la [EFSA](../fuentes/calculo-energetico.md#efsa-2013) llama "indicación aproximada";
  - los cortes del gimnasio (3 min, 60 s, 1–5 y 6–15 reps, RPE 7);
  - los 15 min del bloque de caminata;
  - los pesos 0,92 / 1,00 / 1,08 y el tope de ±8 %;
  - la zona muerta, el tope semanal, el piso de 0,8 × basal y los datos mínimos;
  - los cortes de amarillo y naranja.
- **Negativa:** la ecuación del ACSM puede sobreestimar el costo de correr y no aplica por debajo de unos 8 km/h. Un trote más lento usa la tarjeta de caminata.
- **Negativa:** si la app del fabricante escribe los pasos en bloques largos (un total por hora), la cadencia queda promediada y una caminata puede no detectarse. Lo corrige la Fase 2.
- **Negativa:** una sesión mezclada (fuerza y después circuito) cae en un solo código.
- **Negativa:** un día puede cambiar de color después de cerrado, si llega tarde una sesión de Health Connect.
- **Negativa:** si el usuario comió como en un día fuerte y no entrenó, esa semana el déficit sale ~400 kcal más chico. El veredicto lo muestra.

## Pendiente

- Cómo se decide el tipo de cada día a partir de sus actividades (umbrales de PAL o de minutos).
- Las zonas del veredicto para ganar, medidas por ritmo como las de bajar. Las actuales (+10 a +20 % del gasto) no coinciden con 0,25–0,5 % por semana: con 3.000 kcal de gasto, 0,25 % a 80 kg es +7 %.
- Si la volumen tiene un aviso por duración, como el de 4 meses del déficit.
- Verificar en el Compendio los rangos de caminata y pilates (2,5–5,0) y los códigos de caminata por velocidad.
- Running por la tabla del Compendio en vez del ACSM, si el ACSM da valores altos.
- MET del pádel: no tiene entrada en el Compendio ni tipo en Health Connect.
- Qué pasa con una actividad de MET menor o igual al PAL base (yoga, movilidad): si el ΔPAL negativo se acepta o se corta en 0. Hoy no puede pasar (MET mínimo 3,5, PAL máximo 2,0); se decide, con sus tests, cuando llegue la primera actividad suave.
