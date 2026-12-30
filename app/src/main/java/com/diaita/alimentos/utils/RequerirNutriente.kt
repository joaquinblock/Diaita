package com.diaita.alimentos.utils

fun requerirNutriente(columna: String, valor: Double?) =
    require(valor == null || valor >= 0) { "$columna no puede ser negativo: $valor" }
