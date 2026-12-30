package com.diaita.gasto.constants

// Coeficientes de Ten Haaf, en kcal/día (ADR 0001, punto 3.1).
const val KCAL_POR_KG = 11.936
const val KCAL_POR_METRO = 587.728
const val KCAL_POR_ANIO = 8.129
const val KCAL_POR_SER_HOMBRE = 191.027
const val KCAL_FIJAS = 29.279

const val CENTIMETROS_POR_METRO = 100.0

// Ten Haaf se validó hasta los 35 años; después se calcula igual, con aviso.
const val EDAD_MAXIMA_VALIDADA = 35

const val AVISO_POR_EDAD =
    "Esta ecuación se validó en deportistas recreativos de 18 a 35 años. " +
        "A partir de los ~35–40 años suele bajar la proporción de masa magra respecto al peso total, " +
        "así que la estimación puede desviarse respecto a una calorimetría real."
