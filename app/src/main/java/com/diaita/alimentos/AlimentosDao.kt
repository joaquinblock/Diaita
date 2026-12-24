package com.diaita.alimentos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

/** Las consultas del catálogo: qué alimentos hay y cómo se miden. */
@Dao
interface AlimentosDao {
    @Insert
    suspend fun insertarAlimentos(alimentos: List<Alimento>)

    @Insert
    suspend fun insertarRangos(rangos: List<RangoTamano>)

    @Query("SELECT * FROM rango_tamano ORDER BY id_rango_tamano")
    suspend fun leerRangos(): List<RangoTamano>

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
