package com.diaita.gasto.domain.helpers

import com.diaita.gasto.utils.formatearKcal
import com.diaita.perfil.enums.Trabajo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

// Valores esperados: CA1 y CA2 de la story 4. Basal del ejemplo (2009,98784) × PAL base.
class GastoDelDiaTest {
    @Test
    fun `sentado gasta 2813,982976 kcal`() =
        verificarGasto(Trabajo.SENTADO, kcal = 2813.982976, enPantalla = "2.814 kcal")

    @Test
    fun `de pie gasta 3215,980544 kcal`() =
        verificarGasto(Trabajo.DE_PIE, kcal = 3215.980544, enPantalla = "3.216 kcal")

    @Test
    fun `en movimiento gasta 3617,978112 kcal`() =
        verificarGasto(Trabajo.EN_MOVIMIENTO, kcal = 3617.978112, enPantalla = "3.618 kcal")

    @Test
    fun `con trabajo pesado gasta 4019,97568 kcal`() =
        verificarGasto(Trabajo.PESADO, kcal = 4019.97568, enPantalla = "4.020 kcal")

    @Test
    fun `con 36 anios trae el mismo aviso que la basal`() {
        val perfil = perfilConEdad(36)

        val aviso = calcularGastoDelDia(perfil, PESO_DE_EJEMPLO_KG, hoyDeEjemplo).aviso

        assertNotNull(aviso)
        assertEquals(calcularBasal(perfil, PESO_DE_EJEMPLO_KG, hoyDeEjemplo).aviso, aviso)
    }

    @Test
    fun `con 35 anios no trae aviso`() {
        assertNull(calcularGastoDelDia(perfilConEdad(35), PESO_DE_EJEMPLO_KG, hoyDeEjemplo).aviso)
    }

    private fun verificarGasto(trabajo: Trabajo, kcal: Double, enPantalla: String) {
        val gasto = calcularGastoDelDia(perfilDeEjemplo.copy(trabajo = trabajo), PESO_DE_EJEMPLO_KG, hoyDeEjemplo)

        assertEquals(kcal, gasto.kcal, TOLERANCIA_KCAL)
        assertEquals(enPantalla, formatearKcal(gasto.kcal))
    }
}
