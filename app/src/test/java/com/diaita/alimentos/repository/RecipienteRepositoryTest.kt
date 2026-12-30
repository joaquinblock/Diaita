package com.diaita.alimentos.repository

import com.diaita.alimentos.model.Recipiente
import com.diaita.alimentos.model.tazaDeEjemplo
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
class RecipienteRepositoryTest {
    private val base = crearBaseEnMemoria()
    private val repository = RecipienteRepository(base.recipienteDao())

    @After
    fun cerrarBase() = base.close()

    @Test
    fun `lo que se guarda se lee igual`() {
        assertEquals(AppResult.Success(Unit), guardar(tazaDeEjemplo))

        assertEquals(AppResult.Success(listOf(tazaDeEjemplo)), leer())
    }

    @Test
    fun `la capacidad tiene que ser mayor que 0`() {
        val error = AppResult.Error(AppErrorCode.CAPACIDAD_INVALIDA)

        assertEquals(error, guardar(tazaDeEjemplo.copy(capacidadMl = 0.0)))

        assertEquals(AppResult.Success(emptyList<Recipiente>()), leer())
    }

    @Test
    fun `un recipiente repetido devuelve error de base de datos`() {
        guardar(tazaDeEjemplo)

        assertEquals(AppResult.Error(AppErrorCode.ERROR_BASE_DATOS), guardar(tazaDeEjemplo))
    }

    private fun guardar(recipiente: Recipiente) = runBlocking { repository.guardar(listOf(recipiente)) }

    private fun leer() = runBlocking { repository.leer() }
}
