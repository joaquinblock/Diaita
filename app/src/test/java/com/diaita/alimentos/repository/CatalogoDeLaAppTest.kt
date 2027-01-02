package com.diaita.alimentos.repository

import com.diaita.alimentos.loader.leerAlimentos
import com.diaita.alimentos.loader.leerMedidas
import com.diaita.alimentos.loader.leerRangos
import com.diaita.alimentos.loader.leerRecipientes
import com.diaita.base.database.crearBaseEnMemoria
import com.diaita.base.error.AppResult
import java.io.File
import java.io.Reader
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Los CSV que van con la app: un valor fuera de rango se tiene que ver acá y no en el celular. */
@RunWith(RobolectricTestRunner::class)
class CatalogoDeLaAppTest {
    private val base = crearBaseEnMemoria()

    @After
    fun cerrarBase() = base.close()

    @Test
    fun `los cuatro CSV pasan la validacion y se guardan`() = runBlocking {
        val exito = AppResult.Success(Unit)

        assertEquals(exito, AlimentoRepository(base.alimentoDao()).guardar(leerCsv("alimento", ::leerAlimentos)))
        assertEquals(exito, RecipienteRepository(base.recipienteDao()).guardar(leerCsv("recipiente", ::leerRecipientes)))
        assertEquals(exito, MedidaRepository(base.medidaDao()).guardar(leerCsv("medida", ::leerMedidas)))
        assertEquals(exito, RangoTamanoRepository(base.rangoTamanoDao()).guardar(leerCsv("rango_tamano", ::leerRangos)))
    }

    // Los tests corren con app/ como carpeta de trabajo.
    private fun <T> leerCsv(tabla: String, leer: (Reader) -> List<T>): List<T> =
        File("src/main/assets/catalogo/$tabla.csv").reader().use(leer)
}
