package com.diaita.perfil

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.diaita.base.DiaitaDatabase
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

// Robolectric simula Android en la PC; la base es real, en memoria.
@RunWith(RobolectricTestRunner::class)
class PerfilRepositoryTest {
    private val hoy = LocalDate.of(2026, 12, 23)
    private val perfil = Perfil(
        sexo = Sexo.HOMBRE,
        fechaNacimiento = LocalDate.of(2000, 5, 10),
        alturaCm = 178,
        trabajo = Trabajo.EN_MOVIMIENTO,
    )

    private val base = Room
        .inMemoryDatabaseBuilder(RuntimeEnvironment.getApplication(), DiaitaDatabase::class.java)
        .setDriver(BundledSQLiteDriver())
        .build()
    private val repository = PerfilRepository(base.perfilDao())

    @After
    fun cerrarBase() = base.close()

    @Test
    fun `sin perfil cargado, leer devuelve null`() {
        assertNull(leer())
    }

    @Test
    fun `guardar un perfil y leerlo devuelve el mismo`() {
        guardar(perfil)

        assertEquals(perfil, leer())
    }

    @Test
    fun `guardar otra vez pisa el perfil anterior`() {
        val editado = perfil.copy(alturaCm = 180, trabajo = Trabajo.DE_PIE)
        guardar(perfil)

        guardar(editado)

        assertEquals(editado, leer())
    }

    @Test
    fun `una altura fuera de rango lanza la excepción y conserva el perfil guardado`() {
        verificarRechazo(
            perfil.copy(alturaCm = 251),
            mensaje = "La altura tiene que ser un número entero entre 100 y 250 cm",
        )
    }

    @Test
    fun `un menor de 18 lanza la excepción y conserva el perfil guardado`() {
        verificarRechazo(
            perfil.copy(fechaNacimiento = LocalDate.of(2008, 12, 24)),
            mensaje = "Tenés que tener entre 18 y 100 años",
        )
    }

    private fun verificarRechazo(invalido: Perfil, mensaje: String) {
        guardar(perfil)

        val error = assertThrows(PerfilInvalidoException::class.java) { guardar(invalido) }

        assertEquals(mensaje, error.message)
        assertEquals(perfil, leer())
    }

    // Las funciones suspend solo corren dentro de una corrutina: runBlocking abre una y la espera.
    private fun guardar(perfil: Perfil) = runBlocking { repository.guardar(perfil, hoy) }

    private fun leer(): Perfil? = runBlocking { repository.leer() }
}
