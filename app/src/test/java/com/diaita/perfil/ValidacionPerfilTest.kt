package com.diaita.perfil

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

private const val ERROR_DE_EDAD = "Tenés que tener entre 18 y 100 años"
private const val ERROR_DE_ALTURA = "La altura tiene que ser un número entero entre 100 y 250 cm"

class ValidacionPerfilTest {
    private val hoy = LocalDate.of(2026, 12, 23)

    @Test
    fun `cumplir 18 hoy es válido`() {
        assertNull(errorDeFechaNacimiento(LocalDate.of(2008, 12, 23), hoy))
    }

    @Test
    fun `cumplir 18 mañana todavía no es válido`() {
        assertEquals(ERROR_DE_EDAD, errorDeFechaNacimiento(LocalDate.of(2008, 12, 24), hoy))
    }

    @Test
    fun `tener 100 años es válido hasta el día antes de cumplir 101`() {
        assertNull(errorDeFechaNacimiento(LocalDate.of(1925, 12, 24), hoy))
    }

    @Test
    fun `cumplir 101 hoy no es válido`() {
        assertEquals(ERROR_DE_EDAD, errorDeFechaNacimiento(LocalDate.of(1925, 12, 23), hoy))
    }

    @Test
    fun `una fecha futura no es válida`() {
        assertEquals(ERROR_DE_EDAD, errorDeFechaNacimiento(LocalDate.of(2050, 1, 1), hoy))
    }

    @Test
    fun `los límites de altura, 100 y 250 cm, son válidos`() {
        assertNull(errorDeAltura(100))
        assertNull(errorDeAltura(250))
    }

    @Test
    fun `una altura fuera de los límites no es válida`() {
        for (alturaCm in listOf(-1, 0, 99, 251)) {
            assertEquals("con $alturaCm cm", ERROR_DE_ALTURA, errorDeAltura(alturaCm))
        }
    }
}
