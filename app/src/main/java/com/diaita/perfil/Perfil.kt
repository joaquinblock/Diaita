package com.diaita.perfil

enum class Sexo { HOMBRE, MUJER }

/** Qué tan exigente es el trabajo: define el gasto de un día sin entrenar. */
enum class Trabajo { SENTADO, DE_PIE, EN_MOVIMIENTO, PESADO }

/** No tiene el peso: cambia seguido y sale de los pesajes (ADR 0007). */
data class Perfil(
    val sexo: Sexo,
    val edad: Int,
    val alturaCm: Int,
    val trabajo: Trabajo,
)
