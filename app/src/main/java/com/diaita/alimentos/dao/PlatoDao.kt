package com.diaita.alimentos.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.diaita.alimentos.dbviews.PlatoNutricion
import com.diaita.alimentos.model.Plato

@Dao
interface PlatoDao {
    @Insert
    suspend fun insertar(platos: List<Plato>)

    @Query("SELECT * FROM plato ORDER BY id_plato")
    suspend fun leer(): List<Plato>

    /** `null` si el plato no tiene medidas. */
    @Query("SELECT * FROM v_plato_nutricion WHERE id_plato = :idPlato")
    suspend fun leerNutricion(idPlato: Int): PlatoNutricion?
}
