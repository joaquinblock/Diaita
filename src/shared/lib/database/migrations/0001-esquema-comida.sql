-- Esquema de comida (README.md): los nutrientes viven solo en alimento y las
-- calorías se calculan en las vistas. STRICT hace que SQLite rechace un tipo
-- equivocado en vez de guardarlo igual.

CREATE TABLE alimento (
  id INTEGER PRIMARY KEY,
  slug TEXT,
  nombre TEXT,
  categoria TEXT,
  descripcion TEXT,
  cantidad_referencia REAL,
  unidad_base TEXT,
  base_referencia TEXT,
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
  slug TEXT,
  nombre TEXT,
  capacidad_ml REAL
) STRICT;

CREATE TABLE medida (
  id INTEGER PRIMARY KEY,
  slug TEXT,
  alimento_id INTEGER,
  recipiente_id INTEGER,
  nombre TEXT,
  cantidad REAL,
  factor_comestible REAL,
  verificada INTEGER
) STRICT;

CREATE TABLE rango_tamano (
  id INTEGER PRIMARY KEY,
  alimento_id INTEGER,
  nombre TEXT,
  peso_min_g REAL,
  peso_max_g REAL,
  fuente TEXT
) STRICT;

CREATE TABLE plato (
  id INTEGER PRIMARY KEY,
  slug TEXT,
  nombre TEXT,
  nota TEXT
) STRICT;

CREATE TABLE plato_medida (
  plato_id INTEGER,
  medida_id INTEGER,
  cantidad REAL
) STRICT;

CREATE TABLE comida (
  id INTEGER PRIMARY KEY,
  slug TEXT,
  nombre TEXT,
  tipo TEXT,
  plato_id INTEGER,
  bebida_id INTEGER
) STRICT;

CREATE TABLE registro (
  id INTEGER PRIMARY KEY,
  fecha TEXT,
  comida_id INTEGER
) STRICT;

CREATE VIEW v_plato_nutricion AS
SELECT id AS plato_id FROM plato;

CREATE VIEW v_comida_nutricion AS
SELECT id AS comida_id FROM comida;

CREATE VIEW v_dia_nutricion AS
SELECT fecha FROM registro;
