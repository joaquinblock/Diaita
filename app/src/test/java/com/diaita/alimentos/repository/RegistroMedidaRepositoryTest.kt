package com.diaita.alimentos.repository

import com.diaita.alimentos.enums.Momento
import com.diaita.alimentos.model.Registro
import com.diaita.alimentos.model.RegistroMedida
import com.diaita.alimentos.model.huevoDeEjemplo
import com.diaita.alimentos.model.huevoGrandeDeEjemplo
import com.diaita.base.database.crearBaseEnMemoria
import com.diaita.base.enums.AppErrorCode
import com.diaita.base.error.AppResult
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private const val ID_INEXISTENTE = 99

@RunWith(RobolectricTestRunner::class)
class RegistroMedidaRepositoryTest {
    private val dosHuevos = RegistroMedida(idRegistro = 1, idMedida = 1, cantidad = 2.0)

    private val base = crearBaseEnMemoria()
    private val repository = RegistroMedidaRepository(base.registroMedidaDao())

    @Before
    fun cargarHuevoYDesayuno() = runBlocking {
        base.alimentoDao().insertar(listOf(huevoDeEjemplo))
        base.medidaDao().insertar(listOf(huevoGrandeDeEjemplo))
        base.registroDao().insertar(listOf(Registro(1, LocalDate.of(2026, 11, 25), Momento.DESAYUNO, idPlato = null)))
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

        assertEquals(AppResult.Success(emptyList<RegistroMedida>()), leer())
    }

    @Test
    fun `una medida que no existe devuelve error de base de datos`() {
        assertEquals(AppResult.Error(AppErrorCode.ERROR_BASE_DATOS), guardar(dosHuevos.copy(idMedida = ID_INEXISTENTE)))
    }

    private fun guardar(medida: RegistroMedida) = runBlocking { repository.guardar(listOf(medida)) }

    private fun leer() = runBlocking { repository.leer() }
}
