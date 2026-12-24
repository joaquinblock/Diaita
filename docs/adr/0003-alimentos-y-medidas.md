# ADR 0003: Alimentos y medidas: recipientes medidos con agua, catálogo de envasados y proteína repartida

- **Estado:** aceptada
- **Fecha:** 2026-11-29

## Resumen

El usuario no pesa nada: elige un recipiente y un alimento, y la app deduce los gramos con la capacidad y la densidad. Los envasados se reconocen por código de barras desde un catálogo propio, armado con Jumbo y Open Food Facts y revisado a mano. La proteína del día se reparte en partes iguales entre las comidas.

## Decisión

### 1. Recipientes con capacidad conocida y gramos por densidad

Pesar cada combinación de recipiente y alimento cansa y no hace falta: toda la app es aproximada, y hasta los vasos medidores que se venden lo son.

1. **El usuario no carga gramos por alimento.** Gramos = capacidad (ml) × densidad (g/ml) ([densidades](../fuentes/calculo-energetico.md#densidades)). Ejemplo: en la taza de perita entran 300 ml de agua, y de avena se calculan unos 100 g.
2. **Cómo se conoce la capacidad:**

   | Recipiente | Capacidad |
   |---|---|
   | Taza, jarro, vaso, bowl | **Obligatorio** cargar cuánta agua le entra al ras |
   | Medidor (el scoop de Tang) | Obligatorio cargar el agua: no hay un estándar |
   | Cuchara | No se carga agua: se elige el tipo por su ícono |

3. **Tipos de cuchara** (criterio de la app):

   | Tipo | Capacidad | Cómo reconocerla |
   |---|---|---|
   | Sopera grande | 15 ml | La más grande del cajón, de unos 5 cm de ancho (Essen) |
   | Sopera estándar | 12,5 ml | La de sopa de todos los días, de unos 4 cm (Tramontina) |
   | Postre | 10 ml | Un poco más chica, la del postre o el yogur |
   | Té | 5 ml | La chiquita del café o el té |

4. **Líquidos y pastas van al ras; sólidos sueltos en cuchara, colmados.** La OCU da para el azúcar 12 g en una sopera rasa y 25 g en una colmada ([OCU](../fuentes/calculo-energetico.md#ocu-cucharadas)).
5. **Crudo y cocido son alimentos distintos**, cada uno con su densidad.
6. **Ninguna medida dice "estimado" o "verificado".** Un único ícono de info aclara que varían un 10–20 %.
7. Cada recipiente tiene **nombre libre** ("Taza de perita") y un **ícono** del set de la app: taza chica, mediana y grande, jarro, vaso, bowl, las cuatro cucharas y el medidor.
8. **Lo que se mide por unidad** (huevo, banana) lleva alimento, talla y peso.

### 2. Catálogo de envasados por código de barras

Al escanear un envasado, la app tiene que dar su nombre, su foto y su tabla nutricional sin red ([ADR 0002](0002-plataforma.md)). Open Food Facts (OFF) es abierto, pero desparejo en Argentina. Las cadenas con VTEX exponen su catálogo; se probaron el 2026-11-28:

| Cadena | API pública | Tabla nutricional |
|---|---|---|
| Jumbo (Cencosud) | Sí | Estructurada, en 19 de 20 galletitas; ordena por más vendidos |
| Carrefour | Sí | No trae; sirve para EAN y foto |
| Vea | Sí | Sin medir (también es Cencosud) |
| Día | No (404) | — |

1. **La clave es el EAN.** Cada presentación es un producto. Quedan afuera los códigos que empiezan con `2` (peso variable, los pone cada local).
2. **Qué entra:** los más vendidos de Jumbo (`O=OrderByTopSaleDESC`) por categoría, con un cupo por categoría (`herramientas/envasados/cuotas.py`): ~300 cotidianos (lácteos, quesos, fiambres, panes, cereales, conservas), ~140 ocasionales (café, galletitas, gaseosas, alfajores, golosinas) y lo fitness buscado por texto. Meta: 300 a 450 productos.
3. **Validación:**
   - Se cruza Jumbo con OFF por EAN en kcal, proteínas, carbohidratos y grasas cada 100 g o 100 ml. Coinciden si la diferencia no pasa el 10 % (mínimo 10 kcal y 1 g, más el redondeo de la porción).
   - Jumbo carga en `*_value` a veces el valor cada 100 g y a veces el de la porción, sin distinguirlo (de 257 que coincidieron, 132 y 125). Cada tabla se prueba con las dos lecturas y queda la que coincide con OFF.
   - Lo que Jumbo deja vacío se completa con OFF; se comparan solo los valores cargados (las kcal y al menos uno más).
   - Si no coinciden, manda la **foto del rótulo** (de Jumbo, o de OFF cuando Jumbo publica solo el frente: 287 de 474). OFF es la que más se equivoca (valores de la porción como si fueran de 100 g, kJ como kcal). El rótulo leído se guarda en `datos/rotulos.json`.
   - Sin rótulo, el script propone una lectura para revisar: la más cercana a OFF si OFF cierra con 4·P + 4·C + 9·G, y si no, la más cercana a la mediana de su categoría.
4. **Ningún producto entra sin aprobación manual**, en una página que muestra los dos valores y las fotos.
5. **Momentos de consumo** (desayuno, almuerzo, cena, merienda, snack), con un valor por categoría que se ajusta en la revisión.
6. **Cantidad de referencia según cómo se come:** lo que se come entero (un pote, una rebanada, un alfajor, una cucharada de untable) va por porción del rótulo; lo que se toma, cada 100 ml; el resto, cada 100 g (`cantidad_referencia` + `base_referencia` de `alimento.csv`).
7. **Dos fotos:** `img_portada` e `img_rotulo`.
8. **La fuente queda registrada** en cada producto (OFF, Jumbo o rótulo, con su link) para el ícono de info ([ADR 0004](0004-organizacion-de-la-app.md)).

### 3. Proteína repartida en partes iguales

Con la misma proteína total, repartirla pareja rinde más para el músculo que concentrarla en la cena ([Mamerow](../fuentes/calculo-energetico.md#mamerow-2014), [Areta](../fuentes/calculo-energetico.md#areta-2013)).

$$
\text{Proteína de cada comida} = \frac{\text{proteína del día}}{\text{comidas por día}}
$$

1. **4 comidas por día por defecto** ([Schoenfeld y Aragon](../fuentes/calculo-energetico.md#schoenfeld-aragon-2018)); se cambia a 3 en "editar".
2. **Se muestran gramos redondeados, no porcentajes.** Con 176 g por día: ~44 g por comida con 4 comidas y ~59 g con 3.
3. **Pasarse de la parte de una comida no es un error:** una toma grande no se desperdicia ([Trommelen](../fuentes/calculo-energetico.md#trommelen-2023)).

### 4. Alimento, plato y registro

1. **Alimento es todo lo que se puede medir y tiene nutrientes**, también una bebida o un envasado. Lleva **una sola categoría**, que dice qué es. Las bebidas van en `bebida`, sin el momento del día.
2. **El plato es un conjunto de medidas con nombre** (`plato_medida`): una comida, una bebida o las dos juntas. Lleva uno o varios momentos (`plato_momento`). No guarda metas ni si es para un día de entrenamiento: eso es del día.
3. **El registro es lo que se comió:** fecha, momento y, opcionalmente, el plato. Sus cantidades van en `registro_medida`, copiadas del plato al anotarlo. Editar el plato no cambia el historial, y borrarlo tampoco: el registro queda sin plato, con sus cantidades. Un día puede tener varios registros del mismo momento, por ejemplo dos snacks.
4. **Que algo lleve plato depende de cómo se comió, no del alimento:** la banana va en el panqueque o sola.
5. **Hay ocho momentos:** desayuno, media mañana, almuerzo, merienda, cena, snack, pre entreno y post entreno. Los tres últimos no tienen un lugar fijo en el día. Cada comida lleva uno solo: si el almuerzo es lo que se come antes de entrenar, sigue siendo almuerzo.

| Lo que se comió | Plato | `registro_medida` |
|---|---|---|
| Panqueque, y la leche sumada en el momento | Panqueque con banana | huevo × 2, clara × 2, banana × 1, taza de leche × 1 |
| Alfajor | — | alfajor × 1 |

## Alternativas descartadas

| Alternativa | Por qué no |
|---|---|
| Tabla `comida` (un plato + un vaso) | Obliga a tener un plato, y cambiar una cantidad pide otro plato |
| Tabla `bebida` | Repite una `medida`: el vaso es una medida más del plato o del registro |
| Tabla de combos, o platos dentro de platos | Un plato ya guarda la combinación. El costo: editar el panqueque no cambia el combo que lo copia |
| Columna `tipo` en `plato` (plato, bebida, combo) | Nadie la usa todavía: el momento y el nombre alcanzan para encontrarlo |
| Varias categorías por alimento (`alimento_categoria`) | Ningún alimento necesita dos hoy. Se puede sumar después |
| Categoría "ultraprocesado" | Dice cuánto se procesó, no qué es: la Coca es una bebida y un ultraprocesado |
| Cargar los gramos de cada alimento en cada recipiente | Mucho trabajo, y la precisión que gana no cambia el resultado |
| Marcar las medidas como "estimadas" hasta pesarlas | Todo es aproximado: la marca no informa e invita a pesar todo |
| Medir las cucharas con agua | Incómodo; el tipo alcanza |
| Foto del recipiente | Pesa más y no ayuda a reconocerlo más que el nombre |
| Solo OFF | Muchos productos argentinos no están o están incompletos |
| Solo Jumbo | Tiene errores de carga que sin otra fuente no se detectan |
| Carrefour como fuente nutricional | No publica la tabla |
| Elegir los productos a mano o por encuestas | No hay un ranking público por EAN; Kantar y Scentia hablan de marcas |
| Poca proteína en el desayuno y mucha en la cena | Con el mismo total, ~25 % menos síntesis muscular en 24 h ([Mamerow](../fuentes/calculo-energetico.md#mamerow-2014)) |
| Porcentajes de proteína en pantalla | Obligan a hacer la cuenta para saber qué comer |

## Consecuencias

- Con cargar una vez el agua de una taza, ya hay medidas para todos los alimentos con densidad.
- El escaneo funciona sin red para los productos más comprados.
- **Negativa:** las tablas de densidad difieren un 10–20 % y el resultado depende de cómo se llene. En el aceite pesa más (9 kcal/g); su ícono de info lo aclara.
- **Negativa:** las fotos y datos de Jumbo son de terceros. Si la app se publica, las fotos tienen que salir de OFF (CC-BY-SA) o ser propias.
- **Negativa:** el ranking de Jumbo está sesgado hacia sus clientes (AMBA, nivel medio-alto).
- **Negativa:** los productos cambian de receta: hay que volver a correr el script y revisar diferencias.
- **Negativa:** que las partes de proteína sean exactamente iguales es **criterio de la app**; la evidencia dice que parejo es mejor, no un porcentaje exacto.

## Pendiente

- Completar las densidades de todos los alimentos, crudos y cocidos, y fijar el factor de colmada.
- Qué pasa al escanear un EAN que no está en el catálogo (OFF en línea o carga a mano).
- Si la cuarta comida se sugiere antes de dormir, con proteína lenta ([Res](../fuentes/calculo-energetico.md#res-2012)).
