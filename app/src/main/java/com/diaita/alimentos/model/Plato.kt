package com.diaita.alimentos.model

import androidx.room.ColumnInfo
import androidx.room.Entity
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
