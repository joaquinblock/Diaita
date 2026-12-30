package com.diaita.alimentos.repository

import android.util.Log
import androidx.sqlite.SQLiteException
import com.diaita.alimentos.dao.RegistroMedidaDao
import com.diaita.alimentos.model.RegistroMedida
import com.diaita.base.enums.AppErrorCode
import com.diaita.base.error.AppResult

private const val TAG = "RegistroMedidaRepository"

class RegistroMedidaRepository(private val dao: RegistroMedidaDao) {
    suspend fun leer(): AppResult<List<RegistroMedida>> =
        try {
            AppResult.Success(dao.leer())
        } catch (e: SQLiteException) {
            Log.e(TAG, "No se pudieron leer las medidas de los registros", e)
            AppResult.Error(AppErrorCode.ERROR_BASE_DATOS)
        }

    /** Se guardan todas o ninguna. */
    suspend fun guardar(medidas: List<RegistroMedida>): AppResult<Unit> {
        if (medidas.any { it.cantidad <= 0 }) return AppResult.Error(AppErrorCode.CANTIDAD_INVALIDA)

        return try {
            dao.insertar(medidas)
            AppResult.Success(Unit)
        } catch (e: SQLiteException) {
            Log.e(TAG, "No se pudieron guardar las medidas de los registros", e)
            AppResult.Error(AppErrorCode.ERROR_BASE_DATOS)
        }
    }
}
