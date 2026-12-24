# Modelo de datos: calculador de calorías

Un **plato** es un conjunto de medidas con nombre: una comida, una bebida o las dos juntas. El **registro** anota qué comiste, qué día y en qué momento. Hay 9 tablas de comida, y el porqué de cada decisión está en el [ADR 0003](docs/adr/0003-alimentos-y-medidas.md).

Cada dato vive en un solo lugar: los nutrientes están únicamente en `alimento` (por 100 g o 100 ml). El resto guarda cantidades, y las calorías se **calculan** en vistas.

## Diagrama

```mermaid
erDiagram
    ALIMENTO ||--o{ MEDIDA : "se mide con"
    RECIPIENTE |o--o{ MEDIDA : "se llena con"
    ALIMENTO ||--o{ RANGO_TAMANO : "tiene tallas"
    PLATO ||--o{ PLATO_MOMENTO : "se come en"
    PLATO ||--o{ PLATO_MEDIDA : "lleva"
    MEDIDA ||--o{ PLATO_MEDIDA : "se usa en"
    PLATO |o--o{ REGISTRO : "se anota como"
    REGISTRO ||--o{ REGISTRO_MEDIDA : "detalla"
    MEDIDA ||--o{ REGISTRO_MEDIDA : "se comió"

    ALIMENTO {
        int id_alimento PK
        string slug UK
        string nombre
        enum categoria "huevo | fruta | carbo | pan | pan_sandwich | queso | untable | leche | endulzante | grasa | acompanante | bebida | verdura | carne | legumbre"
        decimal cantidad_referencia "100"
        string unidad_base "g | ml"
        decimal calorias_kcal "por cantidad_referencia"
        decimal proteinas_g
        decimal grasas_g
        decimal carbohidratos_disponibles_g
        decimal azucares_g "vacío = PENDIENTE"
        decimal fibra_g
        string fuente
        string fuente_ref
    }
    RECIPIENTE {
        int id_recipiente PK
        string slug UK
        string nombre "Taza sapito, Cuchara sopera..."
        decimal capacidad_ml "medida con agua, al ras"
    }
    MEDIDA {
        int id_medida PK
        string slug UK
        int id_alimento FK
        int id_recipiente FK "opcional: no lo tienen huevo ni fruta"
        string nombre "Vaso, Taza sapito..."
        decimal cantidad "en la unidad_base del alimento"
        decimal factor_comestible "1 si ya es neto"
        boolean verificada
    }
    RANGO_TAMANO {
        int id_rango_tamano PK
        int id_alimento FK
        string nombre "Grande (N° 2)"
        decimal peso_min_g "opcional"
        decimal peso_max_g "opcional"
        string fuente
    }
    PLATO {
        int id_plato PK
        string slug UK
        string nombre "Panqueque con banana"
        string nota "opcional"
    }
    PLATO_MOMENTO {
        int id_plato PK,FK
        enum momento PK
    }
    PLATO_MEDIDA {
        int id_plato PK,FK
        int id_medida PK,FK
        decimal cantidad "0.5, 2, 4..."
    }
    REGISTRO {
        int id_registro PK
        date fecha
        enum momento "desayuno | media_manana | almuerzo | merienda | cena | snack | pre_entreno | post_entreno"
        int id_plato FK "opcional"
    }
    REGISTRO_MEDIDA {
        int id_registro PK,FK
        int id_medida PK,FK
        decimal cantidad "lo que se comió esa vez"
    }
```

## Tablas

| Tabla | Qué es | Ejemplo |
|---|---|---|
| `alimento` | Valores nutricionales de referencia por 100 g o 100 ml. | Leche Protein: 42 kcal / 100 ml |
| `recipiente` | Una taza, un vaso o una cuchara tuya, con su capacidad medida con agua. | Taza sapito = 300 ml |
| `medida` | Una forma concreta de medir un alimento, con su factor comestible. | Taza sapito de avena = 100 g; huevo grande = 80 g × 0,88 |
| `rango_tamano` | Las tallas de lo que se mide por unidad. | Huevo grande (N° 2): de 54 a 62 g |
| `plato` | Un conjunto de medidas con nombre: comida, bebida o las dos juntas. | Panqueque con banana |
| `plato_medida` | Qué medidas lleva cada plato y cuántas. | Panqueque con banana = huevo grande × 2 + clara grande × 2 + banana × 1 |
| `plato_momento` | En qué momentos se come cada plato, uno o varios. | Panqueque con banana → desayuno y merienda |
| `registro` | Algo que comiste: fecha, momento y, si lo tiene, su plato. | 25/11/2026, desayuno, panqueque con banana |
| `registro_medida` | Cuánto comiste esa vez. | Lo del panqueque + taza grande de leche × 1 |

