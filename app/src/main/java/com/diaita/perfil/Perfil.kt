package com.diaita.perfil

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class Sexo { HOMBRE, MUJER }

/** Qué tan exigente es el trabajo: define el gasto de un día sin entrenar. */
enum class Trabajo { SENTADO, DE_PIE, EN_MOVIMIENTO, PESADO }

private const val ID_UNICO = 1

/** No tiene el peso: cambia seguido y sale de los pesajes (ADR 0007). */
@Entity(tableName = "perfil")
data class Perfil(
    val sexo: Sexo,
    @ColumnInfo(name = "fecha_nacimiento") val fechaNacimiento: LocalDate,
    @ColumnInfo(name = "altura_cm") val alturaCm: Int,
    val trabajo: Trabajo,
    // Siempre el mismo id: guardar de nuevo pisa la única fila.
    @PrimaryKey @ColumnInfo(name = "id_perfil") val idPerfil: Int = ID_UNICO,
)

/** Años cumplidos: quien nació el 24/12/2000 tiene 25 el 23/12/2026. */
fun calcularEdad(fechaNacimiento: LocalDate, hoy: LocalDate): Int =
    ChronoUnit.YEARS.between(fechaNacimiento, hoy).toInt()
