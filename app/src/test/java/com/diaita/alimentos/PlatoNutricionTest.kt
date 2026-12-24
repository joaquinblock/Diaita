package com.diaita.alimentos

import com.diaita.base.crearBaseEnMemoria
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private const val UN_DECIMAL = 0.05

/** Los valores esperados son los de `vista_plato_calculado.csv`, a un decimal. */
@RunWith(RobolectricTestRunner::class)
class PlatoNutricionTest {
    private val clara = huevoDeEjemplo.copy(
        idAlimento = 2,
        slug = "clara-huevo",
        caloriasKcal = 52.0,
        proteinasG = 10.7,
        grasasG = 0.0,
        carbohidratosDisponiblesG = 2.36,
        azucaresG = null,
        fibraG = 0.0,
    )
    private val banana = huevoDeEjemplo.copy(
        idAlimento = 5,
        slug = "banana",
        caloriasKcal = 89.0,
        proteinasG = 1.09,
        grasasG = 0.33,
        carbohidratosDisponiblesG = 20.24,
        azucaresG = 12.23,
        fibraG = 2.6,
    )
    private val avena = huevoDeEjemplo.copy(
        idAlimento = 6,
        slug = "avena",
        caloriasKcal = 350.0,
        proteinasG = 13.0,
        grasasG = 8.0,
        carbohidratosDisponiblesG = 56.67,
        azucaresG = 1.0,
        fibraG = 11.0,
    )

    private val claraGrande = huevoGrandeDeEjemplo.copy(
        idMedida = 3,
        slug = "clara-grande",
        idAlimento = 2,
        factorComestible = 0.58,
    )
    private val bananaConCascara = huevoGrandeDeEjemplo.copy(
        idMedida = 8,
        slug = "banana-con-cascara",
        idAlimento = 5,
        cantidad = 172.0,
        factorComestible = 0.64,
    )
    private val tazaDeAvena = huevoGrandeDeEjemplo.copy(
        idMedida = 12,
        slug = "taza-de-avena",
        idAlimento = 6,
        factorComestible = 1.0,
    )

    private val base = crearBaseEnMemoria()
    private val dao = base.platosDao()

    @After
    fun cerrarBase() = base.close()

    @Test
    fun `panqueque de 4 huevos`() {
        cargarCatalogo()
        armarPlato(huevoGrandeDeEjemplo to 4.0)

        verificarNutricion(281.6, Nutrientes(402.7, 35.4, 26.8, 2.0, 1.0, 0.0))
    }

    @Test
    fun `panqueque con banana, con los azúcares de la clara pendientes`() {
        cargarCatalogo()
        armarPlato(huevoGrandeDeEjemplo to 2.0, claraGrande to 2.0, bananaConCascara to 1.0)

        verificarNutricion(343.7, Nutrientes(347.6, 28.8, 13.8, 25.5, 14.0, 2.9))
    }

    @Test
    fun `panqueque Quaker, con media taza de avena`() {
        cargarCatalogo()
        armarPlato(huevoGrandeDeEjemplo to 2.0, tazaDeAvena to 0.5, bananaConCascara to 1.0)

        verificarNutricion(290.9, Nutrientes(439.3, 24.1, 17.0, 46.0, 14.4, 7.3))
    }

    @Test
    fun `un nutriente pendiente en todo el plato queda en null, no en 0`() {
        cargarCatalogo()
        armarPlato(claraGrande to 2.0)

        assertNull(leerNutricion()?.nutrientes?.azucaresG)
    }

    @Test
    fun `con todos los nutrientes pendientes igual se sabe el peso`() {
        val sinDatos = huevoDeEjemplo.copy(
            caloriasKcal = null,
            proteinasG = null,
            grasasG = null,
            carbohidratosDisponiblesG = null,
            azucaresG = null,
            fibraG = null,
        )
        cargar(listOf(sinDatos), listOf(huevoGrandeDeEjemplo))
        armarPlato(huevoGrandeDeEjemplo to 1.0)

        val nutricion = checkNotNull(leerNutricion())

        assertEquals(70.4, nutricion.pesoNeto, UN_DECIMAL)
        assertEquals(Nutrientes(null, null, null, null, null, null), nutricion.nutrientes)
    }

    @Test
    fun `un plato sin medidas no tiene nutrición`() {
        armarPlato()

        assertNull(leerNutricion())
    }

    private fun cargarCatalogo() = cargar(
        listOf(huevoDeEjemplo, clara, banana, avena),
        listOf(huevoGrandeDeEjemplo, claraGrande, bananaConCascara, tazaDeAvena),
    )

    private fun cargar(alimentos: List<Alimento>, medidas: List<Medida>) = runBlocking {
        base.alimentosDao().insertarAlimentos(alimentos)
        base.alimentosDao().insertarMedidas(medidas)
    }

    private fun armarPlato(vararg partes: Pair<Medida, Double>) = runBlocking {
        val idPlato = panquequeDeEjemplo.idPlato
        dao.insertarPlatos(listOf(panquequeDeEjemplo))
        dao.insertarMedidas(partes.map { (medida, cantidad) -> PlatoMedida(idPlato, medida.idMedida, cantidad) })
    }

    private fun leerNutricion() = runBlocking { dao.leerNutricion(panquequeDeEjemplo.idPlato) }

    private fun verificarNutricion(pesoNeto: Double, esperados: Nutrientes) {
        val nutricion = checkNotNull(leerNutricion())
        val calculados = nutricion.nutrientes

        assertEquals("peso", pesoNeto, nutricion.pesoNeto, UN_DECIMAL)
        verificar("calorías", esperados.caloriasKcal, calculados.caloriasKcal)
        verificar("proteínas", esperados.proteinasG, calculados.proteinasG)
        verificar("grasas", esperados.grasasG, calculados.grasasG)
        verificar("carbohidratos", esperados.carbohidratosDisponiblesG, calculados.carbohidratosDisponiblesG)
        verificar("azúcares", esperados.azucaresG, calculados.azucaresG)
        verificar("fibra", esperados.fibraG, calculados.fibraG)
    }

    private fun verificar(nutriente: String, esperado: Double?, calculado: Double?) =
        assertEquals(nutriente, checkNotNull(esperado), checkNotNull(calculado), UN_DECIMAL)
}
