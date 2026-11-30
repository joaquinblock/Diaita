# Fuentes del cálculo energético

Cada número que usa la app para el gasto energético, la meta diaria y el reporte sale de una de estas fuentes. Cada entrada dice **qué afirma** y **qué tomamos**; las decisiones viven en los ADR de `docs/adr/` y enlazan acá por el ancla de cada fuente. Lo que es criterio de la app y no sale de ninguna fuente se marca así en el ADR.

## Tasa metabólica basal

<a id="ten-haaf-2014"></a>
### Ten Haaf y Weijs (2014), ecuación para deportistas recreativos

- **Dice:** medida con calorimetría indirecta en 90 deportistas recreativos de 18 a 35 años. La versión por peso, en kJ/día: 49,940 × peso (kg) + 2459,053 × altura (m) − 34,014 × edad + 799,257 × sexo (hombre = 1, mujer = 0) + 122,502. La recomiendan para nutrición deportiva cuando no se puede medir la composición corporal.
- **Tomamos:** la fórmula pasada a kcal/día (÷ 4,184): 11,936 × peso + 587,728 × altura (m) − 8,129 × edad + 191,027 × sexo + 29,279. Es la basal de todos los usuarios en esta versión.
- **Links:** https://pmc.ncbi.nlm.nih.gov/articles/PMC4183531 · https://pubmed.ncbi.nlm.nih.gov/25275434/

<a id="oneill-2023"></a>
### O'Neill et al. (2023), revisión sistemática de ecuaciones en deportistas

- **Dice:** en 29 estudios y 1.430 deportistas, Mifflin-St Jeor sub- o sobreestimó el gasto en reposo; Ten Haaf (edad, peso y altura) fue la más precisa.
- **Tomamos:** la razón para usar Ten Haaf y no Mifflin.
- **Link:** https://pmc.ncbi.nlm.nih.gov/articles/PMC10286600/

<a id="mifflin-1990"></a>
### Mifflin-St Jeor (1990)

- **Dice:** BMR = 10 × peso (kg) + 6,25 × altura (cm) − 5 × edad + 5 (hombres) o − 161 (mujeres). Es el estándar clínico para población general.
- **Tomamos:** nada todavía. Queda para una versión que atienda a quien no entrena.

## Nivel de actividad física (PAL)

<a id="fao-2004"></a>
### FAO/OMS/UNU (2004), Human energy requirements

- **Dice:** el PAL es el gasto de 24 h dividido la basal, armado sumando el tiempo de cada actividad por su costo. Rangos: sedentario o liviano 1,40–1,69; activo 1,70–1,99; vigoroso 2,00–2,40. El día sedentario de ejemplo da 1,53. El PAL no se saca solo del trabajo, porque hay gente con trabajo liviano que entrena fuerte.
- **Tomamos:** el método de sumar actividades por tiempo y separar el trabajo del ejercicio.
- **Link:** https://www.fao.org/4/Y5686e/y5686e07.htm

<a id="black-1996"></a>
### Black et al. (1996), 574 mediciones con agua doblemente marcada

- **Dice** (tabla reproducida por las Recomendaciones Nórdicas 2023):

  | Estilo de vida | PAL |
  |---|---|
  | En cama o en silla | 1,1–1,2 |
  | Trabajo sentado sin moverse, poca actividad fuera del trabajo | 1,3–1,5 |
  | Trabajo sentado con algo de movimiento y algo de actividad fuera del trabajo | 1,6–1,7 |
  | Trabajo de pie y moviéndose (casa, comercio) | 1,8–1,9 |
  | Trabajo muy pesado o entrenamiento de competencia diario | 2,0–2,4 |

  El gasto humano medido no baja de unas 1,2 veces la basal.
- **Tomamos:** la parte baja de cada rango para el PAL base por trabajo, porque el ejercicio se suma aparte.
- **Links:** https://pubmed.ncbi.nlm.nih.gov/8641250/ · tabla en https://pmc.ncbi.nlm.nih.gov/articles/PMC10710868/

<a id="efsa-2013"></a>
### EFSA (2013), Dietary Reference Values for energy

