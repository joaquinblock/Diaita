package com.diaita.perfil

import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class Sexo { HOMBRE, MUJER }

/** Qué tan exigente es el trabajo: define el gasto de un día sin entrenar. */
enum class Trabajo { SENTADO, DE_PIE, EN_MOVIMIENTO, PESADO }

/** No tiene el peso: cambia seguido y sale de los pesajes (ADR 0007). */
data class Perfil(
    val sexo: Sexo,
    val fechaNacimiento: LocalDate,
    val alturaCm: Int,
    val trabajo: Trabajo,
)

/** Años cumplidos: quien nació el 24/12/2000 tiene 25 el 23/12/2026. */
fun calcularEdad(fechaNacimiento: LocalDate, hoy: LocalDate): Int =
    ChronoUnit.YEARS.between(fechaNacimiento, hoy).toInt()
