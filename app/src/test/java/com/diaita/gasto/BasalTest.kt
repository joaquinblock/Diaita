package com.diaita.gasto

import com.diaita.perfil.Sexo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

// Valores esperados: CA1 y CA6 de la story 3, calculados con Ten Haaf (ADR 0001, punto 3.1).
class BasalTest {
    @Test
    fun `un hombre de 80 kg, 178 cm y 26 años gasta 2009,98784 kcal, sin redondear`() {
        val basal = calcularBasal(perfilDeEjemplo, PESO_DE_EJEMPLO_KG)

        assertEquals(2009.98784, basal.kcal, TOLERANCIA_KCAL)
    }

    @Test
    fun `una mujer con los mismos datos gasta 1818,96084 kcal`() {
        val basal = calcularBasal(perfilDeEjemplo.copy(sexo = Sexo.MUJER), PESO_DE_EJEMPLO_KG)

        assertEquals(1818.96084, basal.kcal, TOLERANCIA_KCAL)
    }

    @Test
    fun `con 35 años calcula sin aviso`() {
        val basal = calcularBasal(perfilDeEjemplo.copy(edad = 35), PESO_DE_EJEMPLO_KG)

        assertEquals(1936.82684, basal.kcal, TOLERANCIA_KCAL)
        assertNull(basal.aviso)
    }

    @Test
    fun `con 36 años calcula con la misma ecuación y avisa que puede desviarse`() {
        val basal = calcularBasal(perfilDeEjemplo.copy(edad = 36), PESO_DE_EJEMPLO_KG)

        assertEquals(1928.69784, basal.kcal, TOLERANCIA_KCAL)
        assertEquals(
            "Esta ecuación se validó en deportistas recreativos de 18 a 35 años. A partir de los ~35–40 años suele bajar la proporción de masa magra respecto al peso total, así que la estimación puede desviarse respecto a una calorimetría real.",
            basal.aviso,
        )
    }

    @Test
    fun `con 18 años, la edad mínima, no avisa`() {
        assertNull(calcularBasal(perfilDeEjemplo.copy(edad = 18), PESO_DE_EJEMPLO_KG).aviso)
    }

    @Test
    fun `con 100 años, la edad máxima, avisa`() {
        assertNotNull(calcularBasal(perfilDeEjemplo.copy(edad = 100), PESO_DE_EJEMPLO_KG).aviso)
    }
}
