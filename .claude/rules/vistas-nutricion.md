---
paths:
  - app/src/main/java/com/diaita/alimentos/*Nutricion.kt
---

# Vistas de nutrición

Un nutriente pendiente es NULL, no 0. Para combinar partes (medidas de un plato o de un registro, registros de un día) se juntan como filas y se suman con `SUM`: un pendiente deja el total como mínimo, y solo da NULL si está pendiente en todas las partes (README, "Reglas"). Nunca `a + b` ni `COALESCE(x, 0)`.
