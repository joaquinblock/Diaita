package com.diaita.perfil.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.diaita.perfil.constants.ID_PERFIL
import com.diaita.perfil.enums.Sexo
import com.diaita.perfil.enums.Trabajo
import java.time.LocalDate

/** No tiene el peso: cambia seguido y sale de los pesajes (ADR 0007). */
@Entity(tableName = "perfil")
data class Perfil(
    val sexo: Sexo,
    @ColumnInfo(name = "fecha_nacimiento") val fechaNacimiento: LocalDate,
    @ColumnInfo(name = "altura_cm") val alturaCm: Int,
    val trabajo: Trabajo,
    // Siempre el mismo id: guardar de nuevo pisa la única fila.
    @PrimaryKey @ColumnInfo(name = "id_perfil") val idPerfil: Int = ID_PERFIL,
)
