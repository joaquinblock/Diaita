# ADR 0005: Acceso a la base y migraciones: interfaz `Database` por mensajes, `schema_version` y restricciones en SQL

- **Estado:** reemplazada por [0006](0006-android-nativo.md)
- **Fecha:** 2026-12-01
- **Origen:** [ticket 9](../stories/9-base-sqlite-y-esquema.md)

## Resumen

Todo el código habla con la base a través de una interfaz chica, `Database` (`exec` y `select`), que es igual en el worker del navegador y en la base en memoria de los tests en Node. El esquema cambia solo con migraciones en SQL puro: corren en orden, cada una en su propia transacción, y se registran en `schema_version`. Las tablas son `STRICT` y llevan PK, FK, UNIQUE, NOT NULL y CHECK, así que la base rechaza un dato inválido aunque el código no lo valide.

## Contexto

El [ADR 0002](0002-plataforma.md) fija SQLite WASM con `opfs-sahpool` en un Web Worker, sin COOP/COEP, y repositorios por encima. Faltaba decidir:

- cómo habla la app con el worker;
- cómo se prueba el SQL sin navegador;
- cómo cambia el esquema sin perder los datos del usuario, que viven solo en su dispositivo;
- dónde viven las reglas de los datos.

## Decisión

### 1. Interfaz `Database` por mensajes propios

```ts
interface Database {
  exec(sql: string, params?: SqlParams): Promise<void>
  select<Row>(sql: string, params?: SqlParams): Promise<Row[]>
}
```

Tiene dos implementaciones:

- **En el navegador**, `createWorkerClient(worker)` manda cada pedido por `postMessage`, con un `id` que empareja la respuesta. Del lado del worker, `serveDatabase` responde cada pedido, y un error de SQLite viaja como respuesta, no como excepción.
- **En los tests**, `openMemoryDatabase()` usa el mismo sqlite-wasm, con la base en memoria.

Las dos pasan por `wrapSqliteConnection`, que activa `PRAGMA foreign_keys = ON` en cada conexión. Los parámetros siempre van aparte del SQL (`bind`), nunca armados como texto.

### 2. Migraciones con `schema_version`

- Cada migración es un archivo `migrations/NNNN-nombre.sql`, importado con `?raw` y listado en orden en `MIGRATIONS`. Hay una por área (`0001-esquema-comida`, `0002-perfil`): un área nueva suma un archivo. La versión de la app es la cantidad de migraciones, y tienen que ser consecutivas desde 1.
- `schema_version (version, name)` guarda una fila por migración aplicada. La versión de la base es la mayor.
- `migrate(database, migrations)` aplica solo las posteriores a la versión de la base. Cada una corre en una transacción junto con su fila de versión: si falla, se revierte entera y el error dice `Falló la migración N (nombre): <motivo de SQLite>`. Las anteriores quedan aplicadas.
- Una base más nueva que la app no se toca: `La base es de la versión N y la app conoce hasta la M`.
- **Hasta el primer deploy, un cambio del esquema edita la migración de su área.** Por ejemplo, la story 4 agrega `trabajo` editando la `0002-perfil`, sin crear una `0003`. La app la desarrolla una sola persona y no sale a producción hasta estar completa, así que no hay ninguna base que no se pueda recrear.
- **Desde el primer deploy, una migración aplicada no se edita: se agrega otra.** Quien ya la corrió no la vuelve a correr, y su esquema quedaría distinto sin aviso.

### 3. Las reglas de los datos van en el esquema

- Las tablas son `STRICT`: sin eso, SQLite guarda `'abc'` en una columna `REAL`, y `'abc' >= 0` da verdadero, así que el CHECK no lo frena.
- **PK, FK y UNIQUE** en `slug`, más una PK compuesta en `plato_medida`.
- **NOT NULL** en las columnas obligatorias. Un nutriente vacío es PENDIENTE (NULL), nunca 0.
- **CHECK** en cada columna:
  - `alimento`: `unidad_base` en `g` o `ml`; `categoria` en las 16 del [README](../../README.md); `cantidad_referencia > 0`, y cada nutriente NULL o `>= 0`.
  - `recipiente`: `capacidad_ml > 0`.
  - `medida`: `cantidad > 0`, `factor_comestible` mayor que 0 y hasta 1, y `verificada` en 0 o 1.
  - `rango_tamano`: los pesos son NULL o mayores que 0, con `peso_min_g <= peso_max_g`.
  - `plato_medida`: `cantidad > 0`.
  - `comida`: `tipo` en desayuno, almuerzo, merienda o cena.
  - `registro`: `fecha IS date(fecha)`. Con `IS` y no `=`, una fecha en otro formato (que da NULL) también se rechaza.
- La regla "el vaso tiene que ser líquido" no va en un CHECK, porque mira otra tabla: se valida al guardar la comida (épica 3).

### 4. Las vistas calculan sin redondear

`v_plato_nutricion`, `v_comida_nutricion` (plato + vaso) y `v_dia_nutricion` siguen las fórmulas del [README](../../README.md). Un plato sin medidas no aparece. Una comida sin vaso usa solo su plato. El día suma cada registro, aunque la misma comida se repita. El redondeo es cosa de la pantalla.

### 5. Arranque

`main.tsx` hace un `await` de `openAppDatabase()` antes del primer render: abre el worker y migra. `navigator.storage.persist()` se pide sin esperarlo, porque en Firefox muestra un aviso que puede quedar sin contestar, y `isStoragePersisted` es una promesa. Si algo falla, muestra `DatabaseErrorScreen` y nunca sigue con una base en memoria. La pantalla explica en español qué pasó y qué hacer ("Diaita ya está abierta en otra pestaña" o un mensaje genérico), con el error técnico plegado en "Detalle técnico".

## Alternativas descartadas

| Alternativa | Por qué no |
|---|---|
| Comlink | Una dependencia más para dos métodos. Los mensajes propios son unas 40 líneas y se prueban con un `MessageChannel` real |
| La Worker API #1 de sqlite-wasm (`sqlite3Worker1Promiser`) | Está deprecada desde 2026-04 y no se puede reemplazar por la base en memoria de los tests |
| `PRAGMA user_version` en vez de `schema_version` | No guarda el nombre de cada migración aplicada, y el ticket pide una tabla de versión |
| Validar solo con Zod, sin CHECK | La base quedaría sin defensa ante una importación de backup o un bug. Se eligió tener las dos capas (ver Consecuencias) |
| Una sola transacción para todas las migraciones pendientes | Si falla la 3, también se perderían la 1 y la 2, que estaban bien |

## Consecuencias

- Los repositorios de cada story reciben un `Database` y se prueban en Node contra la base en memoria, con el mismo SQL que corre en el navegador.
- Hasta el primer deploy, cambiar el esquema es editar el `.sql` de su área (y sus tests); un área nueva es un `.sql` y una línea en `MIGRATIONS`.
- Editar una migración ya aplicada deja desactualizada la base de `pnpm dev`: hay que borrarla (DevTools → Application → Storage). Los tests no se enteran, porque usan una base en memoria nueva por test.
- **Negativa:** las reglas de rango pueden quedar duplicadas en Zod (para el mensaje en el formulario) y en los CHECK (para la base). Hay que mantener las dos iguales; conviene revisarlo cuando llegue el primer formulario que las use.
- **Negativa:** la base vive en un solo worker. Una segunda pestaña no puede abrir el pool de OPFS: muestra que la app ya está abierta en otra pestaña y no se puede usar desde las dos a la vez. La detección se basa en el texto del error de Chrome.