## Relaciones

- **Alimento → Medida (1 a N).** Un alimento tiene varias medidas (vaso, taza grande) y cada medida es de un solo alimento.
- **Recipiente → Medida (1 a N, opcional).** Un mismo recipiente tiene una medida por cada alimento que le ponés: la taza sapito con avena pesa 100 g y con leche son 300 ml. El huevo y la fruta no usan recipiente.
- **Alimento → Rango de tamaño (1 a N).** Solo lo tiene lo que se mide por unidad, como el huevo o la fruta.
- **Plato ↔ Medida (N a N)** con `plato_medida`, porque un plato lleva varias medidas y una medida aparece en muchos platos. La `cantidad` es propia de ese plato: media taza de arroz en uno, una entera en otro.
- **Plato → Momento (1 a N)** con `plato_momento`: el mismo plato puede ser desayuno y merienda.
- **Plato → Registro (1 a N, opcional).** El mismo plato se puede registrar muchos días. Lo que se come suelto, como un alfajor, no tiene plato.
- **Registro ↔ Medida (N a N)** con `registro_medida`: lo que se comió esa vez, copiado del plato al anotarlo.
- **Claves:** `plato_medida`, `plato_momento` y `registro_medida` usan clave compuesta. Las demás tablas usan `id_<tabla>`, y las FK se llaman igual que la clave a la que apuntan.

**Al borrar:**

| Se borra | Qué pasa |
|---|---|
| Un alimento o un recipiente con medidas | No se puede |
| Una medida que está en un plato o en un registro | No se puede |
| Un plato | Se borran sus medidas y momentos. Sus registros quedan, sin plato y con sus cantidades |
| Un registro | Se borran sus medidas |

## Cómo se calculan las calorías

```mermaid
flowchart LR
    A["alimento<br/>kcal c/100"] --> M["medida<br/>cantidad × factor_comestible"]
    M --> VM["v_medida_nutricion<br/>lo que aporta una medida"]
    VM --> PM["plato_medida<br/>× cantidad"]
    PM --> VP["v_plato_nutricion<br/>suma del plato"]
    VM --> RM["registro_medida<br/>× cantidad"]
    RM --> VR["v_registro_nutricion<br/>suma del registro"]
    VR --> VD["v_dia_nutricion<br/>suma de los registros de la fecha"]
```

```
peso_neto  = medida.cantidad × medida.factor_comestible × cantidad (la del plato o la del registro)
nutriente  = alimento.nutriente × peso_neto / alimento.cantidad_referencia
plato      = suma de sus medidas
registro   = suma de sus medidas
día        = suma de los registros de esa fecha
```

El día sale de lo que se comió (`registro_medida`), nunca del plato: así, cambiar un plato no cambia los días pasados.

Ejemplo de desayuno: panqueque con banana (347,6 kcal) + taza grande de mariposa con leche (370 ml → 42 × 370 / 100 = 155,4 kcal) = **503,0 kcal**.

`vista_plato_calculado.csv` es el resultado esperado de `v_plato_nutricion` y sirve para comprobar el cálculo. No es una tabla.

## Reglas

- **Alimento es todo lo que se puede medir y tiene nutrientes**, también una bebida o un envasado. Que lleve plato depende de cómo se comió, no del alimento.
- **El plato es simbólico: representa cuánto comiste, no la vajilla.** Si repetís, cambia la cantidad en el registro y el plato queda igual:
  - Plato "chuleta + ½ taza de arroz" y repetiste → en `registro_medida`, chuleta × 2 y taza de arroz × 1.
  - Tomaste dos vasos de leche → vaso de leche × 2.
