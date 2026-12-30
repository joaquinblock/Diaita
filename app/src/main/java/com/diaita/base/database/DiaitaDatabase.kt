package com.diaita.base.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.diaita.alimentos.dao.AlimentosDao
import com.diaita.alimentos.dao.PlatosDao
import com.diaita.alimentos.dao.RegistrosDao
import com.diaita.alimentos.dbviews.DiaNutricion
import com.diaita.alimentos.dbviews.MedidaNutricion
import com.diaita.alimentos.dbviews.PlatoNutricion
import com.diaita.alimentos.dbviews.RegistroNutricion
import com.diaita.alimentos.model.Alimento
import com.diaita.alimentos.model.Medida
import com.diaita.alimentos.model.Plato
import com.diaita.alimentos.model.PlatoMedida
import com.diaita.alimentos.model.PlatoMomento
import com.diaita.alimentos.model.RangoTamano
import com.diaita.alimentos.model.Recipiente
import com.diaita.alimentos.model.Registro
import com.diaita.alimentos.model.RegistroMedida
import com.diaita.perfil.dao.PerfilDao
import com.diaita.perfil.model.Perfil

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
