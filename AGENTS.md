# AGENTS.md

## Decisiones ya charladas

Antes de trabajar cualquier funcionalidad, leé los ADR de `docs/adr/`. Ahí está lo que ya se charló y se decidió con el usuario. Las fuentes de cada número están en `docs/fuentes/calculo-energetico.md`.

- `/init-flujo` lee los ADR antes de armar el resto de este archivo, y conserva esta sección.
- `/ticket` y `/tracker` parten de los ADR: no vuelven a preguntar lo que ya está decidido ahí.
- **Mientras el proyecto no tenga código**, los ADR se editan en el lugar: un cambio de idea se escribe en el ADR del tema y no en uno nuevo. Pocos ADR grandes por área (gasto energético, plataforma, alimentos, organización de la app), con las fórmulas y un ejemplo de cada cálculo. Los ADR viejos quedaron fuera del repo, en la carpeta de borradores original (`tables_food/docs/adr/archivo/`), solo como historia.
- **Desde la primera versión implementada**, un ADR aceptado no se edita: se escribe uno nuevo que lo reemplace.
