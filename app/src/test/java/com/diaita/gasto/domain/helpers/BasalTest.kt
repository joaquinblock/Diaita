package com.diaita.gasto.domain.helpers

import com.diaita.perfil.enums.Sexo
import com.diaita.perfil.model.Perfil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

// Valores esperados: CA1 y CA6 de la story 3, calculados con Ten Haaf (ADR 0001, punto 3.1).
class BasalTest {
    @Test
    fun `un hombre de 80 kg, 178 cm y 26 anios gasta 2009,98784 kcal, sin redondear`() {
        assertEquals(2009.98784, basalDe(perfilDeEjemplo).kcal, TOLERANCIA_KCAL)
    }

    @Test
    fun `una mujer con los mismos datos gasta 1818,96084 kcal`() {
        val basal = basalDe(perfilDeEjemplo.copy(sexo = Sexo.MUJER))

        assertEquals(1818.96084, basal.kcal, TOLERANCIA_KCAL)
    }

    @Test
    fun `con 35 anios calcula sin aviso`() {
        val basal = basalDe(perfilConEdad(35))

        assertEquals(1936.82684, basal.kcal, TOLERANCIA_KCAL)
        assertNull(basal.aviso)
    }

    @Test
    fun `con 36 anios calcula con la misma ecuacion y avisa que puede desviarse`() {
        val basal = basalDe(perfilConEdad(36))

        assertEquals(1928.69784, basal.kcal, TOLERANCIA_KCAL)
        assertEquals(
            "Esta ecuación se validó en deportistas recreativos de 18 a 35 años. A partir de los ~35–40 años suele bajar la proporción de masa magra respecto al peso total, así que la estimación puede desviarse respecto a una calorimetría real.",
            basal.aviso,
        )
    }

    @Test
    fun `con 18 anios, la edad minima, no avisa`() {
        assertNull(basalDe(perfilConEdad(18)).aviso)
    }

    @Test
    fun `con 100 anios, la edad maxima, avisa`() {
        assertNotNull(basalDe(perfilConEdad(100)).aviso)
    }

    private fun basalDe(perfil: Perfil) = calcularBasal(perfil, PESO_DE_EJEMPLO_KG, hoyDeEjemplo)
}