- **Cada registro tiene un solo momento**, y un día puede tener varios registros del mismo, por ejemplo dos snacks.
- **Todo se pesa crudo, salvo las legumbres, que se pesan de lata y escurridas.** Los valores de `alimento` corresponden a ese estado (carne cruda, papa cruda, lentejas de lata).
- **`carbohidratos_disponibles_g` es el total menos la fibra.** En USDA es el nutriente 205 menos el 291.
- **La capacidad de un recipiente se mide con agua, una sola vez y siempre al mismo nivel (al ras).** Ponés el recipiente vacío en la balanza, apretás tara y lo llenás: con agua, cada gramo es un ml.
- **Con un líquido no hay que pesar:** la medida toma los ml de la capacidad del recipiente (la app los copia en `medida.cantidad`). La leche es un poco más densa que el agua (≈ 1,03 g por ml), así que pesarla da unos gramos de más.
- **Un sólido se pesa una vez por alimento,** porque cada uno se acomoda distinto: la misma taza lleva 100 g de avena y otra cantidad de harina.
- **La unidad sale del alimento.** `medida` no tiene columna `unidad`: su `cantidad` está en la `unidad_base` del alimento (g o ml).
- **El factor comestible va en la medida.** Indica qué parte de lo que pesás se come: el 0,58 de "clara de huevo grande con cáscara" o el 0,64 de "banana con cáscara". Si la medida ya es neta, vale 1.
- **Un nutriente vacío significa PENDIENTE, no 0.** Ojo: `SUM` en SQL ignora los nulos, así que el total con un nutriente pendiente es un mínimo. Ejemplo: los azúcares del panqueque con banana no incluyen los de la clara.
- **Para cantidades libres, usá una medida "por gramo".** `banana-pelada-1g` permite poner "150 g de banana" en un plato (`cantidad = 150`).

## Proporciones del plato según el entrenamiento (base para V4)

> **La app es orientativa y no reemplaza a una nutricionista deportiva.** Los valores de esta sección son referencias generales; una profesional los ajusta a cada persona y a sus análisis. La app tiene que mostrar este aviso (ver "Pendiente de definir").

### Objetivo: definición con rendimiento

Bajar grasa **sin perder músculo** y **sin quedarse sin energía** para correr y entrenar. Se apoya en tres pilares:

| Pilar | Referencia | Por qué |
|---|---|---|
| Proteína | **1,6 a 2,2 g por kilo de peso al día**, repartida en 3 o 4 comidas de 30 a 40 g | Es lo que más protege el músculo en déficit |
| Carbohidratos | **3 a 5 g por kilo los días de entrenamiento** | Con menos, se nota en las piernas y en el rendimiento |
| Déficit | **300 a 500 kcal por día**, para bajar alrededor de 0,5 % del peso por semana | Un déficit más grande hace perder músculo aunque se coma mucha proteína |

### Referencias de plato

- **Plato saludable de Harvard** (población general): ½ verdura, ¼ proteína y ¼ cereal integral.
- **Athlete's Plate** del Comité Olímpico y Paralímpico de EE. UU. con la Universidad de Colorado (UCCS): el plato **cambia según cuánto entrenás ese día**. La proteína se mantiene en alrededor de ¼ y lo que se mueve es el carbo:

| Día | Verdura | Proteína | Carbo |
|---|---|---|---|
| Descanso o entrenamiento suave (y para bajar de peso) | ½ | ¼ | ¼ |
| Entrenamiento moderado | ⅓ | ¼ | ⅓ a 40 % |
| Entrenamiento fuerte o fondo largo | ¼ | ¼ | ½ |

### Plato propuesto para la app

Adapta el Athlete's Plate a la definición: un poco más de proteína y menos carbo los días sin entrenamiento.

| Día | Verdura | Proteína | Carbo |
|---|---|---|---|
| Descanso | 50 % | 35 % | 15 % |
| Entrenamiento o carrera | 40 % | 30 % | 30 % |
| Fondo largo o doble turno | 30 % | 25 % | 45 % |

- **En el prototipo de la V3** se elige primero el tipo de día con la tabla del **Athlete's Plate** (no con esta). Están habilitados los tres: "Descanso o entrenamiento suave" (`mockup/plato/`), "Entrenamiento moderado" (`mockup/plato/moderado/`, verdura arriba y carbo abajo a la derecha) y "Entrenamiento fuerte o fondo largo" (`mockup/plato/fuerte/`). Cada uno tiene sus fotos de carbo y verdura, y la proteína se comparte. El moderado tiene menos opciones: ensalada, zanahoria y repollo, y no tiene ensalada de papa. Las capas se sacan con `herramientas/capas.py ENTRADA SALIDA` (Python con Pillow, NumPy y SciPy).
- El carbo extra va en la comida **anterior o posterior** al entrenamiento.
- **El porcentaje es superficie del plato, no calorías.** Un cuarto de plato de arroz cocido (unos 150 g) tiene unas 200 kcal y 40 g de carbos; medio plato de lechuga, unas 15 kcal. Por eso la foto en capas solo sirve para ver la comida: lo que dice si el plato cumple es el **anillo de la V4**, que compara **gramos de proteína y de carbo** contra la meta.
- **La meta es diaria.** El desayuno y la merienda (panqueque, tostadas) ya suman proteína y carbo, así que el plato principal completa lo que falta del día.
- Para pasar los porcentajes a gramos hacen falta el peso y el tipo de día; los dos llegan en la V4 con el perfil y el registro.

