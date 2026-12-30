package com.diaita.alimentos.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Una porción de un alimento, por ejemplo "Huevo grande entero": 80 g, de los que se come el 88 %. */
@Entity(
    tableName = "medida",
    // RESTRICT: no se puede borrar un alimento o un recipiente que tiene medidas.
    foreignKeys = [
        ForeignKey(
            entity = Alimento::class,
            parentColumns = ["id_alimento"],
            childColumns = ["id_alimento"],
            onDelete = ForeignKey.RESTRICT,
        ),
        ForeignKey(
            entity = Recipiente::class,
            parentColumns = ["id_recipiente"],
            childColumns = ["id_recipiente"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    // Room pide un índice por cada FK: sin él, borrar un alimento recorre toda la tabla.
    indices = [Index("slug", unique = true), Index("id_alimento"), Index("id_recipiente")],
)
data class Medida(
    @PrimaryKey @ColumnInfo(name = "id_medida") val idMedida: Int,
    val slug: String,
    @ColumnInfo(name = "id_alimento") val idAlimento: Int,
    // El huevo y la fruta no usan recipiente.
    @ColumnInfo(name = "id_recipiente") val idRecipiente: Int?,
    val nombre: String,
    val cantidad: Double,
    // La parte que se come de lo que se pesa: 1 si ya es neto.
    @ColumnInfo(name = "factor_comestible") val factorComestible: Double,
    val verificada: Boolean,
) {
    init {
        require(cantidad > 0) { "cantidad tiene que ser mayor que 0: $cantidad" }
        require(factorComestible > 0 && factorComestible <= 1) {
            "factor_comestible tiene que ser mayor que 0 y hasta 1: $factorComestible"
        }
    }
}
