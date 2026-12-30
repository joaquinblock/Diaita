package com.diaita.alimentos.dao

import com.diaita.alimentos.enums.Momento
import com.diaita.alimentos.model.PlatoMedida
import com.diaita.alimentos.model.PlatoMomento
import com.diaita.alimentos.model.huevoDeEjemplo
import com.diaita.alimentos.model.huevoGrandeDeEjemplo
import com.diaita.alimentos.model.panquequeDeEjemplo
import com.diaita.base.database.FK_ROTA
import com.diaita.base.database.crearBaseEnMemoria
import com.diaita.base.database.ejecutar
import com.diaita.base.database.verificarRechazo
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private const val ID_INEXISTENTE = 99

@RunWith(RobolectricTestRunner::class)
class PlatosDaoTest {
    private val dosHuevos = PlatoMedida(idPlato = 1, idMedida = 1, cantidad = 2.0)
    private val enElDesayuno = PlatoMomento(idPlato = 1, momento = Momento.DESAYUNO)
    private val enLaMerienda = PlatoMomento(idPlato = 1, momento = Momento.MERIENDA)

    private val base = crearBaseEnMemoria()

    @Before
    fun cargarHuevoYPanqueque() = runBlocking {
        base.alimentoDao().insertar(listOf(huevoDeEjemplo))
        base.medidaDao().insertar(listOf(huevoGrandeDeEjemplo))
        base.platoDao().insertar(listOf(panquequeDeEjemplo))
    }

    @After
    fun cerrarBase() = base.close()

    @Test
    fun `un plato guarda sus medidas y varios momentos`() {
        insertar(dosHuevos)
        insertar(enElDesayuno)
        insertar(enLaMerienda)

        assertEquals(listOf(panquequeDeEjemplo), runBlocking { base.platoDao().leer() })
        assertEquals(listOf(dosHuevos), leerMedidas())
        assertEquals(listOf(enElDesayuno, enLaMerienda), leerMomentos())
    }

    @Test
    fun `rechaza un slug repetido`() {
        verificarRechazo("UNIQUE constraint failed: plato.slug") {
            runBlocking { base.platoDao().insertar(listOf(panquequeDeEjemplo.copy(idPlato = 2))) }
        }
    }

    @Test
    fun `rechaza la misma medida dos veces en un plato`() {
        insertar(dosHuevos)

        verificarRechazo("UNIQUE constraint failed: plato_medida.id_plato, plato_medida.id_medida") {
            insertar(dosHuevos.copy(cantidad = 3.0))
        }
    }

    @Test
    fun `rechaza el mismo momento dos veces en un plato`() {
        insertar(enElDesayuno)

        verificarRechazo("UNIQUE constraint failed: plato_momento.id_plato, plato_momento.momento") {
            insertar(enElDesayuno)
        }
    }

    @Test
    fun `rechaza un plato o una medida que no existe`() {
        verificarRechazo(FK_ROTA) { insertar(dosHuevos.copy(idPlato = ID_INEXISTENTE)) }
        verificarRechazo(FK_ROTA) { insertar(dosHuevos.copy(idMedida = ID_INEXISTENTE)) }
        verificarRechazo(FK_ROTA) { insertar(enElDesayuno.copy(idPlato = ID_INEXISTENTE)) }
    }

    @Test
    fun `borrar un plato borra sus medidas y sus momentos`() {
        insertar(dosHuevos)
        insertar(enElDesayuno)

        base.ejecutar("DELETE FROM plato WHERE id_plato = 1")

        assertEquals(emptyList<PlatoMedida>(), leerMedidas())
        assertEquals(emptyList<PlatoMomento>(), leerMomentos())
    }

    @Test
    fun `no deja borrar una medida que usa un plato`() {
        insertar(dosHuevos)

        verificarRechazo(FK_ROTA) { base.ejecutar("DELETE FROM medida WHERE id_medida = 1") }
    }

    private fun insertar(medida: PlatoMedida) = runBlocking { base.platoMedidaDao().insertar(listOf(medida)) }

    private fun insertar(momento: PlatoMomento) = runBlocking { base.platoMomentoDao().insertar(listOf(momento)) }

    private fun leerMedidas() = runBlocking { base.platoMedidaDao().leer() }

    private fun leerMomentos() = runBlocking { base.platoMomentoDao().leer() }
}
