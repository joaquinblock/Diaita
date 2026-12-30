package com.diaita.alimentos.repository

import android.util.Log
import androidx.sqlite.SQLiteException
import com.diaita.alimentos.dao.RecipienteDao
import com.diaita.alimentos.model.Recipiente
import com.diaita.base.enums.AppErrorCode
import com.diaita.base.error.AppResult

private const val TAG = "RecipienteRepository"

class RecipienteRepository(private val dao: RecipienteDao) {
    suspend fun leer(): AppResult<List<Recipiente>> =
        try {
            AppResult.Success(dao.leer())
        } catch (e: SQLiteException) {
            Log.e(TAG, "No se pudieron leer los recipientes", e)
            AppResult.Error(AppErrorCode.ERROR_BASE_DATOS)
        }

    /** Se guardan todos o ninguno. */
    suspend fun guardar(recipientes: List<Recipiente>): AppResult<Unit> {
        if (recipientes.any { it.capacidadMl <= 0 }) return AppResult.Error(AppErrorCode.CAPACIDAD_INVALIDA)

        return try {
            dao.insertar(recipientes)
            AppResult.Success(Unit)
        } catch (e: SQLiteException) {
            Log.e(TAG, "No se pudieron guardar los recipientes", e)
            AppResult.Error(AppErrorCode.ERROR_BASE_DATOS)
        }
    }
}
