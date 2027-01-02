package com.diaita.alimentos.repository

import com.diaita.alimentos.model.Alimento
import com.diaita.alimentos.model.claraDeEjemplo
import com.diaita.alimentos.model.huevoDeEjemplo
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
class AlimentoRepositoryTest {
    private val base = crearBaseEnMemoria()
    private val repository = AlimentoRepository(base.alimentoDao())

    @After
    fun cerrarBase() = base.close()

    @Test
    fun `lo que se guarda se lee igual, con sus nutrientes pendientes`() {
        // La clara tiene los azúcares en null.
        assertEquals(AppResult.Success(Unit), guardar(huevoDeEjemplo, claraDeEjemplo))

        assertEquals(AppResult.Success(listOf(huevoDeEjemplo, claraDeEjemplo)), leer())
    }

    @Test
    fun `la cantidad de referencia tiene que ser mayor que 0`() {
        verificarRechazo(huevoDeEjemplo.copy(cantidadReferencia = 0.0), AppErrorCode.CANTIDAD_INVALIDA)
    }

    @Test
    fun `ningun nutriente puede ser negativo`() {
        val invalidos = listOf(
            huevoDeEjemplo.copy(caloriasKcal = -1.0),
            huevoDeEjemplo.copy(proteinasG = -1.0),
            huevoDeEjemplo.copy(grasasG = -1.0),
            huevoDeEjemplo.copy(carbohidratosDisponiblesG = -1.0),
            huevoDeEjemplo.copy(azucaresG = -1.0),
            huevoDeEjemplo.copy(fibraG = -1.0),
        )

        invalidos.forEach { verificarRechazo(it, AppErrorCode.NUTRIENTE_NEGATIVO) }
    }

    @Test
    fun `un alimento repetido devuelve error de base de datos y no guarda ninguno`() {
        val error = AppResult.Error(AppErrorCode.ERROR_BASE_DATOS)

        assertEquals(error, guardar(claraDeEjemplo, huevoDeEjemplo, huevoDeEjemplo))

        assertEquals(AppResult.Success(emptyList<Alimento>()), leer())
    }

    /** Va junto a uno válido, que tampoco se tiene que guardar. */
    private fun verificarRechazo(invalido: Alimento, codigo: AppErrorCode) {
        assertEquals("$invalido", AppResult.Error(codigo), guardar(claraDeEjemplo, invalido))
        assertEquals(AppResult.Success(emptyList<Alimento>()), leer())
    }

    private fun guardar(vararg alimentos: Alimento) = runBlocking { repository.guardar(alimentos.toList()) }

    private fun leer() = runBlocking { repository.leer() }
}
