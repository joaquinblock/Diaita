package com.diaita.alimentos.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.diaita.alimentos.model.RegistroMedida

@Dao
interface RegistroMedidaDao {
    @Insert
    suspend fun insertar(medidas: List<RegistroMedida>)

    @Query("SELECT * FROM registro_medida ORDER BY id_registro, id_medida")
    suspend fun leer(): List<RegistroMedida>
}
