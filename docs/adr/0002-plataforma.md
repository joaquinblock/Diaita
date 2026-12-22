# ADR 0002: Plataforma: PWA offline first con SQLite local; Capacitor para Health Connect

- **Estado:** reemplazada por [0006](0006-android-nativo.md)
- **Fecha:** 2026-11-29

## Resumen

La app es una PWA en React + TypeScript que corre entera en el dispositivo, con SQLite WASM y sin backend. El celular Android es la app principal. Cuando llegue Health Connect, la misma app se empaqueta con Capacitor y solo cambia la capa de datos.

## Contexto

La app la usa una sola persona, sin login ni cuentas, y todos los cálculos corren sobre una copia local de los alimentos ([UI.md](../../UI.md)). Las prioridades son verla andando rápido, en la PC y en el celular, sin aprender un lenguaje nuevo. A futuro, lo que más valor le da es leer el peso, los pasos y las sesiones del reloj, que en Android llegan todos por Health Connect ([ADR 0001](0001-gasto-energetico.md)).

## Decisión

1. **Thick client:** toda la lógica corre en el dispositivo (kcal y macros, gasto energético, metas, veredicto). No hay backend.
2. **PWA instalada, offline first, con React + TypeScript.** Se instala desde Chrome y abre en su propia ventana, con ícono.
3. **SQLite WASM con el VFS `opfs-sahpool`**, en un Web Worker, sin los encabezados COOP/COEP. Se puede publicar en cualquier hosting estático, incluso GitHub Pages.
4. **El esquema y las vistas son SQL puro** (`v_plato_nutricion`, `v_dia_nutricion`), para que sirvan sin cambios si la base pasa a SQLite nativo.
5. **El acceso a datos va detrás de repositorios.** Los componentes y el cálculo no saben qué SQLite hay abajo ni de dónde llega la actividad (`FuenteDeActividad`, [ADR 0001](0001-gasto-energetico.md)).
6. **El catálogo viene con la app:** `npm run build:catalogo` genera `catalogo.db` a partir de los CSV ([ADR 0003](0003-alimentos-y-medidas.md)). La primera vez se copia al almacenamiento local; en cada versión nueva se actualiza **por `slug`** sin tocar las medidas, los platos ni el registro del usuario.
7. **El celular es la app principal.** La PC sirve para desarrollar y probar, con su propia base: los datos no se sincronizan.
8. **Protección de los datos:** se pide almacenamiento persistente (`navigator.storage.persist()`) y hay exportar e importar un backup en JSON.
9. **Para Health Connect, la misma app se empaqueta para Android con Capacitor**, con su plugin nativo de SQLite y uno de Health Connect (`@capgo/capacitor-health` o `@capawesome-team/capacitor-health`, a elegir según el [relevamiento](../integraciones/health-connect.md)). Solo cambia la implementación de los repositorios. Se piden solo los permisos que la app usa.

## Alternativas descartadas

| Alternativa | Por qué no |
|---|---|
| Tauri 2 desde el arranque | Pide Rust, SDK, NDK y Java para Android, con soporte joven en el celular; el plugin de Health Connect habría que escribirlo en Kotlin |
| Flutter o Kotlin Multiplatform | Aprender otro lenguaje y dejar afuera las skills y el flujo de React |
| Python para escritorio y Kotlin para el celular | La misma lógica escrita dos veces |
| Electron | Más de 100 MB para lo mismo que hace la PWA |
| IndexedDB en vez de SQLite | Obliga a reescribir las vistas en TypeScript y a cambiar todo si la app pasa a nativo |
| VFS `opfs` | Necesita `SharedArrayBuffer` y COOP/COEP, que GitHub Pages no deja configurar |
| Sincronizar con un backend (Supabase u otro) | Suma servidor y cuenta. Se reconsidera si hace falta usar la PC con los mismos datos |

## Consecuencias

- Se ve la app andando en la PC y en el celular desde el primer día, sin herramientas nativas.
- Pasar a Capacitor cambia solo la capa que abre la base y la que lee la actividad.
- **Negativa:** los datos viven dentro de Chrome. Si se borran los datos del navegador, se pierden; el backup manual es la red de seguridad.
- **Negativa:** la PC y el celular tienen bases separadas.
- **Negativa:** hasta Capacitor, la PWA no puede leer Health Connect (usa los JSON de prueba) ni programar recordatorios con la app cerrada.
- **Negativa:** Health Connect necesita Google Play services: no anda en celulares Huawei sin Google, y en Android 9 a 13 hay que instalarlo.
- **Se empaqueta con Capacitor** cuando pase algo de esto: se quiere leer Health Connect, se pierden datos o el backup se vuelve un problema, hacen falta recordatorios con la app cerrada o se quiere un widget (Kotlin nativo con cualquier opción).
