package com.diaita.gasto

import com.diaita.perfil.Perfil
import com.diaita.perfil.Sexo
import com.diaita.perfil.calcularEdad
import java.time.LocalDate

// Coeficientes de Ten Haaf, en kcal/día (ADR 0001, punto 3.1).
private const val KCAL_POR_KG = 11.936
private const val KCAL_POR_METRO = 587.728
private const val KCAL_POR_ANIO = 8.129
private const val KCAL_POR_SER_HOMBRE = 191.027
private const val KCAL_FIJAS = 29.279

private const val CENTIMETROS_POR_METRO = 100.0

// Ten Haaf se validó hasta los 35 años; después se calcula igual, con aviso.
private const val EDAD_MAXIMA_VALIDADA = 35

private const val AVISO_POR_EDAD =
    "Esta ecuación se validó en deportistas recreativos de 18 a 35 años. " +
        "A partir de los ~35–40 años suele bajar la proporción de masa magra respecto al peso total, " +
        "así que la estimación puede desviarse respecto a una calorimetría real."

fun calcularBasal(perfil: Perfil, pesoKg: Double, hoy: LocalDate = LocalDate.now()): GastoEstimado {
    val edad = calcularEdad(perfil.fechaNacimiento, hoy)
    return GastoEstimado(
        kcal = aplicarTenHaaf(perfil, pesoKg, edad),
        aviso = if (edad > EDAD_MAXIMA_VALIDADA) AVISO_POR_EDAD else null,
    )
}

private fun aplicarTenHaaf(perfil: Perfil, pesoKg: Double, edad: Int): Double {
    val alturaMetros = perfil.alturaCm / CENTIMETROS_POR_METRO
    val kcalPorSexo = when (perfil.sexo) {
        Sexo.HOMBRE -> KCAL_POR_SER_HOMBRE
        Sexo.MUJER -> 0.0
    }
    return KCAL_POR_KG * pesoKg +
        KCAL_POR_METRO * alturaMetros -
        KCAL_POR_ANIO * edad +
        kcalPorSexo +
        KCAL_FIJAS
}
