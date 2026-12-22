package com.diaita.spike.peso

import java.time.Duration
import java.time.Instant

enum class EstadoBalanza { NO_INSTALADA, SIN_PERMISO, CONECTADA }

// Sin el permiso de historial, Health Connect no deja leer más de 30 días atrás.
private val DIAS_A_LEER: Duration = Duration.ofDays(30)

/**
 * Une los pesajes de la balanza con los cargados a mano. `balanza` es null cuando
 * Health Connect no está disponible. Los manuales viven en memoria: es un spike.
 */
class PesoRepository(private val balanza: HealthConnectPesajes?) {
    private val manuales = mutableListOf<Pesaje>()

    suspend fun estadoBalanza(): EstadoBalanza = when {
        balanza == null -> EstadoBalanza.NO_INSTALADA
        !balanza.tienePermisos() -> EstadoBalanza.SIN_PERMISO
        else -> EstadoBalanza.CONECTADA
    }

    suspend fun pesajes(): List<Pesaje> {
        val deBalanza = if (estadoBalanza() == EstadoBalanza.CONECTADA) {
            balanza?.leerDesde(DIAS_A_LEER).orEmpty()
        } else {
            emptyList()
        }
        return (deBalanza + manuales).sortedByDescending { it.momento }
    }

    fun cargarManual(pesoKg: Double) {
        manuales += Pesaje(Instant.now(), pesoKg, grasaPct = null, Origen.MANUAL, app = null)
    }
}
