-- Perfil del usuario: una sola fila. Los rangos repiten los de profileSchema
-- (ADR 0005, punto 3).

CREATE TABLE perfil (
  id INTEGER PRIMARY KEY,
  sexo TEXT,
  edad INTEGER,
  peso_kg REAL,
  altura_cm INTEGER
) STRICT;
