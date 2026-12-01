# 9: Base SQLite local con migraciones y el esquema de comida

**Tipo:** Enabler
**Estado:** terminado
**Funcionalidad:** Épica 1, base técnica, #1
**Habilita:** #3, #5 y las épicas 3 y 4

## Motivo
La #3 guarda el perfil y la #5 las actividades, y no hay dónde. Sin base local, sin una forma de cambiar el esquema sin perder datos y sin poder probar el SQL en Node, cada story tendría que resolverlo por su cuenta.

## Cambio propuesto
`@sqlite.org/sqlite-wasm` en un Web Worker, con el VFS `opfs-sahpool` y sin COOP/COEP ([ADR 0002](../adr/0002-plataforma.md), puntos 3 a 5 y 8). Hay un runner de migraciones en SQL puro, con una tabla de versión. La migración 1 crea las 8 tablas de los CSV (`alimento`, `recipiente`, `medida`, `rango_tamano`, `plato`, `plato_medida`, `comida`, `registro`) y las vistas `v_plato_nutricion` y `v_dia_nutricion`. Los tests corren contra el mismo sqlite-wasm, con la base en memoria en Node.

## Criterios de terminado
- [ ] **Base persistente en el navegador:** con `npm run preview`, la app abre la base en un worker con `opfs-sahpool`, con `crossOriginIsolated === false` y sin errores en la consola. Un dato escrito sigue ahí después de recargar. *Verificación manual.*
- [ ] **Migraciones:** sobre una base vacía, abrir la base aplica la migración 1, deja la versión en 1 y crea las 8 tablas y las 2 vistas. Si se abre otra vez, no se reaplica nada y la versión sigue en 1.
- [ ] **Migración que falla:** si una migración tiene un error a mitad de camino, se revierte entera: no queda ninguna de sus tablas, la versión sigue en la anterior y el error nombra la migración que falló.
- [ ] **Vistas:** con los datos de ejemplo de los CSV en una base en memoria, `v_plato_nutricion` da para el plato 1 (Panqueque 4 huevos) 281,6 g netos, 402,7 kcal y 35,4 g de proteína. `v_dia_nutricion` da para el 25/11/2026 (panqueque con banana más 370 ml de leche) 503,0 kcal.
- [ ] **La base no abre:** si el navegador no tiene OPFS o falla la apertura, la app muestra "No se pudo abrir la base" con el motivo y no sigue con una base en memoria.
- [ ] **Almacenamiento persistente:** al abrir la base, la app pide `navigator.storage.persist()` una sola vez. Si el navegador lo rechaza, la app abre igual y el resultado (concedido o no) se puede consultar.

## Fuera de alcance
- Tablas de perfil y actividad: las crea la #3 y la #5, cada una con su migración.
- `npm run build:catalogo`, `catalogo.db` y la actualización del catálogo por `slug`: van en la épica 4 (Comida).
- Repositorios por entidad (perfil, actividad, platos): los arma cada story.
- Exportar e importar el backup en JSON.
- Mostrar en pantalla si el almacenamiento es persistente.

## Notas técnicas
Los tests de esquema y vistas usan la misma interfaz de acceso a la base que el worker, para que los repositorios de cada story no sepan qué SQLite hay abajo. En `comida`, `bebida_id` apunta a `medida`.

## Definition of Done
- [ ] Criterios cumplidos
- [ ] Review aprobada
- [ ] ADR si el runner de migraciones introduce un patrón nuevo
