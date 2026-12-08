# TODO

Trabajo fuera del alcance del ticket en curso, para tomar en otro ticket.

## Datos de alimentos y medidas

Salen de la pantalla Plan del mockup, que se sacó con el [ADR 0004](adr/0004-organizacion-de-la-app.md).

- [ ] (Medio) **Pan casero:** pesar el pan entero al salir del horno y una rodaja. Con 500 g da 421 kcal cada 100 g; con 750 g, 281.
- [ ] (Medio) **Mignon tostado:** faltan grasas, carbos, azúcares y fibra.
- [ ] (Medio) **Factor de colmada** para dulce de leche, miel, mermelada, avena y azúcar en cuchara ([ADR 0003](adr/0003-alimentos-y-medidas.md), pendiente).
- [ ] (Bajo) **Chorro de aceite:** pesar la botella antes y después.
- [ ] (Bajo) **Cuchara verde de Tang:** es un medidor, así que hay que medirla con agua; hoy tiene 11 ml estimados.
- [ ] (Medio) **Densidades** del resto de los alimentos que van en recipiente (dulce de leche, miel, mermeladas, harina, arroz), crudos y cocidos, con su fuente.

## Repo

- [ ] (Bajo) **Imágenes del mockup a WebP:** hoy son PNG y ocupan unos 20 MB.
- [ ] (Bajo) **`jumbo.json` en un repo público:** decidir si los datos sacados del supermercado se quedan versionados o se regeneran con `recolectar.py`.

## Motor de gasto energético

- [ ] (Medio) **Fase 2: recalibración con el peso (TDEE empírico).** Ya decidida en el [ADR 0001](adr/0001-gasto-energetico.md), punto 4. Depende del registro de comidas y del de pesajes. Antes de implementarla, cerrar el pendiente de cómo se trata el repunte de agua al empezar una pausa o el mantenimiento.
- [ ] (Alto) **Registro de pesajes (historial de peso):** hace falta antes de la Fase 2, que viene después del gasto por actividad (stories 3 a 6) y es lo más importante de la app. Hoy `perfil.peso_kg` se sobreescribe en cada cambio, y la recalibración necesita los pesajes de 14 días ([ADR 0001](adr/0001-gasto-energetico.md), puntos 1 y 4). El peso en el tiempo es multivaluado: va en una tabla propia, por ejemplo `pesaje (fecha, peso_kg, origen)`, uno por día (cuenta el primero), con origen manual o Health Connect, que inserta filas en vez de pisar el perfil. Armar la story con `/ticket`. Pregunta abierta, qué pasa con `perfil.peso_kg`:
  - **Dejarlo como peso inicial** (preferida, sin decidir): se usa hasta que haya pesajes, y el peso nuevo se muestra en la UI una vez por semana, cuando se recalcula el gasto, así el gasto y el peso que se ven coinciden.
  - **Sacarlo:** el peso de la basal sale del último pesaje o de la EMA de la tendencia.
- [ ] (Bajo) **Basal por masa magra con un % de grasa medido:** campo opcional y manual, con método y fecha (DEXA, plicometría ISAK, bioimpedancia de consultorio o balanza hogareña). La ecuación por masa magra (versión FFM de Ten Haaf o Cunningham) se usa solo con métodos confiables; con una balanza hogareña o Health Connect el dato se muestra, pero la basal sigue por peso. Reabre el descarte de Katch-McArdle del [ADR 0001](adr/0001-gasto-energetico.md) y pide traer los coeficientes del paper a `docs/fuentes/`. Charlarlo con `/ticket` después de la Fase 2: la calibración ya corrige la basal a las 2–3 semanas, así que primero medir si el error de esas semanas molesta.

- [ ] (Medio) **La edad guardada no se actualiza sola:** el perfil guarda la edad (story 3) y no la fecha de nacimiento, así que al año la basal sale con un año menos (unas 8 kcal en Ten Haaf). Decidir si se pide la fecha de nacimiento y se calcula la edad, o si la app le pide al usuario revisar el perfil una vez por año.

