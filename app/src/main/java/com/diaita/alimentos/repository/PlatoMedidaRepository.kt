package com.diaita.alimentos.repository

import android.util.Log
import androidx.sqlite.SQLiteException
import com.diaita.alimentos.dao.PlatoMedidaDao
import com.diaita.alimentos.model.PlatoMedida
import com.diaita.base.enums.AppErrorCode
import com.diaita.base.error.AppResult

private const val TAG = "PlatoMedidaRepository"

class PlatoMedidaRepository(private val dao: PlatoMedidaDao) {
    suspend fun leer(): AppResult<List<PlatoMedida>> =
        try {
            AppResult.Success(dao.leer())
        } catch (e: SQLiteException) {
            Log.e(TAG, "No se pudieron leer las medidas de los platos", e)
            AppResult.Error(AppErrorCode.ERROR_BASE_DATOS)
        }

    /** Se guardan todas o ninguna. */
    suspend fun guardar(medidas: List<PlatoMedida>): AppResult<Unit> {
        if (medidas.any { it.cantidad <= 0 }) return AppResult.Error(AppErrorCode.CANTIDAD_INVALIDA)

        return try {
            dao.insertar(medidas)
            AppResult.Success(Unit)
        } catch (e: SQLiteException) {
            Log.e(TAG, "No se pudieron guardar las medidas de los platos", e)
            AppResult.Error(AppErrorCode.ERROR_BASE_DATOS)
        }
    }
}
