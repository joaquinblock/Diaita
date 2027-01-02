package com.diaita.gasto.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class FormatoKcalTest {
    @Test
    fun `separa los miles con punto, como en Argentina`() {
        assertEquals("2.010 kcal", formatearKcal(2009.98784))
        assertEquals("1.819 kcal", formatearKcal(1818.96084))
    }

    @Test
    fun `redondea en vez de truncar`() {
        assertEquals("2.009 kcal", formatearKcal(2009.49))
        assertEquals("2.010 kcal", formatearKcal(2009.5))
    }

    @Test
    fun `el medio redondea siempre para arriba, tambien si el entero es par`() {
        assertEquals("2.011 kcal", formatearKcal(2010.5))
    }

    // La basal más baja posible: mujer de 30 kg, 100 cm y 100 años.
    @Test
    fun `con 3 cifras no lleva separador`() {
        assertEquals("162 kcal", formatearKcal(162.187))
    }
}
