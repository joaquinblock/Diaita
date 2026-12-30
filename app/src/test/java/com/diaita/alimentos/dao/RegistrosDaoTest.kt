package com.diaita.alimentos.dao

import com.diaita.alimentos.enums.Momento
import com.diaita.alimentos.model.Registro
import com.diaita.alimentos.model.RegistroMedida
import com.diaita.alimentos.model.huevoDeEjemplo
import com.diaita.alimentos.model.huevoGrandeDeEjemplo
import com.diaita.alimentos.model.panquequeDeEjemplo
import com.diaita.base.database.FK_ROTA
import com.diaita.base.database.crearBaseEnMemoria
import com.diaita.base.database.ejecutar
import com.diaita.base.database.verificarRechazo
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
class RegistrosDaoTest {
    private val desayuno = Registro(
        idRegistro = 1,
        fecha = LocalDate.of(2026, 11, 25),
        momento = Momento.DESAYUNO,
        idPlato = 1,
    )
    private val dosHuevos = RegistroMedida(idRegistro = 1, idMedida = 1, cantidad = 2.0)

    private val base = crearBaseEnMemoria()
    private val dao = base.registrosDao()

    @Before
    fun cargarHuevoYPanqueque() = runBlocking {
        base.alimentosDao().insertarAlimentos(listOf(huevoDeEjemplo))
        base.alimentosDao().insertarMedidas(listOf(huevoGrandeDeEjemplo))
        base.platosDao().insertarPlatos(listOf(panquequeDeEjemplo))
    }

    @After
    fun cerrarBase() = base.close()

    @Test
    fun `un registro guarda su fecha, su momento y lo que se comió`() {
        insertar(desayuno)
        insertar(dosHuevos)

        assertEquals(listOf(desayuno), leerRegistros())
        assertEquals(listOf(dosHuevos), leerMedidas())
    }

    @Test
    fun `acepta dos snacks sin plato el mismo día`() {
        val snack = desayuno.copy(momento = Momento.SNACK, idPlato = null)
        val otroSnack = snack.copy(idRegistro = 2)

        insertar(snack)
        insertar(otroSnack)

        assertEquals(listOf(snack, otroSnack), leerRegistros())
    }

    @Test
    fun `borrar el plato deja el registro sin plato y con lo que se comió`() {
        insertar(desayuno)
        insertar(dosHuevos)

        base.ejecutar("DELETE FROM plato WHERE id_plato = 1")

        assertEquals(listOf(desayuno.copy(idPlato = null)), leerRegistros())
        assertEquals(listOf(dosHuevos), leerMedidas())
    }

    @Test
    fun `borrar un registro borra sus medidas`() {
        insertar(desayuno)
        insertar(dosHuevos)

        base.ejecutar("DELETE FROM registro WHERE id_registro = 1")

        assertEquals(emptyList<RegistroMedida>(), leerMedidas())
    }

    @Test
    fun `no deja borrar una medida que ya se comió`() {
        insertar(desayuno)
        insertar(dosHuevos)

        verificarRechazo(FK_ROTA) { base.ejecutar("DELETE FROM medida WHERE id_medida = 1") }
    }

    @Test
    fun `rechaza la misma medida dos veces en un registro`() {
        insertar(desayuno)
        insertar(dosHuevos)

        verificarRechazo("UNIQUE constraint failed: registro_medida.id_registro, registro_medida.id_medida") {
            insertar(dosHuevos.copy(cantidad = 3.0))
        }
    }

    @Test
    fun `rechaza un plato, un registro o una medida que no existe`() {
        insertar(desayuno)

        verificarRechazo(FK_ROTA) { insertar(desayuno.copy(idRegistro = 2, idPlato = ID_INEXISTENTE)) }
        verificarRechazo(FK_ROTA) { insertar(dosHuevos.copy(idRegistro = ID_INEXISTENTE)) }
        verificarRechazo(FK_ROTA) { insertar(dosHuevos.copy(idMedida = ID_INEXISTENTE)) }
    }

    private fun insertar(registro: Registro) = runBlocking { dao.insertarRegistros(listOf(registro)) }

    private fun insertar(medida: RegistroMedida) = runBlocking { dao.insertarMedidas(listOf(medida)) }

    private fun leerRegistros() = runBlocking { dao.leerRegistros() }

    private fun leerMedidas() = runBlocking { dao.leerMedidas() }
}
