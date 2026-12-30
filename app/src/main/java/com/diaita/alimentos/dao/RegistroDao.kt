package com.diaita.alimentos.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.diaita.alimentos.dbviews.DiaNutricion
import com.diaita.alimentos.dbviews.RegistroNutricion
import com.diaita.alimentos.model.Registro
import java.time.LocalDate

@Dao
interface RegistroDao {
    @Insert
    suspend fun insertar(registros: List<Registro>)

    @Query("SELECT * FROM registro ORDER BY id_registro")
    suspend fun leer(): List<Registro>

    /** `null` si el registro no tiene medidas. */
    @Query("SELECT * FROM v_registro_nutricion WHERE id_registro = :idRegistro")
    suspend fun leerNutricion(idRegistro: Int): RegistroNutricion?

    /** `null` si ese día no se registró nada. */
    @Query("SELECT * FROM v_dia_nutricion WHERE fecha = :fecha")
    suspend fun leerNutricionDelDia(fecha: LocalDate): DiaNutricion?
}
