# Funcionalidades

Una línea por épica. Las stories de cada una se escriben cuando le toca, no antes.

| Épica | Issue | Qué entrega | Stories |
|---|---|---|---|
| 1. Base técnica | #1 | La app arranca, la base SQLite abre con el esquema y los tests corren. Sin pantallas | Enablers #8, #9 |
| 2. Gasto energético (Fase 1) | #2 | Basal, PAL del trabajo, MET de cada actividad y gasto de la semana ([ADR 0001](../adr/0001-gasto-energetico.md), punto 3). Sin pantallas por ahora | #3, #4, #5, #6 |
| 3. Diario y calculadora de calorías | — | Anotar lo que comiste, el medidor del día y la semana | Se escriben cuando le toque |
| 4. Comida | — | Platos, recipientes y medidas ([ADR 0003](../adr/0003-alimentos-y-medidas.md)), y el catálogo (`build:catalogo`) | Se escriben cuando le toque |

## Próximas de la épica 2

- **Spike:** verificar en el Compendio 2024 los MET de caminata, ciclismo y natación, decidir qué carga el usuario en cada una y actualizar el ADR 0001 y `docs/fuentes/`.
- **Story:** caminata, ciclismo y natación, en una sola story. Se parte si pasa de 6 criterios.

## Para después

Tailwind, TanStack Query y React Hook Form, con la primera story que tenga pantalla; las pantallas de Perfil y Gasto, vinculadas con "Related to" a las stories de la épica 2; la Fase 2 (recalibración con el peso); Health Connect con Capacitor; Inicio con métricas.
