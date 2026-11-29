# Prompt para v0

Copiá desde la línea de abajo hasta el final.

---

Diseñá una app **mobile-first** (frame de 390 px de ancho) en **React + TypeScript + Tailwind**, con datos de ejemplo en memoria y sin backend. Todo el texto de la interfaz va en **español rioplatense con voseo** ("Anotá", "Te pasaste", "Cargá tu perfil").

## Qué es la app

Un **contador de calorías y un calculador de gasto energético** que van de la mano. Está pensada primero para **gente que entrena** (hombres y mujeres de cualquier edad), así que tiene que verse linda, amable y fácil para todos, no como una planilla. La idea de fondo: **pesás una vez, guardás la medida y nunca más volvés a pesar**. El uso diario es anotar lo de siempre en un toque.

## La paleta la decidís vos, con estas reglas

- Elegí una paleta propia, viva y amable. **Nada de fondos saturados**: el fondo tiene que poder mirarse horas sin cansar la vista.
- **Semáforo fijo** (solo para el veredicto de un día cerrado y sus zonas): verde `#59BD5B`, amarillo `#FFC50C`, naranja `#FF8A1F`, rojo `#F93D2B`. El amarillo y el verde **nunca van como color de texto** sobre fondo claro: van de fondo con texto oscuro encima, o en gráficos.
- **Barras de macros** en celeste `#5ABCF7`.
- El color de la marca **no puede ser verde ni rojo**, para no confundirse con el semáforo.
- Texto con contraste WCAG AA (4,5:1). Áreas táctiles de **44 × 44 px como mínimo**.

## Principios de UX (Kahneman, Nielsen, Fitts, Hick, Miller)

- Mantener al usuario en el **Sistema 1** de Kahneman: que nada lo obligue a detenerse a interpretar.
- **Una sola cosa destacada por sección** (efecto Von Restorff). Si todo resalta, nada resalta.
- Patrones que el usuario ya conoce de iOS y Android (ley de Jakob). **Sin modales ni paneles desde abajo en el celular**: todo es una pantalla nueva.
- La acción principal grande y al alcance del pulgar (Fitts). Pocas opciones a la vez (Hick, Miller 7 ± 2).
- El color **nunca va solo**: siempre con texto y una marca (✓ ↑ ↓).
- Cada número científico (meta, zonas, densidades) lleva un **ícono de info chico** que al tocarlo despliega la fuente ahí mismo (Nielsen 10: ayuda en contexto).

## Navegación

- **Barra de abajo con tres pestañas, siempre visible** (también en pantallas internas): **Inicio · Comida · Gasto**. Tocar la pestaña en la que estás vuelve al principio de esa sección.
- **Perfil**: ícono redondo arriba a la derecha.
- **Pantallas internas**: arriba a la izquierda, **"‹ Pantalla anterior"** con el nombre de adonde volvés ("‹ Hoy", "‹ Panqueque"). Debajo, un **título grande** y, si hace falta, un subtítulo de contexto ("Para el desayuno"). Sin miga de pan.

## Pantalla 1: Inicio (el dashboard, "¿cómo voy?")

**1. Tira de la semana** arriba, de lunes a domingo, en 7 columnas: letra (L M X J V S D), número del día y las kcal de ese día **en gris**. Debajo de cada día, un **puntito**: con el color de la zona si el día está cerrado, hueco si es hoy (abierto) y nada si es un día futuro. Los días futuros muestran su **meta** en gris claro. El día elegido se marca con borde y fondo (forma, no solo color). Al tocar un día pasado, todo lo de abajo muestra ese día.

**2. El medidor de nafta.** Es la pieza central y la que más cuidado necesita. Un **medidor de combustible de auto** en semicírculo:
- **V** (vacío, 0 kcal) a la izquierda. **L** (lleno = la meta del día) marcada con una rayita, a un 77 % del recorrido. La escala sigue después de la L hasta 1,3 × la meta, para que **pasarse se vea**.
- Una **aguja** que sube a medida que comés.
- **Mientras el día está abierto, el arco va en un color neutro**: no juzga antes de tiempo, porque a las 4 de la tarde todavía falta la cena.
- **Al cerrar el día, el arco se pinta con 7 bandas** (proporción de la meta): rojo hasta 0,85 · naranja 0,85–0,90 · amarillo 0,90–0,95 · **verde 0,95–1,05** · amarillo 1,05–1,10 · naranja 1,10–1,15 · rojo desde 1,15. **Hay un solo verde y el rojo está en los dos extremos**: comer de más y quedarse corto están igual de mal.
- **A la izquierda del medidor, "Consumidas"**, y **a la derecha, "Quemadas"**: un "—" hasta que exista la pestaña Gasto. **Debajo de la aguja, el número grande de "Restantes"** (o "De más" si te pasaste).
- Con el día cerrado aparece el **veredicto** en una cápsula del color de la zona, con texto oscuro: "✓ En tu meta", "↑ Te pasaste 439 kcal", "↓ Te faltaron 170 kcal".
- Debajo, **tres barras de macros**: Carbohidratos, Proteínas y Grasas, cada una con "consumido / meta g" (por ejemplo "220 / 280 g").
- Botón secundario **"Cerrar el día"** y la aclaración "Si no lo cerrás, se cierra solo a las 00:00". Un día cerrado tiene **"Reabrir el día"**.

