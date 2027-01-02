package com.diaita.alimentos.repository

import com.diaita.alimentos.model.Medida
import com.diaita.alimentos.model.huevoDeEjemplo
import com.diaita.alimentos.model.huevoGrandeDeEjemplo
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
class MedidaRepositoryTest {
    private val base = crearBaseEnMemoria()
    private val repository = MedidaRepository(base.medidaDao())

    @Before
    fun cargarHuevo() = runBlocking { base.alimentoDao().insertar(listOf(huevoDeEjemplo)) }

    @After
    fun cerrarBase() = base.close()

    @Test
    fun `lo que se guarda se lee igual`() {
        verificarGuardado(huevoGrandeDeEjemplo)
    }

    @Test
    fun `la cantidad tiene que ser mayor que 0`() {
        verificarRechazo(huevoGrandeDeEjemplo.copy(cantidad = 0.0), AppErrorCode.CANTIDAD_INVALIDA)
    }

    @Test
    fun `el factor comestible no puede ser 0 ni pasar de 1`() {
        for (factor in listOf(0.0, 1.01)) {
            verificarRechazo(
                huevoGrandeDeEjemplo.copy(factorComestible = factor),
                AppErrorCode.FACTOR_COMESTIBLE_INVALIDO,
            )
        }
    }

    @Test
    fun `un factor comestible de 1 es valido`() {
        verificarGuardado(huevoGrandeDeEjemplo.copy(factorComestible = 1.0))
    }

    @Test
    fun `una medida de un alimento que no existe devuelve error de base de datos`() {
        verificarRechazo(huevoGrandeDeEjemplo.copy(idAlimento = ID_INEXISTENTE), AppErrorCode.ERROR_BASE_DATOS)
    }

    private fun verificarGuardado(valida: Medida) {
        assertEquals(AppResult.Success(Unit), guardar(valida))
        assertEquals(AppResult.Success(listOf(valida)), leer())
    }

    private fun verificarRechazo(invalida: Medida, codigo: AppErrorCode) {
        assertEquals("$invalida", AppResult.Error(codigo), guardar(invalida))
        assertEquals(AppResult.Success(emptyList<Medida>()), leer())
    }

    private fun guardar(medida: Medida) = runBlocking { repository.guardar(listOf(medida)) }

    private fun leer() = runBlocking { repository.leer() }
}
