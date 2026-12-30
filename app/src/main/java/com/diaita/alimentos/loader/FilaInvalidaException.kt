package com.diaita.alimentos.loader

/** Dice dónde está el error, por ejemplo "alimento.csv, fila 42: falta nombre". */
class FilaInvalidaException(tabla: String, fila: Long, causa: Throwable) :
    RuntimeException("$tabla.csv, fila $fila: ${causa.message}", causa)
