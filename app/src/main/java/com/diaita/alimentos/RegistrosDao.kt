package com.diaita.alimentos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

/** Las consultas de lo que se comió. */
@Dao
interface RegistrosDao {
    @Insert
    suspend fun insertarRegistros(registros: List<Registro>)

    @Insert
    suspend fun insertarMedidas(medidas: List<RegistroMedida>)

    @Query("SELECT * FROM registro ORDER BY id_registro")
    suspend fun leerRegistros(): List<Registro>

    @Query("SELECT * FROM registro_medida ORDER BY id_registro, id_medida")
    suspend fun leerMedidas(): List<RegistroMedida>
}
