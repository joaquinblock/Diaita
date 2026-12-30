package com.diaita.alimentos.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import com.diaita.alimentos.enums.Momento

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
