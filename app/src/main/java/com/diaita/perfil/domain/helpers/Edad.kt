package com.diaita.perfil.domain.helpers

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Años cumplidos: quien nació el 24/12/2000 tiene 25 el 23/12/2026. */
fun calcularEdad(fechaNacimiento: LocalDate, hoy: LocalDate): Int =
    ChronoUnit.YEARS.between(fechaNacimiento, hoy).toInt()
