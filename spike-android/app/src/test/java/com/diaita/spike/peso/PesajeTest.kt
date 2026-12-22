package com.diaita.spike.peso

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant

private const val APP = "com.renpho.health"
private val LAS_1630: Instant = Instant.parse("2026-12-21T19:30:00Z")

class UnirPesoYGrasaTest {

    @Test
    fun `una grasa en el mismo momento se une al peso`() {
        val pesajes = unirPesoYGrasa(
            listOf(MedicionPeso(LAS_1630, 80.0, APP)),
            listOf(MedicionGrasa(LAS_1630, 18.5)),
        )

        assertEquals(18.5, pesajes.single().grasaPct)
    }

    @Test
    fun `una grasa 40 segundos despues se une al peso`() {
        val pesajes = unirPesoYGrasa(
            listOf(MedicionPeso(LAS_1630, 80.0, APP)),
            listOf(MedicionGrasa(LAS_1630.plusSeconds(40), 18.5)),
        )

        assertEquals(18.5, pesajes.single().grasaPct)
    }

    @Test
    fun `una grasa 5 minutos despues no se une`() {
        val pesajes = unirPesoYGrasa(
            listOf(MedicionPeso(LAS_1630, 80.0, APP)),
            listOf(MedicionGrasa(LAS_1630.plusSeconds(300), 18.5)),
        )

        assertNull(pesajes.single().grasaPct)
    }

    @Test
    fun `con dos pesos y una grasa, la grasa va solo al peso mas cercano`() {
        val pesajes = unirPesoYGrasa(
            listOf(
                MedicionPeso(LAS_1630, 80.0, APP),
                MedicionPeso(LAS_1630.plusSeconds(60), 80.1, APP),
            ),
            listOf(MedicionGrasa(LAS_1630.plusSeconds(50), 18.5)),
        )

        assertEquals(listOf(null, 18.5), pesajes.map { it.grasaPct })
    }

    @Test
    fun `un peso sin grasa queda con grasa null y origen balanza`() {
        val pesaje = unirPesoYGrasa(listOf(MedicionPeso(LAS_1630, 80.0, APP)), emptyList()).single()

        assertNull(pesaje.grasaPct)
        assertEquals(Origen.BALANZA, pesaje.origen)
        assertEquals(APP, pesaje.app)
    }
}

class ParsearPesoKgTest {

    @Test
    fun `acepta coma y punto decimal`() {
        assertEquals(78.4, parsearPesoKg("78,4"))
        assertEquals(78.4, parsearPesoKg("78.4"))
    }

    @Test
    fun `rechaza fuera de 30 a 300 kg y lo que no es numero`() {
        assertNull(parsearPesoKg("29.9"))
        assertNull(parsearPesoKg("300.1"))
        assertNull(parsearPesoKg("abc"))
    }
}
