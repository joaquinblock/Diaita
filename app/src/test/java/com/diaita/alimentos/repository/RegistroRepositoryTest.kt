package com.diaita.alimentos.repository

import com.diaita.alimentos.enums.Momento
import com.diaita.alimentos.model.Registro
import com.diaita.base.database.crearBaseEnMemoria
import com.diaita.base.enums.AppErrorCode
import com.diaita.base.error.AppResult
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RegistroRepositoryTest {
    private val snack = Registro(
        idRegistro = 1,
        fecha = LocalDate.of(2026, 11, 25),
        momento = Momento.SNACK,
        idPlato = null,
    )

    private val base = crearBaseEnMemoria()
    private val repository = RegistroRepository(base.registroDao())

    @After
    fun cerrarBase() = base.close()

    @Test
    fun `lo que se guarda se lee igual`() {
        assertEquals(AppResult.Success(Unit), guardarSnack())

        assertEquals(AppResult.Success(listOf(snack)), runBlocking { repository.leer() })
    }

    @Test
    fun `sin nada registrado, la nutrición es éxito con null`() {
        assertEquals(AppResult.Success(null), runBlocking { repository.leerNutricion(snack.idRegistro) })
        assertEquals(AppResult.Success(null), runBlocking { repository.leerNutricionDelDia(snack.fecha) })
    }

    @Test
    fun `un registro repetido devuelve error de base de datos`() {
        guardarSnack()

        assertEquals(AppResult.Error(AppErrorCode.ERROR_BASE_DATOS), guardarSnack())
    }

    private fun guardarSnack() = runBlocking { repository.guardar(listOf(snack)) }
}
