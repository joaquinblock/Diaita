# AGENTS.md

## Decisiones ya charladas

Antes de trabajar cualquier funcionalidad, leé los ADR de `docs/adr/`. Ahí está lo que ya se charló y se decidió con el usuario. Las fuentes de cada número están en `docs/fuentes/calculo-energetico.md`.

- `/init-flujo` lee los ADR antes de armar el resto de este archivo, y conserva esta sección.
- `/ticket` y `/tracker` parten de los ADR: no vuelven a preguntar lo que ya está decidido ahí.
- **Mientras el proyecto no tenga código**, los ADR se editan en el lugar: un cambio de idea se escribe en el ADR del tema y no en uno nuevo. Pocos ADR grandes por área (gasto energético, plataforma, alimentos, organización de la app), con las fórmulas y un ejemplo de cada cálculo. Los ADR viejos quedaron fuera del repo, en la carpeta de borradores original (`tables_food/docs/adr/archivo/`), solo como historia.
- **Desde la primera versión implementada**, un ADR aceptado no se edita: se escribe uno nuevo que lo reemplace.

## Comandos

Proyecto Vite + React + TypeScript estricto, PWA, con pnpm. Las dependencias van con versión exacta, sin `^` ni `~` (`saveExact` en `pnpm-workspace.yaml`).

- **Verificación completa:** `pnpm run verify`. Corre lint, formato, tests y build, en ese orden, y es lo mismo que corre el CI (`.github/workflows/verify.yml`).
- `pnpm run dev`: la app en desarrollo.
- `pnpm run lint`: ESLint.
- `pnpm run format:check`: Prettier. `pnpm run format` lo corrige.
- `pnpm run typecheck`: `tsc` con `strict`.
- `pnpm test`: Vitest.
- `pnpm run build`: typecheck y build de producción. `pnpm run preview` sirve el build para probar la PWA.

## Comentarios

- En este repo, los comentarios de código (`//`, JSDoc y `--` en SQL) van **en español**, como excepción a la skill `docs`, que pide inglés.
- Son muy breves: un `//` de una línea en lo que no es obvio de la config o de una librería, y un JSDoc de una o dos líneas en lo exportado de infraestructura (qué hace y por qué). Un ejemplo concreto vale más que una explicación.