- **Dice:** usa PAL 1,4 (sedentario), 1,6 (moderado), 1,8 (activo) y 2,0 (muy activo), y avisa que asignar un estilo de vida a un PAL es solo una indicación aproximada.
- **Tomamos:** confirma los escalones 1,4 / 1,6 / 1,8 / 2,0.
- **Link:** https://efsa.europa.eu/en/efsajournal/pub/3005

<a id="nasem-2023"></a>
### NASEM (2023), Dietary Reference Intakes for Energy

- **Dice:** rehízo las ecuaciones de requerimiento con datos de agua doblemente marcada. Las categorías de PAL salen de los cuartiles medidos: inactivo 1,0–1,53; poco activo 1,53–1,68; activo 1,68–1,85; muy activo 1,85–2,50. Elegir la categoría correcta es "quizás lo más difícil" de usar las ecuaciones.
- **Tomamos:** la razón para no fijar el gasto con un multiplicador por categoría ([ADR 0001](../adr/0001-gasto-energetico.md)).
- **Link:** https://nap.nationalacademies.org/read/26818/chapter/2

<a id="diario-7-dias-2008"></a>
### Validación de un diario de actividad de 7 días contra agua doblemente marcada (Annals of Human Biology, 2008)

- **Dice:** en 29 hombres jóvenes, el gasto calculado con un diario de actividades se correlacionó con el medido (r = 0,61), pero lo subestimó en 2,5 MJ/día (~600 kcal). Sirve para ordenar a las personas por actividad más que como número exacto. Otros estudios del método factorial dan errores muy distintos según la población.
- **Tomamos:** que el factorial sirve para arrancar y repartir entre días, y que el total lo tiene que corregir la tendencia del peso ([ADR 0001](../adr/0001-gasto-energetico.md)).
- **Link:** https://www.tandfonline.com/doi/full/10.1080/03014460802089825

<a id="careau-2021"></a>
### Careau et al. (2021), Energy compensation and adiposity in humans

- **Dice:** en 1.754 adultos medidos con agua doblemente marcada, el cuerpo compensa en promedio un 28 % del gasto extra de la actividad bajando la basal. La compensación varía mucho entre personas y es mayor con más grasa corporal.
- **Tomamos:** que sumar MET sin más sobreestima lo que el ejercicio agrega al día, y que no conviene un factor fijo sino calibrar por persona con el peso ([ADR 0001](../adr/0001-gasto-energetico.md)).
- **Link:** https://discovery.ucl.ac.uk/id/eprint/10137662/1/Wells_Energy%20compensation%20and%20adiposity%20in%20humans_VoR.pdf

## Costo de las actividades (MET)

<a id="compendio-2024"></a>
### Herrmann et al. (2024), Adult Compendium of Physical Activities

- **Dice:** 1.114 actividades con su MET medido o estimado, para adultos de 19 a 59 años. Sedentario 1,0–1,5 MET; liviano 1,6–2,9; moderado 3,0–5,9.
- **Tomamos:** los MET de las tarjetas que no son running. Gimnasio, verificado el 2026-11-28 en pacompendium.com: 02052 = 5,0; 02054 = 3,5; 02050 = 6,0; 02055 = 5,8; 02040 = 7,5; 02056 = 3,0; 02057 = 6,5 ([ADR 0001](../adr/0001-gasto-energetico.md)). Los rangos de caminata (2,5–5,0) y pilates (2,5–5,0) del documento de Gemini siguen **por verificar**. El Compendio no tiene una entrada de pádel.
- **Links:** https://pubmed.ncbi.nlm.nih.gov/38242596/ · tabla: https://pacompendium.com/wp-content/uploads/2024/01/2024-adult-compendium_1_2024.pdf

<a id="acsm-ecuaciones"></a>
### ACSM, ecuaciones metabólicas

- **Dice:** al correr, VO₂ (ml/kg/min) = 0,2 × velocidad (m/min) + 0,9 × velocidad × pendiente + 3,5. 1 MET = 3,5 ml/kg/min. Vale a más de 8 km/h (o desde 4,8 km/h si de verdad se trota). Un estudio encontró que sobreestima el costo de correr.
- **Tomamos:** el MET de running a partir del ritmo, en llano.
- **Link:** https://www.depts.ttu.edu/ksm/_documents/grad/acsm_comps/6a_Formulas_for_Met_Calucations-Table_7.3.pdf

<a id="tudor-locke-2019"></a>
### Tudor-Locke et al. (2019), CADENCE-Adults

