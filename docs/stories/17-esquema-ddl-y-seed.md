# 17: Esquema en DDL plano, datos en seed y el perfil con los nombres de la base

**Tipo:** Enabler
**Estado:** borrador
**Funcionalidad:** Épica 1, base técnica, #1
**Habilita:** las épicas 3 y 4, que suman tablas y datos

## Motivo

Las migraciones de la #9 se planificaron para una app en producción, y Diaita no tiene deploy. Mientras tanto, cada cambio de esquema edita la migración de su área. Por eso `0001-esquema-comida.sql` tiene 173 líneas que mezclan tablas y vistas, y no se ve dónde está cada cosa. Los datos tampoco tienen un lugar propio: los CSV están en la raíz y mezclan el catálogo real con platos de ejemplo, y solo los usan los tests. Además, la base está en español (`edad`, `peso_kg`) y el perfil en inglés (`age`, `weightKg`), así que `profileRepository` traduce campo por campo.

## Cambio propuesto

Se organiza como el `SchemaDAO` y el `DataLoader` de un proyecto JDBC:

```
src/shared/lib/database/
  ddl/      CREATE TABLE y CREATE VIEW IF NOT EXISTS, un .sql por área, y createSchema que los corre en orden de FK
  seed/
    csv/      importador: lee un CSV y convierte el vacío en NULL y true/false en 1/0
    loader/   datos reales: los CSV del catálogo y el loader que los carga al abrir la app
    seeder/   datos de ejemplo en TS (platos, comida, registro) para los tests
```

Se borran `migrations/`, `migrate` y la tabla `schema_version`. Las migraciones vuelven con el primer deploy, y en ese momento el esquema que haya pasa a ser la versión 1. La base queda en español y el perfil pasa a usar sus nombres.

## Criterios de terminado

- [ ] **Caracterización:** antes de mover nada, los tests de esquema (`STRICT`, `CHECK`, FK), de vistas y de perfil fijan el comportamiento actual. Después del cambio pasan contra `ddl/` sin cambiar ninguna expectativa.
- [ ] **Esquema:** abrir una base vacía crea las 9 tablas (`alimento`, `recipiente`, `medida`, `rango_tamano`, `plato`, `plato_medida`, `comida`, `registro`, `perfil`) y las 3 vistas (`v_plato_nutricion`, `v_comida_nutricion`, `v_dia_nutricion`), y no crea `schema_version`. Si se abre otra vez, no falla y el esquema sigue igual.
- [ ] **Loader en una base vacía:** abrir la app carga el catálogo real: 59 alimentos, 11 recipientes, 46 medidas y 21 rangos de tamaño.
- [ ] **Loader en una base con datos:** si `alimento` ya tiene filas, no carga nada. Si se abre dos veces, siguen siendo 59 alimentos.
- [ ] **Loader con un dato inválido:** si un CSV tiene una fila que viola un `CHECK` o una FK, no queda ninguna fila del catálogo, el error dice la tabla y el `slug` o `id` de la fila, y la app muestra `DatabaseErrorScreen`.
- [ ] **Seeder sobre el catálogo real:** con el catálogo del loader más los ejemplos del seeder, `v_plato_nutricion` da para el plato 1 (Panqueque 4 huevos) 281,6 g netos, 402,7 kcal y 35,4 g de proteína, y los 3 platos coinciden con `vista_plato_calculado.csv`. `v_dia_nutricion` da 503,0 kcal para el 25/11/2026.
- [ ] **Perfil con los nombres de la base:** `Profile` usa `sexo`, `edad`, `pesoKg`, `alturaCm` y `trabajo`, en Zod, en el repository y en gasto. El repository solo pasa `peso_kg` a `pesoKg` y `altura_cm` a `alturaCm`. Guardar y leer el perfil, y el cálculo del gasto, dan lo mismo que antes.
- [ ] **ADR 0006:** reemplaza el punto 2 del ADR 0005 (migraciones) y nombra la carga del catálogo al abrir, frente al punto 6 del ADR 0002. `.claude/rules/migraciones.md` pasa a apuntar a `ddl/`.
- [ ] `pnpm run verify` pasa.

## Fuera de alcance

- Traducir los valores de la base: `'male'` y `'sitting'` en perfil, y `'desayuno'` y las categorías en comida, quedan como están.
- Tablas de catálogos fijos chicos (tipo de comida, unidad, categoría): siguen como `CHECK` en el DDL.
- Actualizar el catálogo por `slug` en cada versión, `build:catalogo` y `catalogo.db`: van en la épica 4.
- Cargar el seeder de ejemplos en `pnpm dev`: es solo para los tests.
- Los scripts de `herramientas/`: la base sigue en español, así que sus columnas no cambian.
- Las migraciones: vuelven con el primer deploy.

## Notas técnicas

Hasta el primer deploy, un cambio de esquema edita el `.sql` de su área en `ddl/`, y la base de `pnpm dev` se borra a mano (DevTools → Application → Storage), igual que hoy.

## Definition of Done

- [ ] Criterios cumplidos
- [ ] Review aprobada
- [ ] ADR 0006 escrito
