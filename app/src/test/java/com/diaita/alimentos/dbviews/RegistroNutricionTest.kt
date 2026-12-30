package com.diaita.alimentos.dbviews

import com.diaita.alimentos.enums.Momento
import com.diaita.alimentos.enums.UnidadBase
import com.diaita.alimentos.model.Medida
import com.diaita.alimentos.model.PlatoMedida
import com.diaita.alimentos.model.Registro
import com.diaita.alimentos.model.RegistroMedida
import com.diaita.alimentos.model.bananaConCascaraDeEjemplo
import com.diaita.alimentos.model.bananaDeEjemplo
import com.diaita.alimentos.model.claraDeEjemplo
import com.diaita.alimentos.model.claraGrandeDeEjemplo
import com.diaita.alimentos.model.huevoDeEjemplo
import com.diaita.alimentos.model.huevoGrandeDeEjemplo
import com.diaita.alimentos.model.panquequeDeEjemplo
import com.diaita.base.database.crearBaseEnMemoria
import com.diaita.base.database.ejecutar
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private const val UN_DECIMAL = 0.05

// 80 g × 0,88 × 143 kcal cada 100 g. Sin redondear, porque un test lo duplica.
private const val KCAL_DE_UN_HUEVO = 100.672

@RunWith(RobolectricTestRunner::class)
class RegistroNutricionTest {
    private val hoy = LocalDate.of(2026, 11, 25)
    private val leche = huevoDeEjemplo.copy(
        idAlimento = 7,
        slug = "leche",
        unidadBase = UnidadBase.ML,
        caloriasKcal = 42.0,
        proteinasG = 5.2,
        grasasG = 0.0,
        carbohidratosDisponiblesG = 4.6,
        azucaresG = 4.6,
        fibraG = 0.0,
    )
    private val tazaDeLeche = huevoGrandeDeEjemplo.copy(
        idMedida = 14,
        slug = "taza-de-leche",
        idAlimento = 7,
        cantidad = 370.0,
        factorComestible = 1.0,
    )

    private val base = crearBaseEnMemoria()

    @Before
    fun cargarCatalogo() = runBlocking {
        base.alimentoDao().insertar(listOf(huevoDeEjemplo, claraDeEjemplo, bananaDeEjemplo, leche))
        base.medidaDao().insertar(
            listOf(huevoGrandeDeEjemplo, claraGrandeDeEjemplo, bananaConCascaraDeEjemplo, tazaDeLeche),
        )
    }

    @After
    fun cerrarBase() = base.close()

    @Test
    fun `el panqueque con banana y una taza de leche suman 503 kcal, en el registro y en el día`() {
        anotar(
            1,
            hoy,
            huevoGrandeDeEjemplo to 2.0,
            claraGrandeDeEjemplo to 2.0,
            bananaConCascaraDeEjemplo to 1.0,
            tazaDeLeche to 1.0,
        )

        assertEquals(503.0, checkNotNull(leerRegistro(1)?.caloriasKcal), UN_DECIMAL)
        verificarCaloriasDelDia(503.0, hoy)
    }

    @Test
    fun `el día suma sus registros y no los de otra fecha`() {
        val ayer = hoy.minusDays(1)
        anotar(1, hoy, huevoGrandeDeEjemplo to 1.0)
        anotar(2, hoy, huevoGrandeDeEjemplo to 1.0)
        anotar(3, ayer, huevoGrandeDeEjemplo to 1.0)

        verificarCaloriasDelDia(2 * KCAL_DE_UN_HUEVO, hoy)
        verificarCaloriasDelDia(KCAL_DE_UN_HUEVO, ayer)
    }

    @Test
    fun `cambiar el plato no cambia lo que ya se comió`() {
        runBlocking {
            base.platoDao().insertar(listOf(panquequeDeEjemplo))
            base.platoMedidaDao().insertar(listOf(PlatoMedida(idPlato = 1, idMedida = 1, cantidad = 1.0)))
        }
        anotar(1, hoy, huevoGrandeDeEjemplo to 1.0, idPlato = 1)

        base.ejecutar("UPDATE plato_medida SET cantidad = 10 WHERE id_plato = 1")

        verificarCaloriasDelDia(KCAL_DE_UN_HUEVO, hoy)
    }

    @Test
    fun `un nutriente pendiente en todo el registro queda en null, y el día suma los demás`() {
        anotar(1, hoy, claraGrandeDeEjemplo to 1.0)
        anotar(2, hoy, tazaDeLeche to 1.0)

        assertNull(leerRegistro(1)?.azucaresG)
        // 370 ml de leche a 4,6 g cada 100 ml.
        assertEquals(17.0, checkNotNull(leerDia(hoy)?.azucaresG), UN_DECIMAL)
    }

    @Test
    fun `un día sin registros no tiene nutrición`() {
        assertNull(leerDia(hoy))
    }

    private fun anotar(
        idRegistro: Int,
        fecha: LocalDate,
        vararg partes: Pair<Medida, Double>,
        idPlato: Int? = null,
    ) = runBlocking {
        base.registroDao().insertar(listOf(Registro(idRegistro, fecha, Momento.DESAYUNO, idPlato)))
        base.registroMedidaDao().insertar(
            partes.map { (medida, cantidad) -> RegistroMedida(idRegistro, medida.idMedida, cantidad) },
        )
    }

    private fun leerRegistro(idRegistro: Int) = runBlocking { base.registroDao().leerNutricion(idRegistro)?.nutrientes }

    private fun leerDia(fecha: LocalDate) = runBlocking { base.registroDao().leerNutricionDelDia(fecha)?.nutrientes }

    private fun verificarCaloriasDelDia(esperadas: Double, fecha: LocalDate) =
        assertEquals(esperadas, checkNotNull(leerDia(fecha)?.caloriasKcal), UN_DECIMAL)
}
