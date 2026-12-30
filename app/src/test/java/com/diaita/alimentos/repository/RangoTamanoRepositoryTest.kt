package com.diaita.alimentos.repository

import com.diaita.alimentos.model.RangoTamano
import com.diaita.alimentos.model.huevoDeEjemplo
import com.diaita.alimentos.model.rangoDeEjemplo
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

private const val ID_INEXISTENTE = 99

@RunWith(RobolectricTestRunner::class)
class RangoTamanoRepositoryTest {
    private val base = crearBaseEnMemoria()
    private val repository = RangoTamanoRepository(base.rangoTamanoDao())

    @Before
    fun cargarHuevo() = runBlocking { base.alimentoDao().insertar(listOf(huevoDeEjemplo)) }

    @After
    fun cerrarBase() = base.close()

    @Test
    fun `guarda rangos cerrados, abiertos y de un solo peso`() {
        val validos = listOf(
            rangoDeEjemplo,
            rangoDeEjemplo.copy(idRangoTamano = 2, pesoMinG = null),
            rangoDeEjemplo.copy(idRangoTamano = 3, pesoMaxG = null),
            rangoDeEjemplo.copy(idRangoTamano = 4, pesoMinG = 62.0, pesoMaxG = 62.0),
        )

        assertEquals(AppResult.Success(Unit), guardar(validos))

        assertEquals(AppResult.Success(validos), leer())
    }

    @Test
    fun `los pesos tienen que ser mayores que 0`() {
        verificarRechazo(rangoDeEjemplo.copy(pesoMinG = 0.0), AppErrorCode.RANGO_TAMANO_INVALIDO)
        verificarRechazo(rangoDeEjemplo.copy(pesoMaxG = 0.0), AppErrorCode.RANGO_TAMANO_INVALIDO)
        verificarRechazo(rangoDeEjemplo.copy(pesoMinG = null, pesoMaxG = 0.0), AppErrorCode.RANGO_TAMANO_INVALIDO)
    }

    @Test
    fun `el mínimo no puede pasar al máximo`() {
        verificarRechazo(rangoDeEjemplo.copy(pesoMinG = 63.0), AppErrorCode.RANGO_TAMANO_INVALIDO)
    }

    @Test
    fun `un rango sin ningún peso no es válido`() {
        verificarRechazo(rangoDeEjemplo.copy(pesoMinG = null, pesoMaxG = null), AppErrorCode.RANGO_TAMANO_INVALIDO)
    }

    @Test
    fun `un rango de un alimento que no existe devuelve error de base de datos`() {
        verificarRechazo(rangoDeEjemplo.copy(idAlimento = ID_INEXISTENTE), AppErrorCode.ERROR_BASE_DATOS)
    }

    private fun verificarRechazo(invalido: RangoTamano, codigo: AppErrorCode) {
        assertEquals("$invalido", AppResult.Error(codigo), guardar(listOf(invalido)))
        assertEquals(AppResult.Success(emptyList<RangoTamano>()), leer())
    }

    private fun guardar(rangos: List<RangoTamano>) = runBlocking { repository.guardar(rangos) }

    private fun leer() = runBlocking { repository.leer() }
}
