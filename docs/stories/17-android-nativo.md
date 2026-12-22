# 17: Pasar Diaita a Android nativo

**Tipo:** Enabler
**Estado:** aprobado
**Funcionalidad:** Épica 1, base técnica, #1
**Habilita:** la pantalla de Peso, la recalibración y las épicas 3 y 4

## Motivo

Diaita se usa en el celular y su dato más importante, el peso, llega por Health Connect, que solo se lee desde una app nativa ([ADR 0006](../adr/0006-android-nativo.md)). Este ticket empezó como un reordenamiento del esquema en TypeScript; esa parte quedó en el tag `ts-final`.

## Cambio propuesto

La base, el catálogo, el perfil y el gasto pasan a Kotlin con los mismos resultados, y el código TypeScript se borra.

## Criterios de terminado

- [ ] **Esquema:** una base nueva tiene las 12 tablas y las 4 vistas del ADR 0006. Las claves, FK y únicos se rechazan en la base; los rangos, en Kotlin.
- [ ] **Vistas de comida:** los 3 platos coinciden con `vista_plato_calculado.csv` y el 25/11/2026 da 503,0 kcal. Un nutriente pendiente en todas las partes queda en `null`.
- [ ] **Catálogo:** una base vacía carga 59 alimentos, 11 recipientes, 46 medidas y 21 rangos. Cargar otra vez no duplica. Con una fila inválida no queda ninguna, y el error dice la tabla y la fila.
- [ ] **Perfil:** se guarda y se lee, con los mismos rangos y mensajes que en TypeScript. Ya no tiene el peso ([ADR 0007](../adr/0007-historial-de-peso-y-objetivo.md)).
- [ ] **Gasto:** la basal del ejemplo da 2009,98784 kcal y el día sentado 2813,982976, con el aviso desde los 36 años.
- [ ] **Historial de peso:** hay un pesaje por fecha. Con los tres del spike cuenta el de 83,6 kg, y su masa magra da 67,0 kg.
- [ ] **Objetivos:** se guardan varios, uno por fecha de inicio, y el vigente es el último. Bajar y ganar piden una sola meta y un ritmo; mantener no admite ninguno.
- [ ] **Limpieza:** no queda código TypeScript ni su configuración; el CI y `AGENTS.md` usan Gradle, y `spike-android/` se borra.
- [ ] `./gradlew lint test assembleDebug` pasa y la app abre en el celular.

## Fuera de alcance

- Las pantallas de Peso, Perfil y Gasto, y la lectura de Health Connect: van después de la mudanza.
- La recalibración (ADR 0001, punto 4), con su simulación de semanas de pesajes y comidas.
- Las migraciones: vuelven con el primer deploy.

## Definition of Done

- [ ] Criterios cumplidos
- [ ] Review aprobada
- [x] ADR 0006 y 0007 escritos
