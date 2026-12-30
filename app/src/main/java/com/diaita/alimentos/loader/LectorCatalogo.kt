package com.diaita.alimentos.loader

import com.diaita.alimentos.enums.Categoria
import com.diaita.alimentos.enums.UnidadBase
import com.diaita.alimentos.model.Alimento
import com.diaita.alimentos.model.Medida
import com.diaita.alimentos.model.RangoTamano
import com.diaita.alimentos.model.Recipiente
import java.io.Reader
import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVRecord

fun leerAlimentos(csv: Reader): List<Alimento> = leerFilas("alimento", csv) {
    Alimento(
        idAlimento = entero("id_alimento"),
        slug = texto("slug"),
        nombre = texto("nombre"),
        categoria = Categoria.valueOf(texto("categoria").uppercase()),
        descripcion = textoOpcional("descripcion"),
        cantidadReferencia = decimal("cantidad_referencia"),
        unidadBase = UnidadBase.valueOf(texto("unidad_base").uppercase()),
        baseReferencia = textoOpcional("base_referencia"),
        caloriasKcal = decimalOpcional("calorias_kcal"),
        proteinasG = decimalOpcional("proteinas_g"),
        grasasG = decimalOpcional("grasas_g"),
        carbohidratosDisponiblesG = decimalOpcional("carbohidratos_disponibles_g"),
        azucaresG = decimalOpcional("azucares_g"),
        fibraG = decimalOpcional("fibra_g"),
        fuente = textoOpcional("fuente"),
        fuenteRef = textoOpcional("fuente_ref"),
    )
}

fun leerRecipientes(csv: Reader): List<Recipiente> = leerFilas("recipiente", csv) {
    Recipiente(
        idRecipiente = entero("id_recipiente"),
        slug = texto("slug"),
        nombre = texto("nombre"),
        capacidadMl = decimal("capacidad_ml"),
    )
}

fun leerMedidas(csv: Reader): List<Medida> = leerFilas("medida", csv) {
    Medida(
        idMedida = entero("id_medida"),
        slug = texto("slug"),
        idAlimento = entero("id_alimento"),
        idRecipiente = textoOpcional("id_recipiente")?.toInt(),
        nombre = texto("nombre"),
        cantidad = decimal("cantidad"),
        factorComestible = decimal("factor_comestible"),
        // Strict: solo acepta "true" o "false"; toBoolean tomaría un "si" como false.
        verificada = texto("verificada").toBooleanStrict(),
    )
}

fun leerRangos(csv: Reader): List<RangoTamano> = leerFilas("rango_tamano", csv) {
    RangoTamano(
        idRangoTamano = entero("id_rango_tamano"),
        idAlimento = entero("id_alimento"),
        nombre = texto("nombre"),
        pesoMinG = decimalOpcional("peso_min_g"),
        pesoMaxG = decimalOpcional("peso_max_g"),
        fuente = textoOpcional("fuente"),
    )
}

// La primera fila trae los nombres de las columnas.
private val FORMATO = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).get()

private fun <T> leerFilas(tabla: String, csv: Reader, crear: CSVRecord.() -> T): List<T> =
    FORMATO.parse(csv).use { filas ->
        filas.map { fila ->
            try {
                fila.crear()
            } catch (error: IllegalArgumentException) {
                // recordNumber no cuenta el encabezado; con el +1 coincide con la línea del archivo.
                throw FilaInvalidaException(tabla, fila.recordNumber + 1, error)
            }
        }
    }

private fun CSVRecord.textoOpcional(columna: String): String? = get(columna).ifEmpty { null }

private fun CSVRecord.texto(columna: String): String =
    requireNotNull(textoOpcional(columna)) { "falta $columna" }

private fun CSVRecord.entero(columna: String): Int = texto(columna).toInt()

private fun CSVRecord.decimal(columna: String): Double = texto(columna).toDouble()

private fun CSVRecord.decimalOpcional(columna: String): Double? = textoOpcional(columna)?.toDouble()
