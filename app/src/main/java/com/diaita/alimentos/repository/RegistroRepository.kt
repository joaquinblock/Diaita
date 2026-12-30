package com.diaita.alimentos.repository

import android.util.Log
import androidx.sqlite.SQLiteException
import com.diaita.alimentos.dao.RegistroDao
import com.diaita.alimentos.dbviews.DiaNutricion
import com.diaita.alimentos.dbviews.RegistroNutricion
import com.diaita.alimentos.model.Registro
import com.diaita.base.enums.AppErrorCode
import com.diaita.base.error.AppResult
import java.time.LocalDate

private const val TAG = "RegistroRepository"

class RegistroRepository(private val dao: RegistroDao) {
    suspend fun leer(): AppResult<List<Registro>> =
        try {
            AppResult.Success(dao.leer())
        } catch (e: SQLiteException) {
            Log.e(TAG, "No se pudieron leer los registros", e)
            AppResult.Error(AppErrorCode.ERROR_BASE_DATOS)
        }

    /** `Success(null)` si el registro no tiene medidas. */
    suspend fun leerNutricion(idRegistro: Int): AppResult<RegistroNutricion?> =
        try {
            AppResult.Success(dao.leerNutricion(idRegistro))
        } catch (e: SQLiteException) {
            Log.e(TAG, "No se pudo leer la nutrición del registro $idRegistro", e)
            AppResult.Error(AppErrorCode.ERROR_BASE_DATOS)
        }

    /** `Success(null)` si ese día no se registró nada. */
    suspend fun leerNutricionDelDia(fecha: LocalDate): AppResult<DiaNutricion?> =
        try {
            AppResult.Success(dao.leerNutricionDelDia(fecha))
        } catch (e: SQLiteException) {
            Log.e(TAG, "No se pudo leer la nutrición del $fecha", e)
            AppResult.Error(AppErrorCode.ERROR_BASE_DATOS)
        }

    /** Se guardan todos o ninguno. */
    suspend fun guardar(registros: List<Registro>): AppResult<Unit> =
        try {
            dao.insertar(registros)
            AppResult.Success(Unit)
        } catch (e: SQLiteException) {
            Log.e(TAG, "No se pudieron guardar los registros", e)
            AppResult.Error(AppErrorCode.ERROR_BASE_DATOS)
        }
}
