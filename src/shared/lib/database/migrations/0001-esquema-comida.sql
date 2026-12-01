-- Esquema de comida (README.md): los nutrientes viven solo en alimento y las
-- calorías se calculan en las vistas. STRICT hace que SQLite rechace un tipo
-- equivocado en vez de guardarlo igual.

CREATE TABLE alimento (
  id INTEGER PRIMARY KEY,
  slug TEXT NOT NULL UNIQUE,
  nombre TEXT NOT NULL,
  categoria TEXT NOT NULL CHECK (categoria IN (
    'huevo', 'fruta', 'carbo', 'pan', 'pan_sandwich', 'queso', 'untable',
    'leche', 'endulzante', 'grasa', 'acompanante', 'bebida_desayuno_merienda',
    'bebida_almuerzo_cena', 'verdura', 'carne', 'legumbre'
  )),
  descripcion TEXT,
  cantidad_referencia REAL NOT NULL CHECK (cantidad_referencia > 0),
  unidad_base TEXT NOT NULL CHECK (unidad_base IN ('g', 'ml')),
  base_referencia TEXT,
  -- Un nutriente vacío es PENDIENTE, no 0.
  calorias_kcal REAL CHECK (calorias_kcal >= 0),
  proteinas_g REAL CHECK (proteinas_g >= 0),
  grasas_g REAL CHECK (grasas_g >= 0),
  carbohidratos_disponibles_g REAL CHECK (carbohidratos_disponibles_g >= 0),
  azucares_g REAL CHECK (azucares_g >= 0),
  fibra_g REAL CHECK (fibra_g >= 0),
  fuente TEXT,
  fuente_ref TEXT
) STRICT;

CREATE TABLE recipiente (
  id INTEGER PRIMARY KEY,
  slug TEXT NOT NULL UNIQUE,
  nombre TEXT NOT NULL,
  capacidad_ml REAL NOT NULL CHECK (capacidad_ml > 0)
) STRICT;

CREATE TABLE medida (
  id INTEGER PRIMARY KEY,
  slug TEXT NOT NULL UNIQUE,
  alimento_id INTEGER NOT NULL REFERENCES alimento (id),
  -- El huevo y la fruta no usan recipiente.
  recipiente_id INTEGER REFERENCES recipiente (id),
  nombre TEXT NOT NULL,
  cantidad REAL NOT NULL CHECK (cantidad > 0),
  -- La parte que se come de lo que se pesa: 1 si ya es neto.
  factor_comestible REAL NOT NULL CHECK (factor_comestible > 0 AND factor_comestible <= 1),
  verificada INTEGER NOT NULL CHECK (verificada IN (0, 1))
) STRICT;

CREATE TABLE rango_tamano (
  id INTEGER PRIMARY KEY,
  alimento_id INTEGER NOT NULL REFERENCES alimento (id),
  nombre TEXT NOT NULL,
  -- Un rango abierto (el más chico o el más grande) tiene un solo peso.
  peso_min_g REAL CHECK (peso_min_g > 0),
  peso_max_g REAL CHECK (peso_max_g > 0),
  fuente TEXT,
  CHECK (peso_min_g <= peso_max_g)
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
  cantidad REAL NOT NULL CHECK (cantidad > 0),
  PRIMARY KEY (plato_id, medida_id)
) STRICT;

CREATE TABLE comida (
  id INTEGER PRIMARY KEY,
  slug TEXT NOT NULL UNIQUE,
  nombre TEXT NOT NULL,
  tipo TEXT NOT NULL CHECK (tipo IN ('desayuno', 'almuerzo', 'merienda', 'cena')),
  plato_id INTEGER NOT NULL REFERENCES plato (id),
  -- El vaso es una medida (en ml) y no un alimento. Sin vaso queda vacío.
  bebida_id INTEGER REFERENCES medida (id)
) STRICT;

CREATE TABLE registro (
  id INTEGER PRIMARY KEY,
  -- date() normaliza una fecha inexistente y da NULL con otro formato; IS (no =)
  -- hace que ese NULL rechace en vez de pasar el CHECK.
  fecha TEXT NOT NULL CHECK (fecha IS date(fecha)),
  comida_id INTEGER NOT NULL REFERENCES comida (id)
) STRICT;

CREATE VIEW v_plato_nutricion AS
SELECT id AS plato_id FROM plato;

CREATE VIEW v_comida_nutricion AS
SELECT id AS comida_id FROM comida;

CREATE VIEW v_dia_nutricion AS
SELECT fecha FROM registro;
