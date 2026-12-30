package com.diaita.alimentos.repository

import com.diaita.alimentos.enums.Momento
import com.diaita.alimentos.model.PlatoMomento
import com.diaita.alimentos.model.panquequeDeEjemplo
import com.diaita.base.database.crearBaseEnMemoria
import com.diaita.base.enums.AppErrorCode
import com.diaita.base.error.AppResult
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PlatoMomentoRepositoryTest {
    private val enElDesayuno = PlatoMomento(idPlato = 1, momento = Momento.DESAYUNO)

    private val base = crearBaseEnMemoria()
    private val repository = PlatoMomentoRepository(base.platoMomentoDao())

    @Before
    fun cargarPanqueque() = runBlocking { base.platoDao().insertar(listOf(panquequeDeEjemplo)) }

    @After
    fun cerrarBase() = base.close()

    @Test
    fun `lo que se guarda se lee igual`() {
        assertEquals(AppResult.Success(Unit), guardarDesayuno())

        assertEquals(AppResult.Success(listOf(enElDesayuno)), runBlocking { repository.leer() })
    }

    @Test
    fun `un momento repetido devuelve error de base de datos`() {
        guardarDesayuno()

        assertEquals(AppResult.Error(AppErrorCode.ERROR_BASE_DATOS), guardarDesayuno())
    }

    private fun guardarDesayuno() = runBlocking { repository.guardar(listOf(enElDesayuno)) }
}
