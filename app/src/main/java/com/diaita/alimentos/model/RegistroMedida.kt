package com.diaita.alimentos.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/** Cuánto se comió esa vez. Se copia del plato: cambiar el plato después no cambia el historial. */
@Entity(
    tableName = "registro_medida",
    primaryKeys = ["id_registro", "id_medida"],
    // Borrar el registro borra sus filas; una medida que ya se comió no se puede borrar.
    foreignKeys = [
        ForeignKey(
            entity = Registro::class,
            parentColumns = ["id_registro"],
            childColumns = ["id_registro"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = Medida::class,
            parentColumns = ["id_medida"],
            childColumns = ["id_medida"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [Index("id_medida")],
)
data class RegistroMedida(
    @ColumnInfo(name = "id_registro") val idRegistro: Int,
    @ColumnInfo(name = "id_medida") val idMedida: Int,
    val cantidad: Double,
) {
    init {
        require(cantidad > 0) { "cantidad tiene que ser mayor que 0: $cantidad" }
    }
}
