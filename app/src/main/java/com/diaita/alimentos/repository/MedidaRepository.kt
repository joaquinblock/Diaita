package com.diaita.alimentos.repository

import android.util.Log
import androidx.sqlite.SQLiteException
import com.diaita.alimentos.dao.MedidaDao
import com.diaita.alimentos.model.Medida
import com.diaita.base.enums.AppErrorCode
import com.diaita.base.error.AppResult

private const val TAG = "MedidaRepository"

class MedidaRepository(private val dao: MedidaDao) {
    suspend fun leer(): AppResult<List<Medida>> =
        try {
            AppResult.Success(dao.leer())
        } catch (e: SQLiteException) {
            Log.e(TAG, "No se pudieron leer las medidas", e)
            AppResult.Error(AppErrorCode.ERROR_BASE_DATOS)
        }

    /** Se guardan todas o ninguna. */
    suspend fun guardar(medidas: List<Medida>): AppResult<Unit> {
        if (medidas.any { it.cantidad <= 0 }) return AppResult.Error(AppErrorCode.CANTIDAD_INVALIDA)
        if (medidas.any { it.factorComestible <= 0 || it.factorComestible > 1 }) {
            return AppResult.Error(AppErrorCode.FACTOR_COMESTIBLE_INVALIDO)
        }

        return try {
            dao.insertar(medidas)
            AppResult.Success(Unit)
        } catch (e: SQLiteException) {
            Log.e(TAG, "No se pudieron guardar las medidas", e)
            AppResult.Error(AppErrorCode.ERROR_BASE_DATOS)
        }
    }
}
