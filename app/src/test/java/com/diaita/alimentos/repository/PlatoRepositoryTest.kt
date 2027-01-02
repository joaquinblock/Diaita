package com.diaita.alimentos.repository

import com.diaita.alimentos.model.panquequeDeEjemplo
import com.diaita.base.database.crearBaseEnMemoria
import com.diaita.base.enums.AppErrorCode
import com.diaita.base.error.AppResult
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PlatoRepositoryTest {
    private val base = crearBaseEnMemoria()
    private val repository = PlatoRepository(base.platoDao())

    @After
    fun cerrarBase() = base.close()

    @Test
    fun `lo que se guarda se lee igual`() {
        assertEquals(AppResult.Success(Unit), guardarPanqueque())

        assertEquals(AppResult.Success(listOf(panquequeDeEjemplo)), runBlocking { repository.leer() })
    }

    @Test
    fun `la nutricion de un plato sin medidas es exito con null`() {
        guardarPanqueque()

        val nutricion = runBlocking { repository.leerNutricion(panquequeDeEjemplo.idPlato) }

        assertEquals(AppResult.Success(null), nutricion)
    }

    @Test
    fun `un plato repetido devuelve error de base de datos`() {
        guardarPanqueque()

        assertEquals(AppResult.Error(AppErrorCode.ERROR_BASE_DATOS), guardarPanqueque())
    }

    private fun guardarPanqueque() = runBlocking { repository.guardar(listOf(panquequeDeEjemplo)) }
}
