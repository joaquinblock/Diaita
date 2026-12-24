package com.diaita.alimentos

import androidx.room.Room
import androidx.room.execSQL
import androidx.room.useWriterConnection
import androidx.sqlite.SQLiteException
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.diaita.base.DiaitaDatabase
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

private const val FK_ROTA = "FOREIGN KEY constraint failed"
private const val ID_INEXISTENTE = 99

@RunWith(RobolectricTestRunner::class)
class AlimentosDaoTest {
    private val medidaConTaza = huevoGrandeDeEjemplo.copy(idMedida = 2, slug = "otra", idRecipiente = 1)

    private val base = Room
        .inMemoryDatabaseBuilder(RuntimeEnvironment.getApplication(), DiaitaDatabase::class.java)
        .setDriver(BundledSQLiteDriver())
        .build()
    private val dao = base.alimentosDao()

    @After
    fun cerrarBase() = base.close()

    @Test
    fun `lo que se inserta se lee igual`() {
        insertar(huevoDeEjemplo)
        insertar(tazaDeEjemplo)
        insertar(huevoGrandeDeEjemplo)
        insertar(medidaConTaza)

        assertEquals(listOf(huevoDeEjemplo), runBlocking { dao.leerAlimentos() })
        assertEquals(listOf(tazaDeEjemplo), runBlocking { dao.leerRecipientes() })
        assertEquals(listOf(huevoGrandeDeEjemplo, medidaConTaza), runBlocking { dao.leerMedidas() })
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

        assertEquals(listOf(pendiente), runBlocking { dao.leerAlimentos() })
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

        verificarRechazo(FK_ROTA) { ejecutar("DELETE FROM alimento WHERE id_alimento = 1") }
        verificarRechazo(FK_ROTA) { ejecutar("DELETE FROM recipiente WHERE id_recipiente = 1") }
    }

    private fun insertar(alimento: Alimento) = runBlocking { dao.insertarAlimentos(listOf(alimento)) }

    private fun insertar(recipiente: Recipiente) = runBlocking { dao.insertarRecipientes(listOf(recipiente)) }

    private fun insertar(medida: Medida) = runBlocking { dao.insertarMedidas(listOf(medida)) }

    private fun ejecutar(sql: String) = runBlocking { base.useWriterConnection { it.execSQL(sql) } }

    private fun verificarRechazo(mensaje: String, accion: () -> Unit) {
        val error = assertThrows(SQLiteException::class.java) { accion() }

        assertTrue("el error fue: ${error.message}", error.message.orEmpty().contains(mensaje))
    }
}
