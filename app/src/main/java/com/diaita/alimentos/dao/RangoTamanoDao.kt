package com.diaita.alimentos.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.diaita.alimentos.model.RangoTamano

@Dao
interface RangoTamanoDao {
    @Insert
    suspend fun insertar(rangos: List<RangoTamano>)

    @Query("SELECT * FROM rango_tamano ORDER BY id_rango_tamano")
    suspend fun leer(): List<RangoTamano>
}
