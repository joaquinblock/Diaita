package com.diaita.alimentos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

/** Las consultas de las tablas de comida. */
@Dao
interface AlimentosDao {
    @Insert
    suspend fun insertarAlimentos(alimentos: List<Alimento>)

    @Insert
    suspend fun insertarRecipientes(recipientes: List<Recipiente>)

    @Insert
    suspend fun insertarMedidas(medidas: List<Medida>)

    @Query("SELECT * FROM alimento ORDER BY id_alimento")
    suspend fun leerAlimentos(): List<Alimento>

    @Query("SELECT * FROM recipiente ORDER BY id_recipiente")
    suspend fun leerRecipientes(): List<Recipiente>

    @Query("SELECT * FROM medida ORDER BY id_medida")
    suspend fun leerMedidas(): List<Medida>
}
