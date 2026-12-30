package com.diaita.base.database

import androidx.room.TypeConverter
import java.time.LocalDate

/** SQLite no tiene tipo fecha: se guarda como texto, por ejemplo "2000-12-24". */
class FechaConverter {
    @TypeConverter
    fun toTexto(fecha: LocalDate): String = fecha.toString()

    @TypeConverter
    fun toFecha(texto: String): LocalDate = LocalDate.parse(texto)
}
