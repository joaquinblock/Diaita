---
paths:
  - src/shared/lib/database/migrations/**
---

# Migraciones y vistas de nutrición

Un nutriente pendiente es NULL, no 0. Para combinar partes (alimentos de un plato, plato + vaso, comidas de un día) se juntan como filas y se suman con `SUM`: un pendiente deja el total como mínimo, y solo da NULL si está pendiente en todas las partes (`README.md:136`). Nunca `a + b` ni `COALESCE(x, 0)`.
