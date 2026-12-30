package com.diaita.alimentos.repository

import com.diaita.alimentos.model.PlatoMedida
import com.diaita.alimentos.model.huevoDeEjemplo
import com.diaita.alimentos.model.huevoGrandeDeEjemplo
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

private const val ID_INEXISTENTE = 99

@RunWith(RobolectricTestRunner::class)
class PlatoMedidaRepositoryTest {
    private val dosHuevos = PlatoMedida(idPlato = 1, idMedida = 1, cantidad = 2.0)

    private val base = crearBaseEnMemoria()
    private val repository = PlatoMedidaRepository(base.platoMedidaDao())

    @Before
    fun cargarHuevoYPanqueque() = runBlocking {
        base.alimentoDao().insertar(listOf(huevoDeEjemplo))
        base.medidaDao().insertar(listOf(huevoGrandeDeEjemplo))
        base.platoDao().insertar(listOf(panquequeDeEjemplo))
    }

    @After
    fun cerrarBase() = base.close()

    @Test
    fun `lo que se guarda se lee igual`() {
        assertEquals(AppResult.Success(Unit), guardar(dosHuevos))

        assertEquals(AppResult.Success(listOf(dosHuevos)), leer())
    }

    @Test
    fun `la cantidad tiene que ser mayor que 0`() {
        assertEquals(AppResult.Error(AppErrorCode.CANTIDAD_INVALIDA), guardar(dosHuevos.copy(cantidad = 0.0)))

        assertEquals(AppResult.Success(emptyList<PlatoMedida>()), leer())
    }

    @Test
    fun `una medida que no existe devuelve error de base de datos`() {
        assertEquals(AppResult.Error(AppErrorCode.ERROR_BASE_DATOS), guardar(dosHuevos.copy(idMedida = ID_INEXISTENTE)))
    }

    private fun guardar(medida: PlatoMedida) = runBlocking { repository.guardar(listOf(medida)) }

    private fun leer() = runBlocking { repository.leer() }
}
