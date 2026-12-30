package com.diaita.alimentos.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "recipiente", indices = [Index("slug", unique = true)])
data class Recipiente(
    @PrimaryKey @ColumnInfo(name = "id_recipiente") val idRecipiente: Int,
    val slug: String,
    val nombre: String,
    @ColumnInfo(name = "capacidad_ml") val capacidadMl: Double,
) {
    init {
        require(capacidadMl > 0) { "capacidad_ml tiene que ser mayor que 0: $capacidadMl" }
    }
}
