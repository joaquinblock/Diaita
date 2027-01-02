package com.diaita.perfil.repository

import androidx.sqlite.SQLiteException
import com.diaita.base.database.crearBaseEnMemoria
import com.diaita.base.enums.AppErrorCode
import com.diaita.base.error.AppResult
import com.diaita.perfil.dao.PerfilDao
import com.diaita.perfil.enums.Sexo
import com.diaita.perfil.enums.Trabajo
import com.diaita.perfil.model.Perfil
import java.time.LocalDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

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

    private val base = crearBaseEnMemoria()
    private val repository = PerfilRepository(base.perfilDao())

    @After
    fun cerrarBase() = base.close()

    @Test
    fun `sin perfil cargado, leer devuelve exito con null`() {
        assertEquals(AppResult.Success(null), leer())
    }

    @Test
    fun `guardar un perfil y leerlo devuelve el mismo`() {
        verificarGuardado(perfil)
    }

    @Test
    fun `guardar otra vez pisa el perfil anterior`() {
        guardar(perfil)

        verificarGuardado(perfil.copy(alturaCm = 180, trabajo = Trabajo.DE_PIE))
    }

    @Test
    fun `cumplir 18 hoy es valido`() {
        verificarGuardado(nacidoEl(LocalDate.of(2008, 12, 23)))
    }

    @Test
    fun `cumplir 18 maniana todavia no es valido`() {
        verificarRechazo(nacidoEl(LocalDate.of(2008, 12, 24)), AppErrorCode.EDAD_INVALIDA)
    }

    @Test
    fun `tener 100 anios es valido hasta el dia antes de cumplir 101`() {
        verificarGuardado(nacidoEl(LocalDate.of(1925, 12, 24)))
    }

    @Test
    fun `cumplir 101 hoy no es valido`() {
        verificarRechazo(nacidoEl(LocalDate.of(1925, 12, 23)), AppErrorCode.EDAD_INVALIDA)
    }

    @Test
    fun `una fecha futura no es valida`() {
        verificarRechazo(nacidoEl(LocalDate.of(2050, 1, 1)), AppErrorCode.EDAD_INVALIDA)
    }

    @Test
    fun `los limites de altura, 100 y 250 cm, son validos`() {
        verificarGuardado(perfil.copy(alturaCm = 100))
        verificarGuardado(perfil.copy(alturaCm = 250))
    }

    @Test
    fun `una altura fuera de los limites no es valida`() {
        for (alturaCm in listOf(-1, 0, 99, 251)) {
            verificarRechazo(perfil.copy(alturaCm = alturaCm), AppErrorCode.ALTURA_INVALIDA)
        }
    }

    @Test
    fun `si la base falla, leer y guardar devuelven error de base de datos`() {
        val repository = PerfilRepository(DaoQueLanza(SQLiteException("disco lleno")))
        val error = AppResult.Error(AppErrorCode.ERROR_BASE_DATOS)

        assertEquals(error, runBlocking { repository.leer() })
        assertEquals(error, runBlocking { repository.guardar(perfil, hoy) })
    }

    @Test
    fun `la cancelacion de la corrutina no se convierte en un error`() {
        val repository = PerfilRepository(DaoQueLanza(CancellationException("pantalla cerrada")))

        assertThrows(CancellationException::class.java) { runBlocking { repository.leer() } }
        assertThrows(CancellationException::class.java) { runBlocking { repository.guardar(perfil, hoy) } }
    }

    private fun nacidoEl(fecha: LocalDate) = perfil.copy(fechaNacimiento = fecha)

    private fun verificarGuardado(valido: Perfil) {
        assertEquals(AppResult.Success(Unit), guardar(valido))
        assertEquals(AppResult.Success(valido), leer())
    }

    /** Además del código, verifica que el perfil que ya estaba guardado no cambie. */
    private fun verificarRechazo(invalido: Perfil, codigo: AppErrorCode) {
        guardar(perfil)

        assertEquals("$invalido", AppResult.Error(codigo), guardar(invalido))
        assertEquals(AppResult.Success(perfil), leer())
    }

    // Las funciones suspend solo corren dentro de una corrutina: runBlocking abre una y la espera.
    private fun guardar(perfil: Perfil) = runBlocking { repository.guardar(perfil, hoy) }

    private fun leer() = runBlocking { repository.leer() }
}

/** Una base real no falla a pedido: este DAO lanza siempre `falla`. */
private class DaoQueLanza(private val falla: Exception) : PerfilDao {
    override suspend fun leer(): Perfil? = throw falla

    override suspend fun guardar(perfil: Perfil) = throw falla
}
