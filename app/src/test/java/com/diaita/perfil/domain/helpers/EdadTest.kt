package com.diaita.perfil.domain.helpers

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class EdadTest {
    private val nacimiento = LocalDate.of(2000, 12, 24)

    @Test
    fun `el dia antes del cumpleanios todavia tiene un anio menos`() {
        assertEquals(25, calcularEdad(nacimiento, hoy = LocalDate.of(2026, 12, 23)))
    }

    @Test
    fun `el dia del cumpleanios ya cumplio`() {
        assertEquals(26, calcularEdad(nacimiento, hoy = LocalDate.of(2026, 12, 24)))
    }
}
