-- Perfil del usuario: una sola fila. Los rangos repiten los de profileSchema
-- (ADR 0005, punto 3).

CREATE TABLE IF NOT EXISTS perfil (
  id_perfil INTEGER PRIMARY KEY CHECK (id_perfil = 1),
  sexo TEXT NOT NULL CHECK (sexo IN ('male', 'female')),
  edad INTEGER NOT NULL CHECK (edad BETWEEN 18 AND 100),
  peso_kg REAL NOT NULL CHECK (peso_kg BETWEEN 30 AND 300),
  altura_cm INTEGER NOT NULL CHECK (altura_cm BETWEEN 100 AND 250),
  trabajo TEXT CHECK (trabajo IN ('sitting', 'standing', 'moving', 'heavy'))
) STRICT;
