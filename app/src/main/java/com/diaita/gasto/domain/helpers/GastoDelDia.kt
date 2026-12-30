package com.diaita.gasto.domain.helpers

import com.diaita.gasto.model.GastoEstimado
import com.diaita.perfil.enums.Trabajo
import com.diaita.perfil.model.Perfil
import java.time.LocalDate

fun calcularGastoDelDia(perfil: Perfil, pesoKg: Double, hoy: LocalDate = LocalDate.now()): GastoEstimado {
    val basal = calcularBasal(perfil, pesoKg, hoy)
    return basal.copy(kcal = basal.kcal * palBase(perfil.trabajo))
}

// PAL base: por cuánto se multiplica la basal en un día sin entrenar (ADR 0001, punto 3.2).
private fun palBase(trabajo: Trabajo): Double = when (trabajo) {
    Trabajo.SENTADO -> 1.4
    Trabajo.DE_PIE -> 1.6
    Trabajo.EN_MOVIMIENTO -> 1.8
    Trabajo.PESADO -> 2.0
}
