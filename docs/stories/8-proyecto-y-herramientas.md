# 8: Proyecto, herramientas y CI

**Tipo:** Enabler
**Estado:** terminado
**Funcionalidad:** Épica 1, base técnica, #1
**Habilita:** #9, #3, #4, #5, #6

## Motivo
El repo no tiene código: no hay dónde escribir ni correr un test. Las stories de la épica 2 se verifican solo con tests de lógica, así que lo primero es un proyecto que compile, testee y avise en cada PR si algo se rompió.

## Cambio propuesto
Proyecto Vite + React + TypeScript estricto, instalable como PWA offline first con `vite-plugin-pwa` ([ADR 0002](../adr/0002-plataforma.md), puntos 2 y 3). ESLint y Prettier, Vitest y Zod, que es lo que usa la #3. GitHub Actions corre lint, tipos, tests y build en cada PR.

## Criterios de terminado
- [ ] **Arranque:** `npm run dev` levanta la app en Chrome y la consola no muestra errores.
- [ ] **PWA:** `npm run build` y `npm run preview` dan una app que Chrome ofrece instalar (manifest con nombre, ícono de 192 y de 512 px, y service worker). Ya instalada, abre sin red después de la primera carga. *Verificación manual.*
- [ ] **Tests:** `npm test` corre Vitest y pasa con un test de ejemplo. Si un test falla, el comando sale con un código distinto de 0.
- [ ] **Tipos:** `npm run typecheck` corre `tsc --noEmit` con `strict: true`, y un `any` implícito lo hace fallar.
- [ ] **Lint:** `npm run lint` corre ESLint y `prettier --check`, y un archivo mal formateado lo hace fallar.
- [ ] **CI:** en cada PR y en cada push a `main`, GitHub Actions corre lint, typecheck, test y build. Un PR con un test roto muestra el check en rojo. *Verificación manual con un PR de prueba.*

## Fuera de alcance
- SQLite, migraciones y esquema: van en la #9.
- Tailwind, TanStack Query y React Hook Form: entran con la primera story que tenga pantalla, que es donde se usan.
- Deploy a GitHub Pages.
- Capacitor y Health Connect.

## Definition of Done
- [ ] Criterios cumplidos
- [ ] Review aprobada
- [ ] `AGENTS.md` con los comandos reales (`dev`, `build`, `test`, `typecheck`, `lint`)