**3. Con hoy elegido**, botón principal **"Anotar lo que comiste"**, que lleva a Comida › Hoy.

**4. Con un día pasado elegido**, debajo del medidor va su **reporte**: una sección **"Por qué"** ("Lo que más sumó fue la cena: Pizza, 3 porciones, 1.400 kcal") y cada momento con lo que comiste.

**5. Al final**, dos tarjetas de "Próximamente" con borde punteado: **Gasto energético** y **Reporte para tu nutricionista**.

## Pantalla 2: Comida, con un control segmentado `Hoy | Platos | Medidas`

Es una **sola cápsula con el segmento activo en blanco**, no chips sueltos: tiene que leerse como cambio de vista, no como filtro.

**Hoy ("¿qué comí?").** Arriba, una línea: "≈ 1.704 de 2.300 kcal · Faltan ≈ 596 kcal" y un enlace "Ver la semana y el medidor". Debajo, una fila por momento: **Desayuno, Media mañana, Almuerzo, Merienda, Cena**.
- Cada fila tiene un **ícono con un círculo de progreso alrededor** que se llena con lo comido contra lo que le toca a ese momento, el nombre, "595 / 575 kcal", una flecha ⌄ para desplegar y un **+ redondo** a la derecha.
- **Un momento "ya pasó" por orden, no por horario**: al anotar uno, los anteriores quedan en gris con ✓, o "Salteado" si no tienen nada. Se pueden tocar igual para anotar tarde.
- **El siguiente sin anotar viene desplegado y destacado** con una etiqueta "Sigue". Desplegado muestra lo que comiste (con "Quitar") y **"Tus platos de almuerzo y cena"**: cada plato guardado con foto, kcal y un **+ que lo anota en un toque**. Debajo, "+ Armar uno nuevo", que es el camino del principio, no el de todos los días.

**Platos.** La biblioteca, en tres grupos: **Desayuno y merienda**, **Almuerzo y cena** y **Snacks**. Cada grupo tiene "+ Armar uno nuevo". Tocar un plato abre su **pantalla de detalle**, con este orden:
- foto grande;
- nombre y etiqueta del grupo;
- kcal grandes en el color de la marca;
- grilla 2 × 3 de tarjetas: Proteína, Grasas, Carbos, Azúcares, Fibra;
- "Lo que lleva", con cada medida y su cantidad;
- chips "¿En qué comida?";
- fijos abajo, encima de la barra: **"Comí este plato"** (principal) y "Editar".

**Medidas.** Una **tabla universal de recipientes**: es la tabla de la base dibujada en la pantalla.
- Cada fila es ícono → nombre (con el tipo debajo) → agua (ml) → una columna por alimento (Avena, Azúcar, Aceite, Dulce de leche, Miel, Mermelada) con los gramos, "≈ 114 g", calculados con la densidad.
- **La primera columna queda fija** y el resto se desliza de costado.
- Arriba, chips de filtro: Todos · Tazas y vasos · Cucharas · Medidores. Acá sí son filtros.
- Tocar una fila abre la pantalla **"Editar recipiente"**: nombre; tipo con íconos (Taza, Jarro, Vaso, Bowl, Medidor, Cuchara); si es cuchara, los 4 tipos con capacidad y una aclaración para reconocerla (Té 5 ml, Postre 10 ml, Sopera estándar 12,5 ml, Sopera grande 15 ml); si no, "Agua al ras (ml)".
- Debajo, otra tabla, **"Por unidad"**: alimento, medida y peso (huevo extra grande 80 g con cáscara, banana mediana 172 g).

**El armador** (pantalla de "+ Armar uno nuevo"):
- foto del plato arriba;
- secciones por categoría (Huevo, Fruta, Carbo, Aceite, Acompañantes) con tus medidas;
- cada medida con un stepper **[−] cantidad [+]** de 44 px: el huevo avanza de a 1, la fruta de a ½ y las tazas y cucharas de a ¼;
- "+ Cargar medida" en cada sección;
- **barra fija encima de la barra de pestañas** con "≈ 439 kcal · 24 g de proteína · ver macros", el botón secundario "Guardar" y el principal **"Comí esto"**.

## Pantalla 3: Gasto

Por ahora, una tarjeta "Próximamente": vas a armar tu semana arrastrando tarjetas de actividades a cada día, y la app calcula cuánto gastás y cuál es tu meta de cada día.

## Datos de ejemplo

- **Semana:** lunes 23 sin datos. Martes 24: 3.039 de 2.600 (rojo, te pasaste). Miércoles 25: 2.140 de 2.100 (verde). Jueves 26: 1.930 de 2.100 (amarillo, te faltaron 170). **Hoy, viernes 27: 1.704 de 2.300, abierto.** Sábado: meta 2.100. Domingo: meta 2.600.
- **Hoy:** desayuno con panqueque de banana y avena más café con leche (595 kcal), media mañana con banana (98), almuerzo con pollo, arroz y ensalada (720), merienda con tostadas y café (291). Falta la cena.
- **Macros de hoy:** carbohidratos 220 / 280 g, proteínas 109 / 140 g, grasas 40 / 70 g.
- **La meta varía por día** porque sigue al entrenamiento (descanso, moderado o fuerte). La proteína es igual todos los días y se reparte parejo entre las 4 comidas principales.

Empezá por **Inicio** y **Comida › Hoy**. Son las dos pantallas que más se usan.
