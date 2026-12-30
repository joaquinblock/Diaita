package com.diaita.alimentos.loader

/** Dice dónde está el error, por ejemplo "alimento.csv, fila 42: calorias_kcal no puede ser negativo: -1.0". */
class FilaInvalidaException(tabla: String, fila: Long, causa: Throwable) :
    RuntimeException("$tabla.csv, fila $fila: ${causa.message}", causa)
