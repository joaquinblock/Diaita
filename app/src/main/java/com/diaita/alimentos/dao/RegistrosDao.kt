package com.diaita.alimentos.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.diaita.alimentos.dbviews.DiaNutricion
import com.diaita.alimentos.dbviews.RegistroNutricion
import com.diaita.alimentos.model.Registro
import com.diaita.alimentos.model.RegistroMedida
import java.time.LocalDate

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

    /** `null` si el registro no tiene medidas. */
    @Query("SELECT * FROM v_registro_nutricion WHERE id_registro = :idRegistro")
    suspend fun leerNutricion(idRegistro: Int): RegistroNutricion?

    /** `null` si ese día no se registró nada. */
    @Query("SELECT * FROM v_dia_nutricion WHERE fecha = :fecha")
    suspend fun leerNutricionDelDia(fecha: LocalDate): DiaNutricion?
}
