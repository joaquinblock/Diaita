package com.diaita.alimentos.repository

import android.util.Log
import androidx.sqlite.SQLiteException
import com.diaita.alimentos.dao.PlatoMomentoDao
import com.diaita.alimentos.model.PlatoMomento
import com.diaita.base.enums.AppErrorCode
import com.diaita.base.error.AppResult

private const val TAG = "PlatoMomentoRepository"

class PlatoMomentoRepository(private val dao: PlatoMomentoDao) {
    suspend fun leer(): AppResult<List<PlatoMomento>> =
        try {
            AppResult.Success(dao.leer())
        } catch (e: SQLiteException) {
            Log.e(TAG, "No se pudieron leer los momentos de los platos", e)
            AppResult.Error(AppErrorCode.ERROR_BASE_DATOS)
        }

    /** Se guardan todos o ninguno. */
    suspend fun guardar(momentos: List<PlatoMomento>): AppResult<Unit> =
        try {
            dao.insertar(momentos)
            AppResult.Success(Unit)
        } catch (e: SQLiteException) {
            Log.e(TAG, "No se pudieron guardar los momentos de los platos", e)
            AppResult.Error(AppErrorCode.ERROR_BASE_DATOS)
        }
}