- **Dice:** en adultos de 21 a 40 años, caminar a ≥ 100 pasos/min corresponde a intensidad moderada (~3 MET) y a ≥ 130 pasos/min, a vigorosa (~6 MET) (Int J Behav Nutr Phys Act 16:8).
- **Tomamos:** el umbral de 100 pasos/min para reconocer una caminata en los pasos de Health Connect, y 3 o 6 MET cuando no hay distancia ([ADR 0001](../adr/0001-gasto-energetico.md)).
- **Links:** https://pubmed.ncbi.nlm.nih.gov/30654810/ · https://doi.org/10.1186/s12966-019-0769-6

<a id="byrne-2005"></a>
### Byrne et al. (2005), "Metabolic equivalent: one size does not fit all"

- **Dice:** el MET de 3,5 ml/kg/min sobreestima el reposo real un 35 % en promedio; recomienda corregir con la basal de cada persona.
- **Tomamos:** nada todavía. Al multiplicar el PAL por la basal propia, el error se achica en parte. La corrección completa queda descartada para esta versión.
- **Link:** https://pubmed.ncbi.nlm.nih.gov/15831804/

## Comida según el entrenamiento

<a id="impey-2018"></a>
### Impey et al. (2018), Fuel for the Work Required

- **Dice:** el carbo se ajusta día a día y comida a comida según la sesión que viene, en lugar de restringirlo por períodos largos.
- **Tomamos:** que la meta diaria cambie según el tipo de día, moviendo sobre todo el carbo.
- **Link:** https://pmc.ncbi.nlm.nih.gov/articles/PMC5889771

<a id="acsm-2016"></a>
### ACSM, AND y DC (2016), posición sobre nutrición y rendimiento

- **Dice:** carbo diario según la carga: liviano 3–5 g/kg; moderado, cerca de 1 h por día, 5–7 g/kg; alto, 1–3 h, 6–10 g/kg; muy alto, más de 4–5 h, 8–12 g/kg. Se periodiza según la demanda de cada día.
- **Tomamos:** que el carbo siga la carga del día. Los gramos exactos llegan con la V4.
- **Link:** https://pmc.ncbi.nlm.nih.gov/articles/PMC6950062/table/nutrients-11-03017-t002

<a id="stellingwerff-2019"></a>
### Stellingwerff et al. (2019), marco de nutrición periodizada

- **Dice:** la energía consumida tiene que variar entre días, semanas y fases del entrenamiento.
- **Tomamos:** usar dos números a la vez: el promedio de la semana para la meta de peso y el valor de cada día para la comida.
- **Link:** https://acuresearchbank.acu.edu.au/download/d00e67ca0cd0f4b810d4281e95b54d3d48342b8014ce58cc5f486b9f1a5d8fa0/1025392/OA_Stellingwerff_2019_A_framework_for_periodized_nutrition_for.pdf

<a id="burke-2017"></a>
### Burke, van Loon y Hawley (2017), recarga de glucógeno

- **Dice:** de 0 a 4 h después de entrenar conviene carbo pronto (≈1 g/kg); de 4 a 24 h importa el total del día, ajustado a la demanda de la sesión siguiente. Recargar del todo después de un esfuerzo extremo lleva 20–24 h.
- **Tomamos:** el día de descanso que va antes de un día fuerte se trata como moderado, porque el carbo de esa noche recarga para el día siguiente.
- **Link:** https://researchonline.ljmu.ac.uk/id/eprint/7753/1/Post-exercise%20glycogen%20depletion%20-%20JAP.pdf

## Reparto de la proteína entre comidas

<a id="mamerow-2014"></a>
### Mamerow et al. (2014), reparto parejo vs. desparejo

- **Dice:** con la misma proteína total, repartirla pareja en 3 comidas (~30 g cada una) dio una síntesis de proteína muscular de 24 h un ~25 % mayor que concentrarla en la cena (10 g / 15 g / 65 g).
- **Tomamos:** repartir la proteína en partes iguales entre las comidas.
- **Link:** https://pubmed.ncbi.nlm.nih.gov/24477298/

<a id="areta-2013"></a>
### Areta et al. (2013), frecuencia y tamaño de las tomas

