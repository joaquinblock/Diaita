-- Alimentos, medidas, platos y lo que se comió (README.md): los nutrientes viven
-- solo en alimento y las calorías se calculan en las vistas. STRICT hace que
-- SQLite rechace un tipo equivocado en vez de guardarlo igual. Cada FK se llama
-- igual que la PK a la que apunta, así los joins van con USING.

CREATE TABLE IF NOT EXISTS alimento (
  id_alimento INTEGER PRIMARY KEY,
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

CREATE TABLE IF NOT EXISTS recipiente (
  id_recipiente INTEGER PRIMARY KEY,
  slug TEXT NOT NULL UNIQUE,
  nombre TEXT NOT NULL,
  capacidad_ml REAL NOT NULL CHECK (capacidad_ml > 0)
) STRICT;

CREATE TABLE IF NOT EXISTS medida (
  id_medida INTEGER PRIMARY KEY,
  slug TEXT NOT NULL UNIQUE,
  id_alimento INTEGER NOT NULL REFERENCES alimento (id_alimento),
  -- El huevo y la fruta no usan recipiente.
  id_recipiente INTEGER REFERENCES recipiente (id_recipiente),
  nombre TEXT NOT NULL,
  cantidad REAL NOT NULL CHECK (cantidad > 0),
  -- La parte que se come de lo que se pesa: 1 si ya es neto.
  factor_comestible REAL NOT NULL CHECK (factor_comestible > 0 AND factor_comestible <= 1),
  verificada INTEGER NOT NULL CHECK (verificada IN (0, 1))
) STRICT;

CREATE TABLE IF NOT EXISTS rango_tamano (
  id_rango_tamano INTEGER PRIMARY KEY,
  id_alimento INTEGER NOT NULL REFERENCES alimento (id_alimento),
  nombre TEXT NOT NULL,
  -- Un rango abierto (el más chico o el más grande) tiene un solo peso.
  peso_min_g REAL CHECK (peso_min_g > 0),
  peso_max_g REAL CHECK (peso_max_g > 0),
  fuente TEXT,
  CHECK (peso_min_g <= peso_max_g)
) STRICT;

-- Un plato es un conjunto de medidas, cada una con su cantidad.
CREATE TABLE IF NOT EXISTS plato (
  id_plato INTEGER PRIMARY KEY,
  slug TEXT NOT NULL UNIQUE,
  nombre TEXT NOT NULL,
  nota TEXT
) STRICT;

CREATE TABLE IF NOT EXISTS plato_medida (
  id_plato INTEGER NOT NULL REFERENCES plato (id_plato),
  id_medida INTEGER NOT NULL REFERENCES medida (id_medida),
  cantidad REAL NOT NULL CHECK (cantidad > 0),
  PRIMARY KEY (id_plato, id_medida)
) STRICT;

-- Una bebida es una medida líquida ya servida: "Taza grande de leche" son
-- 370 ml de leche en la taza mariposa. Que sea líquida (unidad_base = 'ml')
-- mira otra tabla, así que no entra en un CHECK.
CREATE TABLE IF NOT EXISTS bebida (
  id_bebida INTEGER PRIMARY KEY,
  slug TEXT NOT NULL UNIQUE,
  nombre TEXT NOT NULL,
  id_medida INTEGER NOT NULL REFERENCES medida (id_medida)
) STRICT;

-- Una comida es un plato más una bebida opcional.
CREATE TABLE IF NOT EXISTS comida (
  id_comida INTEGER PRIMARY KEY,
  slug TEXT NOT NULL UNIQUE,
  nombre TEXT NOT NULL,
  tipo TEXT NOT NULL CHECK (tipo IN ('desayuno', 'almuerzo', 'merienda', 'cena')),
  id_plato INTEGER NOT NULL REFERENCES plato (id_plato),
  id_bebida INTEGER REFERENCES bebida (id_bebida)
) STRICT;

CREATE TABLE IF NOT EXISTS registro (
  id_registro INTEGER PRIMARY KEY,
  -- date() normaliza una fecha inexistente y da NULL con otro formato; IS (no =)
  -- hace que ese NULL rechace en vez de pasar el CHECK.
  fecha TEXT NOT NULL CHECK (fecha IS date(fecha)),
  id_comida INTEGER NOT NULL REFERENCES comida (id_comida)
) STRICT;
