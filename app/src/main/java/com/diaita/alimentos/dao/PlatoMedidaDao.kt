package com.diaita.alimentos.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.diaita.alimentos.model.PlatoMedida

@Dao
interface PlatoMedidaDao {
    @Insert
    suspend fun insertar(medidas: List<PlatoMedida>)

    @Query("SELECT * FROM plato_medida ORDER BY id_plato, id_medida")
    suspend fun leer(): List<PlatoMedida>
}
