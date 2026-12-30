package com.diaita.alimentos.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.diaita.alimentos.model.PlatoMomento

@Dao
interface PlatoMomentoDao {
    @Insert
    suspend fun insertar(momentos: List<PlatoMomento>)

    @Query("SELECT * FROM plato_momento ORDER BY id_plato, momento")
    suspend fun leer(): List<PlatoMomento>
}
