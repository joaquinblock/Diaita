package com.diaita.alimentos

val huevoDeEjemplo = Alimento(
    idAlimento = 1,
    slug = "huevo-entero",
    nombre = "Huevo entero (crudo)",
    categoria = Categoria.HUEVO,
    descripcion = "Clara + yema juntas.",
    cantidadReferencia = 100.0,
    unidadBase = UnidadBase.G,
    baseReferencia = "100 g de huevo sin cáscara",
    caloriasKcal = 143.0,
    proteinasG = 12.56,
    grasasG = 9.51,
    carbohidratosDisponiblesG = 0.72,
    azucaresG = 0.37,
    fibraG = 0.0,
    fuente = "USDA FoodData Central",
    fuenteRef = "FDC 171287 (SR Legacy)",
)

val tazaDeEjemplo = Recipiente(
    idRecipiente = 1,
    slug = "taza-sapito",
    nombre = "Taza sapito",
    capacidadMl = 300.0,
)

val rangoDeEjemplo = RangoTamano(
    idRangoTamano = 1,
    idAlimento = 1,
    nombre = "Grande (N° 2)",
    pesoMinG = 54.0,
    pesoMaxG = 62.0,
    fuente = "SENASA: 54 a 61.9 g con cáscara",
)

val panquequeDeEjemplo = Plato(
    idPlato = 1,
    slug = "panqueque-banana",
    nombre = "Panqueque con banana",
    nota = null,
)

val huevoGrandeDeEjemplo = Medida(
    idMedida = 1,
    slug = "huevo-grande-entero",
    idAlimento = 1,
    idRecipiente = null,
    nombre = "Huevo grande entero (80 g con cáscara)",
    cantidad = 80.0,
    factorComestible = 0.88,
    verificada = true,
)
