package com.diaita.alimentos.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.diaita.alimentos.model.Recipiente

@Dao
interface RecipienteDao {
    @Insert
    suspend fun insertar(recipientes: List<Recipiente>)

    @Query("SELECT * FROM recipiente ORDER BY id_recipiente")
    suspend fun leer(): List<Recipiente>
}
