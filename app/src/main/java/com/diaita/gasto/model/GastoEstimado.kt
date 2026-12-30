package com.diaita.gasto.model

/** Kcal por día sin redondear. `aviso` es `null` cuando no hay nada que avisar. */
data class GastoEstimado(val kcal: Double, val aviso: String? = null)