## Base de datos

- [ ] (Medio) **Un plato siempre tiene medidas:** la base acepta un plato sin `plato_medida` (SQLite no puede exigirlo con un CHECK). Se valida al guardar el plato, en la épica 3, como la regla del vaso líquido.
- [ ] (Bajo) **`foreign_keys` en las migraciones:** el runner corre cada migración dentro de `BEGIN` con `foreign_keys = ON`, y ahí el PRAGMA no se puede apagar. La primera migración que reconstruya una tabla padre (los 12 pasos de SQLite) tiene que apagarlo antes del `BEGIN` y correr `PRAGMA foreign_key_check` antes del `COMMIT`.
- [ ] (Bajo) **Índices en las FK:** SQLite no los crea solo, y la `0001` no tiene ninguno. Las vistas de nutrición hacen JOIN por `plato_id`, `medida_id`, `alimento_id` y `comida_id`. Con los datos de una persona no hace falta; revisarlo cuando haya muchos registros o una pantalla tarde, midiendo con `EXPLAIN QUERY PLAN` antes y después.
- [ ] (Medio) **Un solo idioma entre la base y el código:** hoy la base está en español (`perfil.edad`, `peso_kg`, `alimento`) y el código en inglés (`Profile.age`, `weightKg`), y el repositorio traduce un nombre por otro. Es incómodo: se arma una fila con `edad` y se espera un `age`. Decidir el idioma y unificar en un refactor; hasta el primer deploy, la 0001 y la 0002 se editan en el lugar (ADR 0005, punto 2), junto con los CSV y los tests que usan esos nombres.
- [ ] (Bajo) **Valores de las listas en mayúsculas:** el usuario prefiere `'SITTING'` y `'MALE'` a `'sitting'` y `'male'`. Hoy `SEXES` y `WORK_TYPES` (`profileSchema.ts`) están en minúscula, igual que los CHECK de `sexo` y `trabajo` en la `0002`. Cambiar los dos juntos, con sus tests, los builders y los CHECK; los tests de `'MALE'` y `'SITTING'` como valor inválido pasan a ser válidos. Conviene hacerlo junto con el refactor de idioma de la base.
- [ ] (Bajo) **Botón "Reset DB" en modo dev:** hasta el primer deploy, las migraciones se editan en el lugar ([ADR 0005](adr/0005-acceso-a-la-base-y-migraciones.md), punto 2), y eso deja desactualizada la base de `pnpm dev`. Cuando borrarla a mano se vuelva frecuente: un botón visible solo con `import.meta.env.DEV` que cierre la base, la borre de OPFS y recargue la página.

## Pantallas

- [ ] (Medio) **Pantalla de Perfil, campos numéricos:** el peso acepta coma o punto (`80,5` y `80.5`), normalizado antes de parsear, porque el esquema recibe números (story 3). Peso y altura con `type="text"` e `inputmode="decimal"` (peso) o `"numeric"` (altura), y el sufijo kg o cm visible.

## Documentación

- [ ] (Bajo) **README desactualizado:** dice "Hay 6 tablas" y su diagrama ER no tiene `rango_tamano` ni las columnas `descripcion`, `base_referencia`, `verificada` y `nota`. El esquema real es la migración `0001-esquema-comida.sql` (8 tablas).
- [ ] (Bajo) **Ticket 9:** el criterio de la base persistente dice `npm run preview`, y el proyecto usa `pnpm run preview`.

## App

- [ ] (Bajo) **Logo e íconos:** la PWA usa una "D" blanca sobre tostado, provisoria. La propuesta es la manzana con la aguja de balanza, redibujada como SVG sin texto, con pocas marcas gruesas y dentro de la zona segura del ícono *maskable*. Falta decidir el color (verde oscuro o el tostado de la app) y corregir el nombre, que dice "Daitia". Después, regenerar los PNG de `public/`.
