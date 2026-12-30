package com.diaita.perfil.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.diaita.perfil.model.Perfil

/** Las consultas de la tabla `perfil`. Para guardar se usa `PerfilRepository`, que valida antes. */
@Dao
interface PerfilDao {
    @Query("SELECT * FROM perfil")
    suspend fun leer(): Perfil?

    // Upsert: inserta la fila, o la actualiza si ya existe.
    @Upsert
    suspend fun guardar(perfil: Perfil)
}
