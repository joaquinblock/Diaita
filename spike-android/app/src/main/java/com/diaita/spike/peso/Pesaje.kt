package com.diaita.spike.peso

import java.time.Duration
import java.time.Instant

enum class Origen { MANUAL, BALANZA }

/** Un pesaje de la lista. `app` es el paquete que lo escribió en Health Connect (null si es manual). */
data class Pesaje(
    val momento: Instant,
    val pesoKg: Double,
    val grasaPct: Double?,
    val origen: Origen,
    val app: String?,
)

data class MedicionPeso(val momento: Instant, val pesoKg: Double, val app: String)

data class MedicionGrasa(val momento: Instant, val grasaPct: Double)

// El mismo rango que la tabla perfil (CHECK peso_kg BETWEEN 30 AND 300).
val RANGO_PESO_KG = 30.0..300.0

// Cada balanza escribe el peso y la grasa como registros separados, a veces con segundos de diferencia.
val TOLERANCIA_PESO_GRASA: Duration = Duration.ofMinutes(2)

/** "78,4" o "78.4" → 78.4; null si no es un número o está fuera de rango. */
fun parsearPesoKg(texto: String): Double? =
    texto.replace(',', '.').toDoubleOrNull()?.takeIf { it in RANGO_PESO_KG }

/** Cada grasa va al peso más cercano dentro de la tolerancia, y a uno solo. */
fun unirPesoYGrasa(
    pesos: List<MedicionPeso>,
    grasas: List<MedicionGrasa>,
    tolerancia: Duration = TOLERANCIA_PESO_GRASA,
): List<Pesaje> {
    val grasaPorPeso = grasas.mapNotNull { grasa ->
        pesos.filter { distancia(it.momento, grasa.momento) <= tolerancia }
            .minByOrNull { distancia(it.momento, grasa.momento) }
            ?.let { peso -> peso to grasa.grasaPct }
    }.toMap()
    return pesos.map { peso ->
        Pesaje(peso.momento, peso.pesoKg, grasaPorPeso[peso], Origen.BALANZA, peso.app)
    }
}

private fun distancia(a: Instant, b: Instant): Duration = Duration.between(a, b).abs()