- **Dice:** después de entrenar, 4 tomas de 20 g cada 3 h aumentaron más la síntesis muscular que 2 de 40 g o que 8 de 10 g.
- **Tomamos:** que conviene repartir la proteína en varias tomas medianas y no en pocas grandes ni en muchas chicas.
- **Link:** https://pubmed.ncbi.nlm.nih.gov/23459753/

<a id="schoenfeld-aragon-2018"></a>
### Schoenfeld y Aragon (2018), cuánta proteína por comida

- **Dice:** para aprovechar 1,6–2,2 g/kg por día, comer ≥ 0,4 g/kg por comida en ≥ 4 comidas.
- **Tomamos:** 4 comidas por día por defecto, y 1,8 g/kg de proteína al mantener o ganar ([ADR 0001](../adr/0001-gasto-energetico.md)).
- **Link:** https://pubmed.ncbi.nlm.nih.gov/29497353/

<a id="trommelen-2023"></a>
### Trommelen et al. (2023), 100 g de proteína en una toma

- **Dice:** después de entrenar, 100 g de proteína mantuvieron elevada la síntesis muscular por más de 12 h y no se desperdiciaron. No hay un tope de ~30 g por comida.
- **Tomamos:** no marcar como error una comida que se pasa de su parte de proteína.
- **Link:** https://pubmed.ncbi.nlm.nih.gov/38118410/

<a id="res-2012"></a>
### Res et al. (2012), proteína antes de dormir

- **Dice:** 40 g de caseína antes de dormir, en una noche después de entrenar, aumentaron la síntesis muscular nocturna un ~22 %.
- **Tomamos:** nada todavía. Queda pendiente sugerir que la cuarta comida sea antes de dormir.
- **Link:** https://pubmed.ncbi.nlm.nih.gov/22330017/

## Objetivos de peso

<a id="helms-2014"></a>
### Helms, Aragon y Fitschen (2014), preparación de culturistas naturales

- **Dice:** bajar entre 0,5 y 1 % del peso por semana para conservar el músculo.
- **Dice además:** la preparación de culturistas dura "tradicionalmente 2 a 4 meses", y cuanto más magro está el competidor, mayor es el riesgo de perder masa magra.
- **Dice también:** en déficit, 2,3–3,1 g de proteína por kg de **masa magra**.
- **Tomamos:** el rango del ritmo R (0,25 a 1 % por semana, por defecto 0,5), el límite rojo del déficit en 1 % por semana, el aviso pasados 4 meses, la aclaración de que cuanto más magro, más lento, y los 2,0 g/kg de peso de proteína al bajar, que con 15–20 % de grasa caen en ese rango ([ADR 0001](../adr/0001-gasto-energetico.md)).
- **Link:** https://pmc.ncbi.nlm.nih.gov/articles/PMC4033492

<a id="icecap-2021"></a>
### Peos et al. (2021), ensayo ICECAP

- **Dice:** 61 adultos que entrenan fuerza (la mitad mujeres), 12 semanas de déficit moderado, continuo o con una semana de pausa en mantenimiento cada tres. Perdieron la misma grasa y conservaron la misma masa magra; las pausas solo bajaron el hambre y la irritabilidad.
- **Tomamos:** la pausa como opcional, para el hambre y el ánimo, y las 12 semanas como duración observada, no como límite ([ADR 0001](../adr/0001-gasto-energetico.md)).
- **Link:** https://pmc.ncbi.nlm.nih.gov/articles/PMC7906362

<a id="matador-2018"></a>
### Byrne et al. (2018), estudio MATADOR

- **Dice:** en hombres **con obesidad**, 16 semanas de dieta en bloques de 2 semanas de restricción y 2 de mantenimiento perdieron más grasa (12,3 vs. 8,0 kg) que la dieta continua.
- **Tomamos:** nada. Se cita para aclarar que no respalda bloques de 8–12 semanas ni dice nada sobre gente que entrena.
- **Link:** https://pmc.ncbi.nlm.nih.gov/articles/PMC5803575

<a id="oms-imc"></a>
### OMS, clasificación del IMC

- **Dice:** un IMC menor a 18,5 es bajo peso.
- **Tomamos:** el aviso cuando el peso objetivo queda por debajo de ese IMC ([ADR 0001](../adr/0001-gasto-energetico.md)).
- **Link:** https://www.who.int/data/gho/data/themes/topics/topic-details/GHO/body-mass-index

