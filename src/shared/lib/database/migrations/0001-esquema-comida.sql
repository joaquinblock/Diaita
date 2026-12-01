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

-- peso_neto = medida.cantidad × factor_comestible × plato_medida.cantidad
-- nutriente = alimento.nutriente × peso_neto / cantidad_referencia, sumado por plato.
-- Sin redondeo; SUM ignora los NULL, así que con un pendiente el total es un mínimo.
CREATE VIEW v_plato_nutricion AS
WITH medida_en_plato AS (
  SELECT
    pm.plato_id,
    a.*,
    m.cantidad * m.factor_comestible * pm.cantidad AS peso_neto
  FROM plato_medida pm
  JOIN medida m ON m.id = pm.medida_id
  JOIN alimento a ON a.id = m.alimento_id
)
SELECT
  p.id AS plato_id,
  p.nombre AS plato,
  SUM(mp.peso_neto) AS peso_neto,
  SUM(mp.calorias_kcal * mp.peso_neto / mp.cantidad_referencia) AS calorias_kcal,
  SUM(mp.proteinas_g * mp.peso_neto / mp.cantidad_referencia) AS proteinas_g,
  SUM(mp.grasas_g * mp.peso_neto / mp.cantidad_referencia) AS grasas_g,
  SUM(mp.carbohidratos_disponibles_g * mp.peso_neto / mp.cantidad_referencia) AS carbohidratos_disponibles_g,
  SUM(mp.azucares_g * mp.peso_neto / mp.cantidad_referencia) AS azucares_g,
  SUM(mp.fibra_g * mp.peso_neto / mp.cantidad_referencia) AS fibra_g
FROM plato p
JOIN medida_en_plato mp ON mp.plato_id = p.id
GROUP BY p.id;

-- Una comida es su plato más el vaso: cantidad × factor_comestible de la medida.
-- Se suman como partes con SUM, igual que los alimentos del plato: un pendiente
-- deja el total como mínimo, y solo da NULL si está pendiente en todas las partes.
CREATE VIEW v_comida_nutricion AS
WITH parte AS (
  SELECT
    c.id AS comida_id,
    vp.calorias_kcal,
    vp.proteinas_g,
    vp.grasas_g,
    vp.carbohidratos_disponibles_g,
    vp.azucares_g,
    vp.fibra_g
  FROM comida c
  JOIN v_plato_nutricion vp ON vp.plato_id = c.plato_id
  UNION ALL
  SELECT
    c.id,
    a.calorias_kcal * m.cantidad * m.factor_comestible / a.cantidad_referencia,
    a.proteinas_g * m.cantidad * m.factor_comestible / a.cantidad_referencia,
    a.grasas_g * m.cantidad * m.factor_comestible / a.cantidad_referencia,
    a.carbohidratos_disponibles_g * m.cantidad * m.factor_comestible / a.cantidad_referencia,
    a.azucares_g * m.cantidad * m.factor_comestible / a.cantidad_referencia,
    a.fibra_g * m.cantidad * m.factor_comestible / a.cantidad_referencia
  FROM comida c
  JOIN medida m ON m.id = c.bebida_id
  JOIN alimento a ON a.id = m.alimento_id
)
SELECT
  c.id AS comida_id,
  c.nombre AS comida,
  c.tipo,
  SUM(p.calorias_kcal) AS calorias_kcal,
  SUM(p.proteinas_g) AS proteinas_g,
  SUM(p.grasas_g) AS grasas_g,
  SUM(p.carbohidratos_disponibles_g) AS carbohidratos_disponibles_g,
  SUM(p.azucares_g) AS azucares_g,
  SUM(p.fibra_g) AS fibra_g
FROM comida c
JOIN parte p ON p.comida_id = c.id
GROUP BY c.id;

-- El día suma cada registro: la misma comida dos veces cuenta dos veces.
CREATE VIEW v_dia_nutricion AS
SELECT
  r.fecha,
  SUM(vc.calorias_kcal) AS calorias_kcal,
  SUM(vc.proteinas_g) AS proteinas_g,
  SUM(vc.grasas_g) AS grasas_g,
  SUM(vc.carbohidratos_disponibles_g) AS carbohidratos_disponibles_g,
  SUM(vc.azucares_g) AS azucares_g,
  SUM(vc.fibra_g) AS fibra_g
FROM registro r
JOIN v_comida_nutricion vc ON vc.comida_id = r.comida_id
GROUP BY r.fecha;