## Metas diarias según el objetivo (base para V4 y V5)

### Qué depende de qué

| Macronutriente | Depende de | Cambia día a día |
|---|---|---|
| **Proteína** | El **objetivo** (definición o ganar músculo) y el peso | No: es la misma aunque no entrenes, porque el músculo también se repara en el descanso |
| **Carbohidratos** | **Lo que vas a entrenar ese día** ("fuel for the work required": comer carbos según la exigencia de la sesión) | Sí: es la palanca que se mueve |
| **Grasas** | Un mínimo para la salud (hormonas y vitaminas liposolubles) | Poco: completan las calorías que quedan |

### Cómo se calcula el día

1. **Proteína** = g/kg del objetivo × peso.
2. **Grasa** = el mínimo del objetivo.
3. **Carbos** = g/kg según el tipo de día (el mismo que se elige antes de armar el plato).
4. Las calorías totales salen del gasto energético (V5) más el déficit o el superávit. Si no cierran, se ajustan primero los carbos de los días de descanso.

### Definición (déficit): bajar grasa sin perder músculo

| | Referencia | Ejemplo: 80 kg, 1,77 m |
|---|---|---|
| Calorías | Déficit chico: 300 a 500 kcal/día, para bajar ≈ 0,5 % del peso por semana | ≈ 0,4 kg por semana |
| Proteína | **1,8 a 2,2 g/kg** (ISSN: 1,4 a 2,0 en general, y más en déficit; en personas entrenadas y magras puede hacer falta 2,3 a 3,1 g/kg de masa magra) | **≈ 145 a 175 g** |
| Grasas | 15 a 30 % de las calorías (Helms y otros, 2014); en la práctica, no bajar de ≈ 0,5 g/kg | ≥ 40 g |
| Carbos, descanso | 2 a 3 g/kg (por debajo del rango "liviano" del ACSM: acá está el déficit) | 160 a 240 g |
| Carbos, moderado | 3 a 5 g/kg (parte baja del rango) | 240 a 400 g |
| Carbos, fuerte o fondo largo | 5 a 7 g/kg | 400 a 560 g |

En déficit, la proteína alta (hasta 2,2 g/kg) **sí conviene**: es lo que más protege el músculo. Lo que se recorta son los carbos de los días sin entrenamiento, no los de los días fuertes.

### Ganar músculo (superávit): sumar músculo con poca grasa

| | Referencia | Ejemplo: 80 kg, 1,77 m |
|---|---|---|
| Calorías | Superávit chico: ≈ 10 a 20 % sobre el mantenimiento, para subir 0,25 a 0,5 % del peso por semana (Iraki y otros, 2019) | 0,2 a 0,4 kg por semana |
| Proteína | **1,6 a 2,2 g/kg** (Iraki y otros, 2019). El metaanálisis de Morton y otros (2018) no encontró más ganancia de músculo por encima de **≈ 1,6 g/kg** | **≈ 130 a 175 g** (con 130 alcanza) |
| Grasas | 20 a 35 % de las calorías (posición ACSM); por debajo del 20 % no mejora el rendimiento | Según las calorías del día |
| Carbos, liviano o descanso | 3 a 5 g/kg (ACSM) | 240 a 400 g |
| Carbos, moderado (≈ 1 h por día) | 5 a 7 g/kg (ACSM) | 400 a 560 g |
| Carbos, fuerte (1 a 3 h por día) | 6 a 10 g/kg (ACSM) | 480 a 800 g |

Con superávit, comer 2,2 g/kg de proteína no hace daño, pero **tampoco suma**: lo que pasa de ≈ 1,6 g/kg son calorías que rinden más como carbos para entrenar.

### Resumen

- **La proteína se mantiene alta siempre**, pero el "alto" depende del objetivo: ≈ 2,2 g/kg en definición y ≈ 1,6 g/kg alcanza para ganar músculo.
- **Lo que se ajusta son los carbos**, según el tipo de día.
- **Las grasas tienen un piso** y completan el resto.
- Estos rangos son orientativos y no reemplazan a una nutricionista deportiva.

