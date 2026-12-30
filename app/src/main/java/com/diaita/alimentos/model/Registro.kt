package com.diaita.alimentos.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.diaita.alimentos.enums.Momento
import java.time.LocalDate

/** Algo que se comió. Puede haber varios en el mismo momento del día, por ejemplo dos snacks (ADR 0003). */
@Entity(
    tableName = "registro",
    // SET NULL: borrar el plato no borra lo que se comió.
    foreignKeys = [
        ForeignKey(
            entity = Plato::class,
            parentColumns = ["id_plato"],
            childColumns = ["id_plato"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("id_plato")],
)
data class Registro(
    @PrimaryKey @ColumnInfo(name = "id_registro") val idRegistro: Int,
    val fecha: LocalDate,
    val momento: Momento,
    // Lo que se come suelto, como un alfajor, no tiene plato.
    @ColumnInfo(name = "id_plato") val idPlato: Int?,
)
