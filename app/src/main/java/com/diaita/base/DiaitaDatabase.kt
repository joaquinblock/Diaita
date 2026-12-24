package com.diaita.base

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.diaita.alimentos.Alimento
import com.diaita.alimentos.AlimentosDao
import com.diaita.alimentos.DiaNutricion
import com.diaita.alimentos.Medida
import com.diaita.alimentos.MedidaNutricion
import com.diaita.alimentos.Plato
import com.diaita.alimentos.PlatoMedida
import com.diaita.alimentos.PlatoMomento
import com.diaita.alimentos.PlatoNutricion
import com.diaita.alimentos.PlatosDao
import com.diaita.alimentos.RangoTamano
import com.diaita.alimentos.Recipiente
import com.diaita.alimentos.Registro
import com.diaita.alimentos.RegistroMedida
import com.diaita.alimentos.RegistroNutricion
import com.diaita.alimentos.RegistrosDao
import com.diaita.perfil.Perfil
import com.diaita.perfil.PerfilDao
import java.time.LocalDate

/** La base de la app: cada tabla nueva se suma en `entities`. */
@Database(
    entities = [
        Perfil::class,
        Alimento::class,
        Recipiente::class,
        Medida::class,
        RangoTamano::class,
        Plato::class,
        PlatoMedida::class,
        PlatoMomento::class,
        Registro::class,
        RegistroMedida::class,
    ],
    views = [
        MedidaNutricion::class,
        PlatoNutricion::class,
        RegistroNutricion::class,
        DiaNutricion::class,
    ],
    version = 1,
    exportSchema = false,
)
@TypeConverters(FechaConverter::class)
abstract class DiaitaDatabase : RoomDatabase() {
    abstract fun perfilDao(): PerfilDao

    abstract fun alimentosDao(): AlimentosDao

    abstract fun platosDao(): PlatosDao

    abstract fun registrosDao(): RegistrosDao
}

/** SQLite no tiene tipo fecha: se guarda como texto, por ejemplo "2000-12-24". */
class FechaConverter {
    @TypeConverter
    fun toTexto(fecha: LocalDate): String = fecha.toString()

    @TypeConverter
    fun toFecha(texto: String): LocalDate = LocalDate.parse(texto)
}
