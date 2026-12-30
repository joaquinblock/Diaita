package com.diaita.gasto.domain.helpers

import com.diaita.gasto.constants.AVISO_POR_EDAD
import com.diaita.gasto.constants.CENTIMETROS_POR_METRO
import com.diaita.gasto.constants.EDAD_MAXIMA_VALIDADA
import com.diaita.gasto.constants.KCAL_FIJAS
import com.diaita.gasto.constants.KCAL_POR_ANIO
import com.diaita.gasto.constants.KCAL_POR_KG
import com.diaita.gasto.constants.KCAL_POR_METRO
import com.diaita.gasto.constants.KCAL_POR_SER_HOMBRE
import com.diaita.gasto.model.GastoEstimado
import com.diaita.perfil.domain.helpers.calcularEdad
import com.diaita.perfil.enums.Sexo
import com.diaita.perfil.model.Perfil
import java.time.LocalDate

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
