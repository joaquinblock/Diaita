# UI del MVP: decisiones

El contrato visual es el mockup, [`mockup/index.html`](mockup/index.html). Este documento resume lo que muestra cada pantalla y por qué. Las decisiones de funcionalidad, arquitectura y fórmulas están en [`docs/adr/`](docs/adr/).

## Contexto

- **Una sola persona** usa la app. No hay login ni cuentas.
- **Celular primero.** Botones grandes de `[−] [+]`, una columna, áreas táctiles de 44 × 44 px como mínimo (Fitts).
- **Calorías aproximadas.** Pesás una vez, guardás la medida y desde ahí no volvés a pesar.
- **Un solo trabajo por pantalla y un solo botón principal** ([ADR 0004](docs/adr/0004-organizacion-de-la-app.md)).

## Primer uso y estilo

- **Primer uso:** Platos aparece vacío, con "+ Armar uno nuevo" en cada grupo. Las secciones del armador aparecen vacías y cada una tiene "+ Cargar medida", así que cargás solo lo que vas usando. No hay asistente inicial.
- **Fondo blanco cálido** (`#F8F5F0`), tarjetas blancas con borde fino y acentos tostados (`#9C5418`). El crema marcado cansaba la vista.
- **Semáforo con colores vivos:** verde `#59BD5B`, amarillo `#FFC50C`, naranja `#FF8A1F` y rojo `#F93D2B`. Solo para el veredicto de un día cerrado y sus zonas ([ADR 0001](docs/adr/0001-gasto-energetico.md)). El verde y el amarillo no llegan a 3:1 sobre blanco: **nunca van como color de texto**, solo de fondo con texto oscuro encima o en gráficos. El color nunca va solo: siempre con texto y marca (✓, ↑, ↓). El daltonismo se revisa más adelante.
- **Macros:** celeste `#5ABCF7` para las barras del día. En la ficha del plato, proteína celeste, carbos naranja suave `#E8A25C` y grasas violeta `#9B7BD8`.
- **Íconos de [Lucide](https://lucide.dev)** (licencia ISC; en la app, `lucide-react`).

## Alcance del MVP

| Entra | Queda para después |
|---|---|
| **Diario**: la semana, el medidor y anotar lo que comiste | Inicio con métricas (grasa visceral, kcal bajadas) y el reporte para la nutricionista |
| **Gasto energético, Fase 1** ([ADR 0001](docs/adr/0001-gasto-energetico.md)): basal, trabajo, actividades y semana | Fase 2 del gasto: recalibración con el peso |
| **Comida › Platos**: armar, guardar y editar platos | |
| **Comida › Medidas**: tus recipientes y medidas | **Buscar alimento en USDA** cuando no está en la tabla local |

## Después del MVP: buscar en USDA

`alimento` es una **copia local** de lo poco que consumís, que casi siempre es lo mismo cada semana. La API de USDA tiene miles de alimentos, pero solo se trae lo que usás.

- Si al cargar una medida el alimento no está, se busca en USDA (en inglés), elegís el resultado y lo completás con nombre en español y categoría. Se guarda en `alimento` con `fuente_ref = FDC <id>`.
- El cálculo usa siempre la copia local; la API solo se consulta para importar.
- La clave de la API no puede quedar en el navegador: hace falta un backend que haga de intermediario.
- Los productos de marca argentina (La Serenísima, Quaker, premezclas, harinas) no están en USDA y se cargan desde el rótulo.

## Navegación

- **Barra de abajo, siempre visible: Diario · Comida · Gasto.** La app abre en Diario. Tocar la pestaña en la que estás vuelve al principio de esa sección, como en iOS. Inicio se suma como primera pestaña cuando haya métricas.
- **Perfil:** ícono redondo arriba a la derecha.
- **Sin modales ni paneles desde abajo en el celular** ([ADR 0004](docs/adr/0004-organizacion-de-la-app.md)). Cada pantalla interna entra encima de la anterior y arriba a la izquierda lleva **"‹ Pantalla anterior"** con su nombre ("‹ Diario", "‹ Panqueque"), sin miga de pan. Debajo, el título grande.
- **Avisos y decisiones:** lo que se puede deshacer no pregunta y trae **Deshacer**; las sugerencias que piden decidir son una tarjeta en línea en el Diario, arriba del medidor, con un botón por camino. La tabla completa está en el [ADR 0004](docs/adr/0004-organizacion-de-la-app.md), punto 4.
- **Comida** tiene un control segmentado `Platos | Medidas`: una sola cápsula con el segmento activo en blanco, para que se lea como cambio de vista y no como filtro.
- **Las medidas se cargan desde dos lugares**, que guardan en la misma tabla `medida`: Comida › Medidas, sin filtro, y "+ Cargar medida" en cada sección del armador, **filtrado por la categoría de esa sección** (en la Fruta del panqueque solo aparecen banana y manzana). Al guardar, la medida nueva aparece en la sección sin salir del plato.

## Diario

```
 Diario                              (👤)
 L    M     X     J    [V]   S     D
 23   24    25    26    27   28    29
 —  3.039 2.140 1.930 1.704 2.100 2.600
      ●     ●     ●     ○
 ┌──────────────────────────────────────┐
 │ 1.704      ╱ ' ' ' ' ╲       —       │
 │ Consumidas   L   ╲        Quemadas   │
 │               596                    │
 │            Restantes                 │
 │ Carbohidratos  Proteínas   Grasas    │
 │ ▬▬▬▬▬▬░░      ▬▬▬▬▬▬▬░    ▬▬▬▬░░░    │
 │ 220 / 280 g   109 / 140 g  40 / 70 g │
 │          [ Cerrar el día ]           │
 └──────────────────────────────────────┘
 ┌──────────────────────────────────────┐
 │ (☕)  Desayuno                   (+)  │
 │      595 / 575 kcal                  │
 │ ──────────────────────────────────── │
 │ [foto] Panqueque banana avena  ✏️ 🗑  │
 │        ≈ 439 kcal · 24 g de proteína │
 └──────────────────────────────────────┘
```

### La semana

- **Lunes a domingo**, en siete columnas: letra, número y kcal del día **en gris**. Los días que vienen muestran su meta en gris claro.
- **Un puntito debajo de cada día:** del color de la zona si el día está cerrado, hueco si es hoy y nada si es futuro. Informa sin teñir la semana.
- El día elegido se marca con borde y fondo (forma, no solo color). Tocar un día pasado muestra debajo su medidor y su reporte.

### El medidor de nafta

- **Medidor y no anillo:** el anillo llega al 100 % y se queda lleno, y 2.300 y 3.000 kcal se ven igual. En el medidor la aguja pasa la meta y entra en la zona roja, y para la app pasarse es tan malo como quedarse corto (ADR 0001).
- **Dial chico en semicírculo**, con marcas cada 10 % de la meta (más largas al 0, 50 y 100 %), **sin V** y con la **L** sobre la marca de la meta, más larga y oscura. La escala sigue hasta 1,3 × la meta. **Aguja gris oscuro** (`#4A443F`) con una animación corta, salvo con "reducir movimiento".
- **Del anillo se toma lo que funciona:** a la izquierda **Consumidas**, a la derecha **Quemadas** ("—" hasta que exista Gasto) y debajo de la aguja **el número grande de Restantes**, o "De más" si te pasaste.
- **Día abierto: arco gris claro.** Al cerrarlo se pintan las zonas y aparece el veredicto en una cápsula del color de la zona ("↑ Te pasaste 439 kcal").
- **Tres barras celestes:** Carbohidratos, Proteínas y Grasas, con "consumido / meta g".
- **"Cerrar el día"** como botón secundario, con "Si no lo cerrás, se cierra solo a las 00:00". Un día cerrado tiene **"Reabrir el día"**.

### Las comidas

- **Una tarjeta por comida** (desayuno, media mañana, almuerzo, merienda, cena), blanca con borde fino. Ícono de Lucide dentro de un **círculo que se llena** con lo comido contra lo que le toca a esa comida: `Coffee` el desayuno, `Apple` la media mañana, `Salad` el almuerzo, `Cookie` la merienda y `Soup` la cena. Después, `Apple` para colación o snack y `Dumbbell` para pre y post entreno.
- Debajo del nombre, "595 / 575 kcal", **"Todavía sin anotar"** o **"Salteado"**. La próxima sin anotar lleva la etiqueta **"Sigue"** (Von Restorff, Zeigarnik).
- **Un solo ícono por tarjeta:** **+** con el día abierto, que lleva a Agregar; **›** con el día cerrado, que despliega ahí mismo lo que comiste. Nada de flecha y + juntos, ni + y − para abrir y cerrar: en apps de comida el + es "agregar" y el − se lee como "quitar" (Jakob, Nielsen 5).
- **Hoy, lo que comiste va listado y abierto** en la tarjeta, con la foto o el dibujo del plato (el mismo de Platos) y **kcal y proteína** ("≈ 439 kcal · 24 g de proteína"). El resto de los macros está en la ficha (Miller, Nielsen 8).
- **Acciones a la vista en cada cosa que comiste hoy:**
  - `BookmarkPlus` **Guardar como plato**, solo si no está en Platos.
  - `Pencil` **Corregir la cantidad**: abre la calculadora con lo anotado y el botón "Actualizar".
  - `Trash2` **Quitar**, sin confirmación: el aviso trae **Deshacer** durante 4 segundos (Nielsen 3).
- **Un día pasado** muestra el medidor, **"Por qué"** ("Lo que más sumó fue la cena: Pizza, 3 porciones, 1.400 kcal") y las tarjetas con ›.

### Agregar a una comida

```
 ‹ Diario
 Agregar a la media mañana
 196 / 230 kcal

 Mis platos
 ▌[🍌] Banana mediana      (−)  2  (+)
  [🍎] Manzana                     (+)

 [ 🖩 Calcular lo que comí ]
```

- **"Mis platos"**, una sola lista con los platos del grupo de esa comida, con los que más anotás primero (Pareto).
- **Sin anotar, solo +. Anotado, − cantidad +**, como el carrito de una app de delivery: el número dice cuántos llevás y la fila queda resaltada. El − quita el último de ese plato en esa comida. La fila no anota al tocarla entera, para no sumar sin querer al buscar el −.
- Al sumar, aviso con **Deshacer**. Las kcal del subtítulo se actualizan con cada toque.
- **No repite la lista de lo que comiste:** quitar y corregir viven en el Diario.
- Abajo, **"Calcular lo que comí"** (ícono `Calculator`), que lleva a "¿Qué comiste?" y a la calculadora.

## Calculadora (armador)

La misma pantalla para todo, con **un solo botón principal según de dónde venís** (ADR 0004):

| Entrás desde | Título | Botón |
|---|---|---|
| Diario › Agregar › Calcular lo que comí | "¿Qué comiste?" → la plantilla | **Comí esto** |
| Diario › ✏️ en algo que comiste | el plato | **Actualizar** |
| Comida › + Armar uno nuevo o Editar | "¿Qué vas a armar?" → la plantilla | **Guardar** |

El panqueque es una **plantilla fija con secciones por categoría**. Cada sección muestra **tus medidas** de esa categoría. En todas podés elegir 0, 1 o varias.

```
HUEVO
  Huevo XL entero (78 g)  [−] 1 [+]
  Clara XL                [−] 0 [+]
FRUTA
  Banana grande           [−] 1 [+]
CARBO
  Avena · taza pera       [−] ½ [+]
────────────────────────────
≈ 439 kcal · 24 g de proteína · ver macros   [ Comí esto ]
```

- **Ninguna sección es obligatoria.** Alcanza con tener al menos una medida en más de 0.
- **El contador avanza según el alimento:** el huevo de a 1, la fruta de a ½ y los recipientes (tazas, cucharas) de a ¼.
- **El panqueque tiene una sección Aceite** (categoría `grasa`), con cuchara sopera (13,6 g, según USDA) y cuchara mediana (9 g, aproximada como dos cucharitas).
- **Sin medidas en una categoría:** la sección dice "No cargaste medidas de fruta" y tiene "+ Cargar medida".
- **El total va fijo encima de la barra de abajo**, con kcal y proteínas. Al tocarlo se despliegan grasas, carbos, azúcares y fibra.
- **"Comí esto"** anota lo calculado como plato temporal. Si es igual a un plato de Platos, toma su nombre y su foto; si no, lleva un nombre automático ("Omelette 1 huevo") y el 🔖 para guardarlo.
- **Al guardar,** la app propone un nombre editable armado con lo que elegiste ("Panqueque banana avena"). Si estabas editando un plato, pregunta "Actualizar 'Panqueque banana avena'" o "Guardar como nuevo".

## Comida › Platos

- **Grilla de fotos en dos columnas**, como un recetario, en tres grupos: **Desayuno y merienda**, **Almuerzo y cena** y **Snacks**. Cada grupo tiene "+ Armar uno nuevo". La forma distinta separa "qué preparo" de la lista rápida para anotar (Gestalt: similitud).
- **La ficha del plato vive solo acá** y tiene un único botón: **Editar**. No anota.

```
 [        foto del plato        ]
 Panqueque banana avena
 [Desayuno y merienda]
 ┌──────────────────────────────┐
 │             439              │
 │             kcal             │
 │ ███████▓▓▓▓▓▓▓▓▓▓▓▓░░░░░░░░░ │
 │  24,1 g     46,0 g    17,0 g │
 │ ● Proteína  ● Carbos  ● Grasas│
 │   22 %       42 %      35 %  │
 │  Fibra 7,3 g · Azúcares 14,4 g│
 └──────────────────────────────┘
 Lo que lleva (3)
 Banana            ≈ 98 kcal   1
 Avena · taza pera ≈ 140 kcal  ½
 Huevo entero      ≈ 201 kcal  2
 [            Editar            ]
```

- **Las kcal son el único número grande** (Von Restorff).
- **Una barra partida** muestra el reparto de las kcal entre proteína, carbos y grasas (4, 4 y 9 kcal por gramo), con gramos y porcentaje debajo y un punto de color al lado de cada nombre.
- Fibra y azúcares van en una línea chica, como secundarios.
- **Sin "puntaje de salud":** no tiene fuente ([ADR 0004](docs/adr/0004-organizacion-de-la-app.md)).
- Si a un plato le falta un dato (por ejemplo, el cacao de la chocolatada), el total muestra "≥ 84".

## Comida › Medidas

- **Una tabla universal de recipientes**, la tabla de la base dibujada en la pantalla: ícono → nombre (con el tipo debajo) → agua (ml) → una columna por alimento (Avena, Azúcar, Aceite, Dulce de leche, Miel, Mermelada) con los gramos, "≈ 114 g", deducidos por densidad ([ADR 0003](docs/adr/0003-alimentos-y-medidas.md)). La primera columna queda fija y el resto se desliza.
- **Chips de filtro:** Todos · Tazas y vasos · Cucharas · Medidores.
- **Tocar una fila** abre "Editar recipiente": nombre; tipo con íconos (Taza, Jarro, Vaso, Bowl, Medidor, Cuchara); si es cuchara, los cuatro tipos del ADR 0003 con su capacidad; si no, "Agua al ras (ml)". "+ Nuevo recipiente" abre la misma pantalla.
- Debajo, la tabla **"Por unidad"**: alimento, medida y peso (huevo extra grande 80 g con cáscara, banana mediana 172 g).

### Cargar una medida

Hay dos tipos de medida, según el alimento.

**Por unidad** (huevo, banana, manzana): pesás una pieza y la app la clasifica según los rangos que trae cargados.

```
Nueva medida · Huevo
  Peso con cáscara: [78] g
  → Es un huevo XL (rango 75–85 g)
  [ Guardar ]
```

- Para calcular, se usa **tu peso real** (78 g). El rango solo pone la etiqueta.
- Los rangos están en `rango_tamano.csv`, siempre en **peso de balanza** (con cáscara):
  - **Huevo:** clasificación de SENASA (Chico, Mediano, Grande, Extra grande).
  - **Banana y manzana:** pesos típicos de USDA. USDA los da sin cáscara ni centro; para pasarlos a peso de balanza se divide por el factor comestible. El corte entre dos tamaños está en el medio de sus pesos típicos.
- **Con hueso o cáscara:** un interruptor "¿Lo pesaste con hueso?" (o "con cáscara") aplica el factor del alimento y muestra cuánto queda para comer: chuleta de cerdo 0,72; chuleta de vaca 0,78; huevo 0,88; banana 0,64.
- **Borrar una medida que se usa en un plato:** la app no te deja y te dice en qué platos está. Ningún plato queda roto.
- **Puede haber varias medidas del mismo tamaño.** Se muestran con el peso: "Extra grande · 80 g" y "Extra grande · 70 g".
- **Las variedades usan los rangos de su alimento base.** Red Delicious, Granny Smith y Gala usan los de la manzana; la banana muy madura, los de la banana. Cada variedad tiene sus propias kcal.
- **Huevo deriva clara y yema solas:** al cargar "Huevo XL" aparecen Huevo XL entero, Clara XL y Yema XL (factores 0,88, 0,58 y 0,30).

**Por recipiente** (avena, harina, premezcla, miel, aceite, leche): elegís uno de **tus recipientes** (taza sapito, vaso, cuchara sopera…). Acá no hay rangos.

- **Sólido:** pesás el recipiente lleno de ese alimento una vez, con tara.
- **Líquido:** no pesás nada. La medida toma los ml de la capacidad del recipiente.
- Si el recipiente es nuevo, lo creás ahí mismo: nombre y capacidad, que se mide con agua al ras.

## Impacto en el modelo (a confirmar)

- `alimento.categoria`: huevo | fruta | carbo | grasa | acompanante | bebida_desayuno_merienda | bebida_almuerzo_cena | verdura | carne | legumbre. Las bebidas se separan por momento del día para pedir todas las de cada comida. **Ya está cargada.** La papa y la batata van en carbo.
- Tabla nueva `rango_tamano` (alimento_id, nombre, peso_min_g, peso_max_g), que trae la app para los alimentos por unidad. Ya está cargada.
- `alimento.factor_comestible` + `alimento.descarte` (hueso, cáscara, centro): son el valor por defecto que aplica el interruptor. `medida.factor_comestible` guarda el valor aplicado (1 si la pesaste sin descarte), para que la medida no cambie si después se corrige el alimento.
- `medida.rango_tamano_id`: opcional, solo en las medidas por unidad.
- `alimento.rangos_de_alimento_id`: opcional; indica de qué alimento toma los rangos (las variedades de manzana apuntan a la manzana).
- `plato.plantilla`: indica a qué plantilla pertenece el plato (`panqueque`, `tostadas`, `omelette`, `bebida`, `snack`), para agruparlo en Platos.

## Platos de almuerzo y cena con imagen

El mockup ya arma el plato en capas: un PNG sin fondo por alimento, ubicado en su lugar del plato (proteína a la izquierda, carbo abajo a la derecha, verdura arriba a la derecha), con el tamaño de cada zona según el tipo de día. Así son unas 23 imágenes en lugar de cientos de combinaciones. Referencia de estilo: `C:\Users\joaqu\Downloads\bife-enselada.jpg`.

A decidir cuando lo implementemos:

- **Combinación sin imagen:** qué se muestra cuando falta la foto de un alimento (por ejemplo, el plato vacío con los nombres).
- **¿La imagen cambia con la cantidad?** Por ejemplo, 2 chuletas en lugar de 1.
- **Las kcal** se suman cuando se carguen esos alimentos y se defina si el arroz y los fideos se pesan crudos o cocidos.

## Pendientes

- **Cuánto de la meta del día le toca a cada comida** (el círculo de cada tarjeta). El mockup usa un reparto de ejemplo (25 / 10 / 30 / 15 / 20 %) que no sale de una fuente.
- **Ofrecer guardar** una combinación que se anotó dos o tres veces.
- **Daltonismo** con los colores vivos.

## Datos que faltan

- Capacidad de la taza pera (llenarla con agua al ras y pesarla). Queda para más adelante.
- Rangos de tamaño de huevo, banana y manzana, con su fuente.
- Alimentos nuevos con valores y fuente: harina, premezcla, miel y frutos secos.