<a id="iraki-2019"></a>
### Iraki et al. (2019), nutrición de culturistas fuera de temporada

- **Dice:** superávit de 10–20 % sobre el mantenimiento, para subir 0,25–0,5 % del peso por semana; los avanzados, más conservadores. Más superávit suma sobre todo grasa.
- **Tomamos:** el ritmo R para ganar (0,25 a 0,5 % por semana, por defecto 0,25) y, por ahora, la zona verde del superávit ([ADR 0001](../adr/0001-gasto-energetico.md)).
- **Link:** https://pmc.ncbi.nlm.nih.gov/articles/PMC6680710

<a id="kcal-por-kg"></a>
### Wishnofsky (1958), Caloric equivalents of gained or lost weight

- **Dice:** 3.500 kcal por libra de peso perdido, unas 7.700 kcal por kilo (AJCN 6(5):542–546).
- **Tomamos:** la constante del TDEE empírico y de la conversión del ritmo a kcal: déficit = peso × R × 11, con 11 = 7.700 ÷ 7 ÷ 100 ([ADR 0001](../adr/0001-gasto-energetico.md)).

<a id="hall-2008"></a>
### Hall (2008), What is the required energy deficit per unit weight loss?

- **Dice:** la regla de 7.700 kcal/kg se ajusta a personas con más de 30 kg de grasa y **sobreestima** la energía por kilo en gente con menos grasa, porque se pierde también masa magra. Con 20 kg de grasa inicial da ≈ 24,7 MJ/kg ≈ 5.900 kcal/kg.
- **Tomamos:** que el 7.700 infla ~100–150 kcal/día el TDEE y el déficit que se muestran en gente magra. El ritmo no se ve afectado, porque la meta usa la misma constante ([ADR 0001](../adr/0001-gasto-energetico.md)).
- **Links:** https://pmc.ncbi.nlm.nih.gov/articles/PMC2376744 · https://pubmed.ncbi.nlm.nih.gov/17848938/

<a id="hackers-diet"></a>
### Walker, The Hacker's Diet

- **Dice:** suaviza el peso diario con una media móvil exponencial de α = 0,1 (equivale a N ≈ 19).
- **Tomamos:** la EMA de N = 20 para dibujar la tendencia del peso. El cálculo usa regresión lineal ([ADR 0001](../adr/0001-gasto-energetico.md)).
- **Link:** https://fourmilab.ch/hackdiet/www/subsection1_4_1_0_8.html

<a id="olsson-saltin-1970"></a>
### Olsson y Saltin (1970), agua corporal y glucógeno muscular

- **Dice:** cada gramo de glucógeno se guarda con unos 3 g de agua (Acta Physiologica Scandinavica 80:11–18).
- **Tomamos:** el aviso de que el peso sube al volver a mantenimiento por glucógeno y agua, no por grasa. El rango de 0,5–1,5 kg es criterio de la app ([ADR 0001](../adr/0001-gasto-energetico.md)).

## Densidad de los alimentos para los recipientes

<a id="densidades"></a>
### Tablas de peso por taza (King Arthur, Quaker, Anna Olson)

- **Dicen:** harina 120–125 g por taza; avena arrollada 80–100 g; coco rallado sin azúcar 53 g; azúcar 200 g. Las tablas difieren entre sí un 10–20 %.
- **Tomamos:** gramos por litro = g por taza ÷ 236,6 × 1000 (harina ≈ 510–530, avena ≈ 340–420, coco ≈ 225, azúcar ≈ 845), solo como estimación inicial.
- **Links:** https://www.kingarthurbaking.com/learn/ingredient-weight-chart · https://quakeroats.com/cooking-and-recipes/baking-101/welcome-to-baking-101/measuring-and-conversions · https://annaolson.ca/baking-conversions/

<a id="ocu-cucharadas"></a>
### OCU, medidas para cocinar

- **Dice:** azúcar, 12 g en una cucharada sopera rasa y 25 g en una colmada.
- **Tomamos:** que una cuchara colmada de un sólido suelto lleva bastante más que una rasa, hasta el doble. El factor exacto está por definir.
- **Link:** https://www.ocu.org/alimentacion/comer-bien/noticias/medidas-para-cocinar
