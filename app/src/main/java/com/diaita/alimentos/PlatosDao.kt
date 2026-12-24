package com.diaita.alimentos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

/** Las consultas de los platos, con sus medidas y sus momentos. */
@Dao
interface PlatosDao {
    @Insert
    suspend fun insertarPlatos(platos: List<Plato>)

    @Insert
    suspend fun insertarMedidas(medidas: List<PlatoMedida>)

    @Insert
    suspend fun insertarMomentos(momentos: List<PlatoMomento>)

    @Query("SELECT * FROM plato ORDER BY id_plato")
    suspend fun leerPlatos(): List<Plato>

    @Query("SELECT * FROM plato_medida ORDER BY id_plato, id_medida")
    suspend fun leerMedidas(): List<PlatoMedida>

    @Query("SELECT * FROM plato_momento ORDER BY id_plato, momento")
    suspend fun leerMomentos(): List<PlatoMomento>

    /** `null` si el plato no tiene medidas. */
    @Query("SELECT * FROM v_plato_nutricion WHERE id_plato = :idPlato")
    suspend fun leerNutricion(idPlato: Int): PlatoNutricion?
}
