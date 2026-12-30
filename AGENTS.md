# AGENTS.md

## Decisiones ya charladas

Antes de trabajar cualquier funcionalidad, leé los ADR de `docs/adr/`. Ahí está lo que ya se charló y se decidió con el usuario. Las fuentes de cada número están en `docs/fuentes/calculo-energetico.md`.

- `/init-flujo` lee los ADR antes de armar el resto de este archivo, y conserva esta sección.
- `/ticket` y `/tracker` parten de los ADR: no vuelven a preguntar lo que ya está decidido ahí.
- **Mientras el proyecto no tenga código**, los ADR se editan en el lugar: un cambio de idea se escribe en el ADR del tema y no en uno nuevo. Pocos ADR grandes por área (gasto energético, plataforma, alimentos, organización de la app), con las fórmulas y un ejemplo de cada cálculo. Los ADR viejos quedaron fuera del repo, en la carpeta de borradores original (`tables_food/docs/adr/archivo/`), solo como historia.
- **Desde la primera versión implementada**, un ADR aceptado no se edita: se escribe uno nuevo que lo reemplace.

## Comandos

App Android nativa: Kotlin, Jetpack Compose y Room, con Gradle. Las dependencias van en `gradle/libs.versions.toml`, con versión exacta. La versión anterior, en TypeScript, está en el tag `ts-final`.

Desde Git Bash, cada comando lleva adelante `JAVA_HOME="/c/Program Files/Android/Android Studio/jbr"`.

- **Verificación completa:** `./gradlew testDebugUnitTest assembleDebug lintDebug`. Corre tests, build y lint, y es lo mismo que corre el CI (`.github/workflows/verify.yml`).
- `./gradlew testDebugUnitTest`: los tests, en la PC. Los que usan la base corren con Robolectric y SQLite real, en memoria.
- `./gradlew assembleDebug`: compila la app.
- `./gradlew lintDebug`: Android Lint.
- `./gradlew installDebug`: instala la app en el emulador o el celular conectado.

## Arquitectura

MVVM en tres capas: **View** (Compose y ViewModel) → **Domain** (UseCase, solo si hace falta) → **Data** (Repository y DataSource).

- **View:** pantallas en Jetpack Compose. El ViewModel expone el estado con Flow y no conoce Room ni Health Connect.
- **Domain:** un UseCase (el "service") solo cuando hay que juntar varios Repository. Ejemplo: el gasto del día necesita perfil y peso. Si no, el ViewModel usa el Repository directo. Los cálculos son funciones puras.
- **Data:** Repository hay siempre. Lo que cambia es si debajo hay DataSource:
  - **Una sola fuente:** el Repository usa el DAO directo, como `PerfilRepository`.
  - **Más de una fuente:** una clase DataSource por fuente, y el Repository las coordina. Ejemplo, el peso: `HealthConnectDataSource` y `RoomDataSource`.
- **Inyección de dependencias:** Hilt.

### Errores

- Repository, DataSource y UseCase devuelven `AppResult`: `Success(data)` o `Error(code)`. No lanzan excepciones propias.
- `AppErrorCode` es un solo enum para toda la app, y suma un código recién cuando se usa. No hay uno por librería: el ViewModel se enteraría de qué hay abajo.
- El `try/catch` va en la clase que usa la librería. Atrapa la excepción concreta (`SQLiteException`), la loguea completa con `Log.e` y devuelve el código.
- Si un método `suspend` atrapa algo más genérico, como `Exception`, antes relanza `CancellationException`: tragarla rompe la cancelación de las corrutinas.
- Que un dato no exista todavía no es un error: es `Success(null)`.
- El texto que ve el usuario lo elige la View según el código.
- El Repository valida antes de guardar, con cada código a la vista: `if (perfil.alturaCm !in ALTURAS_VALIDAS_CM) return AppResult.Error(AppErrorCode.ALTURA_INVALIDA)`. Los rangos van en el archivo de la entidad, porque el formulario usa los mismos para avisar al escribir.

## Comentarios

- En este repo, los comentarios de código (`//`, KDoc y `--` en SQL) van **en español**, como excepción a la skill `docs`, que pide inglés.
- Son muy breves: un `//` de una línea en lo que no es obvio de la config o de una librería, y un KDoc de una o dos líneas en lo exportado de infraestructura (qué hace y por qué). Un ejemplo concreto vale más que una explicación.
