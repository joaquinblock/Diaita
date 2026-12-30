package com.diaita.gasto.utils

import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale

private val ARGENTINA = Locale.forLanguageTag("es-AR")

/** Redondea al mostrar: 2009.98784 es "2.010 kcal". El cálculo guarda las kcal sin redondear. */
fun formatearKcal(kcal: Double): String {
    val formato = NumberFormat.getIntegerInstance(ARGENTINA)
    // Por defecto Java redondea el medio al par más cercano: 2010.5 daría 2010.
    formato.roundingMode = RoundingMode.HALF_UP
    return "${formato.format(kcal)} kcal"
}
