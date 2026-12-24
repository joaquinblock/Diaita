package com.diaita.alimentos

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Un conjunto de medidas con nombre: una comida, una bebida o las dos juntas (ADR 0003). */
@Entity(tableName = "plato", indices = [Index("slug", unique = true)])
data class Plato(
    @PrimaryKey @ColumnInfo(name = "id_plato") val idPlato: Int,
    val slug: String,
    val nombre: String,
    val nota: String?,
)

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

/** En qué momentos se come un plato: una fila por cada uno. */
@Entity(
    tableName = "plato_momento",
    primaryKeys = ["id_plato", "momento"],
    foreignKeys = [
        ForeignKey(
            entity = Plato::class,
            parentColumns = ["id_plato"],
            childColumns = ["id_plato"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class PlatoMomento(
    @ColumnInfo(name = "id_plato") val idPlato: Int,
    val momento: Momento,
)
