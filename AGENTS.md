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

## Comentarios

- En este repo, los comentarios de código (`//`, KDoc y `--` en SQL) van **en español**, como excepción a la skill `docs`, que pide inglés.
- Son muy breves: un `//` de una línea en lo que no es obvio de la config o de una librería, y un KDoc de una o dos líneas en lo exportado de infraestructura (qué hace y por qué). Un ejemplo concreto vale más que una explicación.
