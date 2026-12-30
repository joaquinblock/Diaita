package com.diaita.alimentos.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/** Qué medidas lleva un plato y cuántas de cada una, por ejemplo 2 huevos grandes. */
@Entity(
    tableName = "plato_medida",
    primaryKeys = ["id_plato", "id_medida"],
    // Borrar el plato borra sus filas; una medida que usa algún plato no se puede borrar.
    foreignKeys = [
        ForeignKey(
            entity = Plato::class,
            parentColumns = ["id_plato"],
            childColumns = ["id_plato"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = Medida::class,
            parentColumns = ["id_medida"],
            childColumns = ["id_medida"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    // id_plato no lo necesita: es la primera columna de la clave, que ya es un índice.
    indices = [Index("id_medida")],
)
data class PlatoMedida(
    @ColumnInfo(name = "id_plato") val idPlato: Int,
    @ColumnInfo(name = "id_medida") val idMedida: Int,
    val cantidad: Double,
) {
    init {
        require(cantidad > 0) { "cantidad tiene que ser mayor que 0: $cantidad" }
    }
}
