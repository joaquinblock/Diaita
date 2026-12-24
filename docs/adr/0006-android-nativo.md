# ADR 0006: Android nativo con Kotlin, Compose y Room

- **Estado:** aceptada
- **Fecha:** 2026-12-22
- **Origen:** [ticket 17](../stories/17-android-nativo.md) y el spike de Health Connect (`spike-android/`, en el tag `ts-final`)
- **Reemplaza a:** [ADR 0002](0002-plataforma.md) y [ADR 0005](0005-acceso-a-la-base-y-migraciones.md)

## Resumen

Diaita pasa a ser una app Android nativa en Kotlin, con Jetpack Compose para las pantallas y Room para la base. Corre entera en el celular, sin backend. El código TypeScript se borra del repo y queda guardado en el tag `ts-final`.

## Contexto

La app se usa en el celular: cargar la comida en el momento, leer el peso de la balanza, y más adelante recordatorios y un widget. Todo eso es nativo en Android, y la PWA necesitaba Capacitor para llegar. El spike probó en un Moto G9 Plus (Android 11) que Health Connect entrega el peso y la grasa de la balanza. Como en TypeScript casi no había pantallas, este es el momento más barato para cambiar.

## Decisión

### 1. Plataforma

- **Kotlin, Jetpack Compose y Material 3**, con minSdk 28 y targetSdk 37. La PC queda solo para desarrollar.
- **El mismo repo**, con el proyecto Android en la raíz (`settings.gradle.kts` y `app/`). Los ADR, las fuentes, las stories, `UI.md` y los CSV se conservan.
- **Sin backend:** la lógica corre en el dispositivo.
- Donde otro ADR diga "PWA" o "Capacitor", vale este.

### 2. Capas

```mermaid
flowchart LR
    P["Pantalla (Compose)"] -- "llama funciones" --> VM["ViewModel"]
    VM -- "expone el estado [StateFlow]" --> P
    VM -- "pide y guarda [suspend]" --> R["Repository"]
    R -- "consulta [DAO]" --> DB["Room"]
    R -- "lee registros [SDK]" --> HC["Health Connect"]
    VM -- "calcula" --> C["Cálculo (Kotlin puro)"]
```

- **El cálculo es Kotlin puro**, sin nada de Android: basal, gasto del día y recalibración se prueban en la PC en milisegundos. La fecha de hoy entra como parámetro, así un test puede simular semanas enteras.
- **Hilt** arma las dependencias.
- **Los nombres de dominio van en español**, igual que la base (`Perfil`, `pesoKg`). Las piezas de Android conservan su nombre (`ViewModel`, `Repository`).

### 3. Base de datos

- **Room con el SQLite empaquetado** (`androidx.sqlite:sqlite-bundled`): Android 11 trae SQLite 3.28, y así la versión es la misma en todos los celulares.
- **12 tablas:** `alimento`, `recipiente`, `medida`, `rango_tamano`, `plato`, `plato_medida`, `bebida`, `comida`, `registro`, `perfil`, `pesaje` y `objetivo` (estas dos, en el [ADR 0007](0007-historial-de-peso-y-objetivo.md)). La clave de cada una es `id_<tabla>` y cada FK se llama igual que la clave a la que apunta. `plato_medida` tiene clave compuesta.
- **4 vistas** con `@DatabaseView`: `v_plato_nutricion`, `v_comida_nutricion` y `v_dia_nutricion`, con el SQL que ya está probado, y `v_pesaje`, que suma la masa magra. Calculan sin redondear; redondea la pantalla.
- **Un nutriente vacío es PENDIENTE (`null`)**, nunca 0.
- **Quién cuida cada regla:** Room no permite declarar `CHECK` ni `STRICT`.

  | Regla | Dónde vive |
  |---|---|
  | Clave, FK, único y obligatorio | En la base, con las anotaciones de Room |
  | Rangos y valores permitidos (peso de 30 a 300 kg) | En Kotlin, en un solo lugar por dato, antes de guardar |

- **Sin migraciones hasta el primer deploy:** si cambia el esquema, Room recrea la base. Desde el primer deploy, migraciones de Room con el esquema exportado.

### 4. Catálogo

- Los 4 CSV del catálogo van en `app/src/main/assets/`: 59 alimentos, 11 recipientes, 46 medidas y 21 rangos de tamaño.
- Se cargan **en una sola transacción** cuando `alimento` está vacía. Si una fila es inválida, no queda ninguna, y el error dice la tabla y la fila.
- Los platos y registros de ejemplo van solo en los tests.

### 5. Health Connect

- Se piden **solo los permisos que se usan**. Hoy, `READ_WEIGHT` y `READ_BODY_FAT`.
- Se lee al abrir la app y al volver a ella, paginando con `pageToken`. Antes se mira `getSdkStatus`, porque sin Health Connect instalado el cliente falla.
- **Peso y grasa llegan como registros separados.** Cada grasa va al peso más cercano dentro de ±2 minutos, y a uno solo. Sirve para cualquier balanza.
- **Lo leído se guarda en la base propia:** el historial no depende de que Health Connect siga instalado o con permiso.

## Alternativas descartadas

| Alternativa | Por qué no |
|---|---|
| Seguir con la PWA | No puede leer Health Connect ni avisar con la app cerrada |
| Capacitor | Suma una capa y plugins de terceros para lo que más importa de la app |
| Flutter o Kotlin Multiplatform | Resuelven varias plataformas, y acá hay una sola |
| SQLite directo con los `.sql` | Conserva los `CHECK`, pero obliga a escribir a mano lo que Room verifica al compilar |
| Un repo nuevo | Deja atrás los ADR, los issues y la historia, que valen igual en Kotlin |

## Consecuencias

- El peso, los recordatorios y el widget usan las herramientas propias de Android.
- Los números de los tests TypeScript son la referencia: Kotlin tiene que dar lo mismo.
- **Negativa:** se reescribe todo el código TypeScript, y las skills de React dejan de servir en este repo.
- **Negativa:** la base ya no frena un valor fuera de rango. Si algo guarda sin pasar por la validación de Kotlin, entra.
- **Negativa:** hasta el primer deploy, un cambio de esquema borra los datos del celular, incluidas las comidas y los pesajes cargados a mano. Los de la balanza se vuelven a leer de Health Connect.
- **Negativa:** no hay versión para la PC ni para iPhone.
- **Negativa:** Health Connect necesita Google Play services, y en Android 9 a 13 hay que instalarlo aparte.

## Pendiente

- El backup para exportar e importar, antes del primer deploy.
- Leer en segundo plano (`READ_HEALTH_DATA_IN_BACKGROUND`) y lo anterior a los 30 días previos al permiso (`READ_HEALTH_DATA_HISTORY`).
