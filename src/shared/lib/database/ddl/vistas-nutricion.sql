-- peso_neto = medida.cantidad × factor_comestible × plato_medida.cantidad
-- nutriente = alimento.nutriente × peso_neto / cantidad_referencia, sumado por plato.
-- Sin redondeo; SUM ignora los NULL, así que con un pendiente el total es un mínimo.
CREATE VIEW IF NOT EXISTS v_plato_nutricion AS
WITH medida_en_plato AS (
  SELECT
    pm.id_plato,
    a.*,
    m.cantidad * m.factor_comestible * pm.cantidad AS peso_neto
  FROM plato_medida pm
  JOIN medida m USING (id_medida)
  JOIN alimento a USING (id_alimento)
)
SELECT
  p.id_plato,
  p.nombre AS plato,
  SUM(mp.peso_neto) AS peso_neto,
  SUM(mp.calorias_kcal * mp.peso_neto / mp.cantidad_referencia) AS calorias_kcal,
  SUM(mp.proteinas_g * mp.peso_neto / mp.cantidad_referencia) AS proteinas_g,
  SUM(mp.grasas_g * mp.peso_neto / mp.cantidad_referencia) AS grasas_g,
  SUM(mp.carbohidratos_disponibles_g * mp.peso_neto / mp.cantidad_referencia) AS carbohidratos_disponibles_g,
  SUM(mp.azucares_g * mp.peso_neto / mp.cantidad_referencia) AS azucares_g,
  SUM(mp.fibra_g * mp.peso_neto / mp.cantidad_referencia) AS fibra_g
FROM plato p
JOIN medida_en_plato mp USING (id_plato)
GROUP BY p.id_plato;

-- Una comida es su plato más la bebida: cantidad × factor_comestible de su medida.
-- Se suman como partes con SUM, igual que los alimentos del plato: un pendiente
-- deja el total como mínimo, y solo da NULL si está pendiente en todas las partes.
CREATE VIEW IF NOT EXISTS v_comida_nutricion AS
WITH parte AS (
  SELECT
    c.id_comida,
    vp.calorias_kcal,
    vp.proteinas_g,
    vp.grasas_g,
    vp.carbohidratos_disponibles_g,
    vp.azucares_g,
    vp.fibra_g
  FROM comida c
  JOIN v_plato_nutricion vp USING (id_plato)
  UNION ALL
  SELECT
    c.id_comida,
    a.calorias_kcal * m.cantidad * m.factor_comestible / a.cantidad_referencia,
    a.proteinas_g * m.cantidad * m.factor_comestible / a.cantidad_referencia,
    a.grasas_g * m.cantidad * m.factor_comestible / a.cantidad_referencia,
    a.carbohidratos_disponibles_g * m.cantidad * m.factor_comestible / a.cantidad_referencia,
    a.azucares_g * m.cantidad * m.factor_comestible / a.cantidad_referencia,
    a.fibra_g * m.cantidad * m.factor_comestible / a.cantidad_referencia
  FROM comida c
  JOIN bebida b USING (id_bebida)
  JOIN medida m USING (id_medida)
  JOIN alimento a USING (id_alimento)
)
SELECT
  c.id_comida,
  c.nombre AS comida,
  c.tipo,
  SUM(p.calorias_kcal) AS calorias_kcal,
  SUM(p.proteinas_g) AS proteinas_g,
  SUM(p.grasas_g) AS grasas_g,
  SUM(p.carbohidratos_disponibles_g) AS carbohidratos_disponibles_g,
  SUM(p.azucares_g) AS azucares_g,
  SUM(p.fibra_g) AS fibra_g
FROM comida c
JOIN parte p USING (id_comida)
GROUP BY c.id_comida;

-- El día suma cada registro: la misma comida dos veces cuenta dos veces.
CREATE VIEW IF NOT EXISTS v_dia_nutricion AS
SELECT
  r.fecha,
  SUM(vc.calorias_kcal) AS calorias_kcal,
  SUM(vc.proteinas_g) AS proteinas_g,
  SUM(vc.grasas_g) AS grasas_g,
  SUM(vc.carbohidratos_disponibles_g) AS carbohidratos_disponibles_g,
  SUM(vc.azucares_g) AS azucares_g,
  SUM(vc.fibra_g) AS fibra_g
FROM registro r
JOIN v_comida_nutricion vc USING (id_comida)
GROUP BY r.fecha;
