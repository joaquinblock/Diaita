package com.diaita.alimentos.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.diaita.alimentos.model.Alimento

@Dao
interface AlimentoDao {
    @Insert
    suspend fun insertar(alimentos: List<Alimento>)

    @Query("SELECT * FROM alimento ORDER BY id_alimento")
    suspend fun leer(): List<Alimento>
}
