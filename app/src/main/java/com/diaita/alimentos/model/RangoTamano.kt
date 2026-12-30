package com.diaita.alimentos.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** La talla de lo que se mide por unidad, por ejemplo un huevo "Grande (N° 2)": de 54 a 62 g. */
@Entity(
    tableName = "rango_tamano",
    // CASCADE: los rangos son parte del alimento y se borran con él.
    foreignKeys = [
        ForeignKey(
            entity = Alimento::class,
            parentColumns = ["id_alimento"],
            childColumns = ["id_alimento"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("id_alimento")],
)
data class RangoTamano(
    @PrimaryKey @ColumnInfo(name = "id_rango_tamano") val idRangoTamano: Int,
    @ColumnInfo(name = "id_alimento") val idAlimento: Int,
    val nombre: String,
    // Un rango abierto (el más chico o el más grande) tiene un solo peso.
    @ColumnInfo(name = "peso_min_g") val pesoMinG: Double?,
    @ColumnInfo(name = "peso_max_g") val pesoMaxG: Double?,
    val fuente: String?,
) {
    init {
        require(pesoMinG != null || pesoMaxG != null) { "el rango necesita peso_min_g o peso_max_g" }
        require(pesoMinG == null || pesoMinG > 0) { "peso_min_g tiene que ser mayor que 0: $pesoMinG" }
        require(pesoMaxG == null || pesoMaxG > 0) { "peso_max_g tiene que ser mayor que 0: $pesoMaxG" }
        require(pesoMinG == null || pesoMaxG == null || pesoMinG <= pesoMaxG) {
            "peso_min_g no puede ser mayor que peso_max_g: $pesoMinG y $pesoMaxG"
        }
    }
}
