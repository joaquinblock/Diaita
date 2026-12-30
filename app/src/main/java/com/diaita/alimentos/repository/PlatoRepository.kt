package com.diaita.alimentos.repository

import android.util.Log
import androidx.sqlite.SQLiteException
import com.diaita.alimentos.dao.PlatoDao
import com.diaita.alimentos.dbviews.PlatoNutricion
import com.diaita.alimentos.model.Plato
import com.diaita.base.enums.AppErrorCode
import com.diaita.base.error.AppResult

private const val TAG = "PlatoRepository"

class PlatoRepository(private val dao: PlatoDao) {
    suspend fun leer(): AppResult<List<Plato>> =
        try {
            AppResult.Success(dao.leer())
        } catch (e: SQLiteException) {
            Log.e(TAG, "No se pudieron leer los platos", e)
            AppResult.Error(AppErrorCode.ERROR_BASE_DATOS)
        }

    /** `Success(null)` si el plato no tiene medidas. */
    suspend fun leerNutricion(idPlato: Int): AppResult<PlatoNutricion?> =
        try {
            AppResult.Success(dao.leerNutricion(idPlato))
        } catch (e: SQLiteException) {
            Log.e(TAG, "No se pudo leer la nutrición del plato $idPlato", e)
            AppResult.Error(AppErrorCode.ERROR_BASE_DATOS)
        }

    /** Se guardan todos o ninguno. */
    suspend fun guardar(platos: List<Plato>): AppResult<Unit> =
        try {
            dao.insertar(platos)
            AppResult.Success(Unit)
        } catch (e: SQLiteException) {
            Log.e(TAG, "No se pudieron guardar los platos", e)
            AppResult.Error(AppErrorCode.ERROR_BASE_DATOS)
        }
}