### Fuentes

- Jäger y otros (2017). [International Society of Sports Nutrition Position Stand: protein and exercise](https://jissn.biomedcentral.com/articles/10.1186/s12970-017-0177-8). *JISSN* 14:20. Proteína de 1,4 a 2,0 g/kg y de 2,3 a 3,1 g/kg en déficit. El 2,3 a 3,1 figura en el texto completo; solo se confirmó en un repositorio.
- Morton y otros (2018). [A systematic review, meta-analysis and meta-regression of the effect of protein supplementation on resistance training-induced gains in muscle mass and strength](https://pmc.ncbi.nlm.nih.gov/articles/PMC5867436/). *BJSM*. Meseta en ≈ 1,62 g/kg.
- Helms, Aragon y Fitschen (2014). [Evidence-based recommendations for natural bodybuilding contest preparation: nutrition and supplementation](https://pmc.ncbi.nlm.nih.gov/articles/PMC4033492). *JISSN* 11:20. Grasas del 15 al 30 % en definición.
- Iraki y otros (2019). [Nutrition Recommendations for Bodybuilders in the Off-Season: A Narrative Review](https://pmc.ncbi.nlm.nih.gov/articles/PMC6680710). *Sports* 7(7):154. Superávit de ≈ 15 %, proteína de 1,6 a 2,2 g/kg y ganancia de 0,25 a 0,5 % por semana. El piso de grasa de 0,5 g/kg viene de un resumen secundario y queda por confirmar en el texto completo.
- Thomas, Erdman y Burke (2016). [Nutrition and Athletic Performance](https://pubmed.ncbi.nlm.nih.gov/26917108/), posición conjunta del ACSM, la Academy of Nutrition and Dietetics y Dietitians of Canada. *Med Sci Sports Exerc* 48(3):543-568. Carbos de 3 a 5, 5 a 7, 6 a 10 y 8 a 12 g/kg según la carga. Los rangos se confirmaron en una [tabla que los cita](https://pmc.ncbi.nlm.nih.gov/articles/PMC6950062/table/nutrients-11-03017-t002). La grasa del 20 al 35 % se confirmó en la versión anterior de la misma posición (2009).
- Impey y otros (2018). [Fuel for the Work Required: A Theoretical Framework for Carbohydrate Periodization and the Glycogen Threshold Hypothesis](https://pubmed.ncbi.nlm.nih.gov/29453741/). *Sports Med*. Carbos según la sesión del día.
- NSCA. [Carbohydrate Periodization, Part 1: Fueling Exercise](https://nsca.com/education/articles/ptq/carbohydrate-periodizationpart-1-fueling-exercise).

## Funcionalidades futuras (versión a definir)

### Entre comidas

Lo que se come fuera de las cuatro comidas: media mañana, a la tarde o a la noche. Se llama **"Entre comidas"** y tiene sus propias categorías: **fruta, golosinas, masitas, facturas**, etc. Es la evolución de los "snacks" de la V2. Cada cosa se anota con su foto, igual que los platos.

### Reporte para la nutricionista

La app sirve también como **registro para llevarle a la nutricionista**. Con un botón **"Generar reporte"** se arma una página lista para mostrar o guardar como PDF, con el día completo:

- **Tabla del día:** desayuno, almuerzo, merienda, cena y entre comidas, con kcal, proteína, carbos y grasas de cada uno y el total.
- **Fotos** de cada plato y de lo que se comió entre comidas.
- **Qué faltó y qué hubo de más:** comidas salteadas (por ejemplo, "no hubo merienda"), entre comidas y metas no cumplidas.
- El tipo de día (descanso, moderado o fuerte) y el objetivo, para que la profesional entienda el contexto.

El objetivo es que el usuario no tenga que acordarse de nada y que la profesional vea todo junto de un vistazo. Necesita el registro por día de la V4.

## Pendiente de definir

- Para cargar un almuerzo como arroz + zanahoria + chuleta + Coca faltan esos alimentos, con sus valores y su fuente, y sus medidas.
- **Aviso de que la app es orientativa:** mostrar en algún lugar visible (inicio, perfil o primera apertura) que los cálculos son orientativos y no reemplazan a una nutricionista deportiva.
- **Tipo de día en el registro (V4):** descanso, entrenamiento o fondo largo, para elegir qué plato de referencia aplicar.
- Combinaciones de plato para los días de descanso (las pasa el usuario).
