-- Esquema de comida (README.md): los nutrientes viven solo en alimento y las
-- calorías se calculan en las vistas. STRICT hace que SQLite rechace un tipo
-- equivocado en vez de guardarlo igual.

CREATE TABLE alimento (
  id INTEGER PRIMARY KEY,
  slug TEXT NOT NULL UNIQUE,
  nombre TEXT NOT NULL,
  categoria TEXT NOT NULL,
  descripcion TEXT,
  cantidad_referencia REAL NOT NULL,
  unidad_base TEXT NOT NULL,
  base_referencia TEXT,
  -- Un nutriente vacío es PENDIENTE, no 0.
  calorias_kcal REAL,
  proteinas_g REAL,
  grasas_g REAL,
  carbohidratos_disponibles_g REAL,
  azucares_g REAL,
  fibra_g REAL,
  fuente TEXT,
  fuente_ref TEXT
) STRICT;

CREATE TABLE recipiente (
  id INTEGER PRIMARY KEY,
  slug TEXT NOT NULL UNIQUE,
  nombre TEXT NOT NULL,
  capacidad_ml REAL NOT NULL
) STRICT;

CREATE TABLE medida (
  id INTEGER PRIMARY KEY,
  slug TEXT NOT NULL UNIQUE,
  alimento_id INTEGER NOT NULL REFERENCES alimento (id),
  -- El huevo y la fruta no usan recipiente.
  recipiente_id INTEGER REFERENCES recipiente (id),
  nombre TEXT NOT NULL,
  cantidad REAL NOT NULL,
  factor_comestible REAL NOT NULL,
  verificada INTEGER NOT NULL
) STRICT;

CREATE TABLE rango_tamano (
  id INTEGER PRIMARY KEY,
  alimento_id INTEGER NOT NULL REFERENCES alimento (id),
  nombre TEXT NOT NULL,
  peso_min_g REAL,
  peso_max_g REAL,
  fuente TEXT
) STRICT;

CREATE TABLE plato (
  id INTEGER PRIMARY KEY,
  slug TEXT NOT NULL UNIQUE,
  nombre TEXT NOT NULL,
  nota TEXT
) STRICT;

CREATE TABLE plato_medida (
  plato_id INTEGER NOT NULL REFERENCES plato (id),
  medida_id INTEGER NOT NULL REFERENCES medida (id),
  cantidad REAL NOT NULL,
  PRIMARY KEY (plato_id, medida_id)
) STRICT;

CREATE TABLE comida (
  id INTEGER PRIMARY KEY,
  slug TEXT NOT NULL UNIQUE,
  nombre TEXT NOT NULL,
  tipo TEXT NOT NULL,
  plato_id INTEGER NOT NULL REFERENCES plato (id),
  -- El vaso es una medida (en ml) y no un alimento. Sin vaso queda vacío.
  bebida_id INTEGER REFERENCES medida (id)
) STRICT;

CREATE TABLE registro (
  id INTEGER PRIMARY KEY,
  fecha TEXT NOT NULL,
  comida_id INTEGER NOT NULL REFERENCES comida (id)
) STRICT;

CREATE VIEW v_plato_nutricion AS
SELECT id AS plato_id FROM plato;

CREATE VIEW v_comida_nutricion AS
SELECT id AS comida_id FROM comida;

CREATE VIEW v_dia_nutricion AS
SELECT fecha FROM registro;
