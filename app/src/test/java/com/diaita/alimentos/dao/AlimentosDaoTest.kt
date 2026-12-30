package com.diaita.alimentos.dao

import com.diaita.alimentos.loader.leerAlimentos
import com.diaita.alimentos.loader.leerMedidas
import com.diaita.alimentos.loader.leerRangos
import com.diaita.alimentos.loader.leerRecipientes
import com.diaita.alimentos.model.Alimento
import com.diaita.alimentos.model.Medida
import com.diaita.alimentos.model.RangoTamano
import com.diaita.alimentos.model.Recipiente
import com.diaita.alimentos.model.huevoDeEjemplo
import com.diaita.alimentos.model.huevoGrandeDeEjemplo
import com.diaita.alimentos.model.rangoDeEjemplo
import com.diaita.alimentos.model.tazaDeEjemplo
import com.diaita.base.database.FK_ROTA
import com.diaita.base.database.crearBaseEnMemoria
import com.diaita.base.database.ejecutar
import com.diaita.base.database.verificarRechazo
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private const val ID_INEXISTENTE = 99

@RunWith(RobolectricTestRunner::class)
class AlimentosDaoTest {
    private val medidaConTaza = huevoGrandeDeEjemplo.copy(idMedida = 2, slug = "otra", idRecipiente = 1)

    private val base = crearBaseEnMemoria()

    @After
    fun cerrarBase() = base.close()

    @Test
    fun `lo que se inserta se lee igual`() {
        insertar(huevoDeEjemplo)
        insertar(tazaDeEjemplo)
        insertar(huevoGrandeDeEjemplo)
        insertar(medidaConTaza)

        assertEquals(listOf(huevoDeEjemplo), runBlocking { base.alimentoDao().leer() })
        assertEquals(listOf(tazaDeEjemplo), runBlocking { base.recipienteDao().leer() })
        assertEquals(listOf(huevoGrandeDeEjemplo, medidaConTaza), runBlocking { base.medidaDao().leer() })
    }

    @Test
    fun `los nutrientes pendientes quedan en null, no en 0`() {
        val pendiente = huevoDeEjemplo.copy(
            caloriasKcal = null,
            proteinasG = null,
            grasasG = null,
            carbohidratosDisponiblesG = null,
            azucaresG = null,
            fibraG = null,
        )

        insertar(pendiente)

        assertEquals(listOf(pendiente), runBlocking { base.alimentoDao().leer() })
    }

    @Test
    fun `rechaza un slug repetido en cada tabla`() {
        insertar(huevoDeEjemplo)
        insertar(tazaDeEjemplo)
        insertar(huevoGrandeDeEjemplo)

        verificarRechazo("UNIQUE constraint failed: alimento.slug") { insertar(huevoDeEjemplo.copy(idAlimento = 2)) }
        verificarRechazo("UNIQUE constraint failed: recipiente.slug") { insertar(tazaDeEjemplo.copy(idRecipiente = 2)) }
        verificarRechazo("UNIQUE constraint failed: medida.slug") { insertar(huevoGrandeDeEjemplo.copy(idMedida = 2)) }
    }

    @Test
    fun `rechaza una medida de un alimento o un recipiente que no existe`() {
        insertar(huevoDeEjemplo)

        verificarRechazo(FK_ROTA) { insertar(huevoGrandeDeEjemplo.copy(idAlimento = ID_INEXISTENTE)) }
        verificarRechazo(FK_ROTA) { insertar(huevoGrandeDeEjemplo.copy(idRecipiente = ID_INEXISTENTE)) }
    }

    @Test
    fun `no deja borrar un alimento ni un recipiente que tienen medidas`() {
        insertar(huevoDeEjemplo)
        insertar(tazaDeEjemplo)
        insertar(medidaConTaza)

        verificarRechazo(FK_ROTA) { base.ejecutar("DELETE FROM alimento WHERE id_alimento = 1") }
        verificarRechazo(FK_ROTA) { base.ejecutar("DELETE FROM recipiente WHERE id_recipiente = 1") }
    }

    @Test
    fun `guarda rangos cerrados y abiertos`() {
        val abierto = rangoDeEjemplo.copy(idRangoTamano = 2, pesoMinG = 62.0, pesoMaxG = null)
        insertar(huevoDeEjemplo)

        insertar(rangoDeEjemplo)
        insertar(abierto)

        assertEquals(listOf(rangoDeEjemplo, abierto), runBlocking { base.rangoTamanoDao().leer() })
    }

    @Test
    fun `rechaza un rango de un alimento que no existe`() {
        verificarRechazo(FK_ROTA) { insertar(rangoDeEjemplo.copy(idAlimento = ID_INEXISTENTE)) }
    }

    @Test
    fun `borrar un alimento borra sus rangos`() {
        insertar(huevoDeEjemplo)
        insertar(rangoDeEjemplo)

        base.ejecutar("DELETE FROM alimento WHERE id_alimento = 1")

        assertEquals(emptyList<RangoTamano>(), runBlocking { base.rangoTamanoDao().leer() })
    }

    private fun insertar(alimento: Alimento) = runBlocking { base.alimentoDao().insertar(listOf(alimento)) }

    private fun insertar(recipiente: Recipiente) = runBlocking { base.recipienteDao().insertar(listOf(recipiente)) }

    private fun insertar(medida: Medida) = runBlocking { base.medidaDao().insertar(listOf(medida)) }

    private fun insertar(rango: RangoTamano) = runBlocking { base.rangoTamanoDao().insertar(listOf(rango)) }
}
