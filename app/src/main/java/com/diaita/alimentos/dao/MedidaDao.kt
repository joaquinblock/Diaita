package com.diaita.alimentos.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.diaita.alimentos.model.Medida

@Dao
interface MedidaDao {
    @Insert
    suspend fun insertar(medidas: List<Medida>)

    @Query("SELECT * FROM medida ORDER BY id_medida")
    suspend fun leer(): List<Medida>
}
