package com.diaita.alimentos.loader

import com.diaita.alimentos.model.huevoDeEjemplo
import com.diaita.alimentos.model.huevoGrandeDeEjemplo
import com.diaita.alimentos.model.rangoDeEjemplo
import com.diaita.alimentos.model.tazaDeEjemplo
import java.io.File
import java.io.Reader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

private const val COLUMNAS_DE_MEDIDA =
    "id_medida,slug,id_alimento,id_recipiente,nombre,cantidad,factor_comestible,verificada"
private const val MEDIDA_VALIDA = "1,huevo-grande,1,,Huevo grande,80,0.88,true"

class LectorCatalogoTest {
    @Test
    fun `lee el catálogo completo de la app`() {
        assertEquals(59, leerCatalogo("alimento", ::leerAlimentos).size)
        assertEquals(11, leerCatalogo("recipiente", ::leerRecipientes).size)
        assertEquals(46, leerCatalogo("medida", ::leerMedidas).size)
        assertEquals(21, leerCatalogo("rango_tamano", ::leerRangos).size)
    }

    @Test
    fun `cada columna va a su campo`() {
        assertEquals(huevoDeEjemplo, leerCatalogo("alimento", ::leerAlimentos).first())
        assertEquals(tazaDeEjemplo, leerCatalogo("recipiente", ::leerRecipientes).first())
        assertEquals(huevoGrandeDeEjemplo, leerCatalogo("medida", ::leerMedidas).first())
        assertEquals(rangoDeEjemplo.copy(idRangoTamano = 3), leerCatalogo("rango_tamano", ::leerRangos)[2])
    }

    @Test
    fun `un nutriente vacío queda en null, no en 0`() {
        val clara = leerCatalogo("alimento", ::leerAlimentos).single { it.slug == "clara-huevo" }

        assertNull(clara.azucaresG)
        assertEquals(0.0, clara.grasasG)
    }

    @Test
    fun `una coma entre comillas es parte del texto`() {
        val leche = leerCatalogo("alimento", ::leerAlimentos).single { it.slug == "leche-protein-la-serenisima" }

        assertEquals("Descremada, + proteína, reducida en lactosa.", leche.descripcion)
    }

    @Test
    fun `un valor fuera de rango dice la tabla, la fila y el motivo`() {
        verificarError(
            "medida.csv, fila 3: cantidad tiene que ser mayor que 0: 0.0",
            MEDIDA_VALIDA,
            "2,otra,1,,Otra,0,1,true",
        )
    }

    @Test
    fun `un dato obligatorio vacío dice cuál falta`() {
        verificarError("medida.csv, fila 2: falta nombre", "1,huevo-grande,1,,,80,0.88,true")
    }

    @Test
    fun `un número o un booleano mal escrito dice la fila`() {
        verificarError("medida.csv, fila 2:", "1,huevo-grande,1,,Huevo grande,ochenta,0.88,true")
        verificarError("medida.csv, fila 2:", "1,huevo-grande,1,,Huevo grande,80,0.88,si")
    }

    @Test
    fun `una categoría que no existe dice la fila`() {
        val csv = """
            id_alimento,slug,nombre,categoria
            1,flan,Flan,postre
        """.trimIndent()

        val error = assertThrows(FilaInvalidaException::class.java) { leerAlimentos(csv.reader()) }

        assertTrue(error.message.orEmpty().startsWith("alimento.csv, fila 2:"))
    }

    // Los tests corren con app/ como carpeta de trabajo.
    private fun <T> leerCatalogo(tabla: String, leer: (Reader) -> List<T>): List<T> =
        File("src/main/assets/catalogo/$tabla.csv").reader().use(leer)

    private fun verificarError(mensaje: String, vararg filas: String) {
        val csv = (listOf(COLUMNAS_DE_MEDIDA) + filas).joinToString("\n")

        val error = assertThrows(FilaInvalidaException::class.java) { leerMedidas(csv.reader()) }

        assertTrue("el error fue: ${error.message}", error.message.orEmpty().startsWith(mensaje))
    }
}
