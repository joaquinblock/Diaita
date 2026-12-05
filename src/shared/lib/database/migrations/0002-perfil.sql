-- Perfil del usuario: una sola fila. Los rangos repiten los de profileSchema
-- (ADR 0005, punto 3).

CREATE TABLE perfil (
  id INTEGER PRIMARY KEY CHECK (id = 1),
  sexo TEXT CHECK (sexo IN ('male', 'female')),
  edad INTEGER CHECK (edad BETWEEN 18 AND 100),
  peso_kg REAL CHECK (peso_kg BETWEEN 30 AND 300),
  altura_cm INTEGER CHECK (altura_cm BETWEEN 100 AND 250)
) STRICT;
