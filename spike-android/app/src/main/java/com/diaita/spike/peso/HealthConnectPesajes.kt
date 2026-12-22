package com.diaita.spike.peso

import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.BodyFatRecord
import androidx.health.connect.client.records.WeightRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.Duration
import java.time.Instant

/** Lee de Health Connect los pesajes que escribe la app de cualquier balanza. */
class HealthConnectPesajes(private val client: HealthConnectClient) {

    suspend fun tienePermisos(): Boolean =
        client.permissionController.getGrantedPermissions().containsAll(PERMISOS)

    // Sin pageToken: Health Connect devuelve hasta 1000 registros por página y 30 días son
    // unos 30. La app real, con más historia, tiene que paginar.
    suspend fun leerDesde(desde: Duration): List<Pesaje> {
        val filtro = TimeRangeFilter.after(Instant.now().minus(desde))
        val pesos = client.readRecords(ReadRecordsRequest(WeightRecord::class, filtro))
            .records.map {
                MedicionPeso(it.time, it.weight.inKilograms, it.metadata.dataOrigin.packageName)
            }
        val grasas = client.readRecords(ReadRecordsRequest(BodyFatRecord::class, filtro))
            .records.map { MedicionGrasa(it.time, it.percentage.value) }
        return unirPesoYGrasa(pesos, grasas)
    }

    companion object {
        // Solo los que la app usa: Google Play revisa cada permiso declarado.
        val PERMISOS = setOf(
            HealthPermission.getReadPermission(WeightRecord::class),
            HealthPermission.getReadPermission(BodyFatRecord::class),
        )
    }
}
