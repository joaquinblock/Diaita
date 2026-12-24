package com.diaita.base

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.diaita.alimentos.Alimento
import com.diaita.alimentos.AlimentosDao
import com.diaita.alimentos.Medida
import com.diaita.alimentos.Recipiente
import com.diaita.perfil.Perfil
import com.diaita.perfil.PerfilDao
import java.time.LocalDate

/** La base de la app: cada tabla nueva se suma en `entities`. */
@Database(
    entities = [Perfil::class, Alimento::class, Recipiente::class, Medida::class],
    version = 1,
    exportSchema = false,
)
@TypeConverters(FechaConverter::class)
abstract class DiaitaDatabase : RoomDatabase() {
    abstract fun perfilDao(): PerfilDao

    abstract fun alimentosDao(): AlimentosDao
}

/** SQLite no tiene tipo fecha: se guarda como texto, por ejemplo "2000-12-24". */
class FechaConverter {
    @TypeConverter
    fun toTexto(fecha: LocalDate): String = fecha.toString()

    @TypeConverter
    fun toFecha(texto: String): LocalDate = LocalDate.parse(texto)
}
