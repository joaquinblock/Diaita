package com.diaita.alimentos.repository

import android.util.Log
import androidx.sqlite.SQLiteException
import com.diaita.alimentos.dao.RangoTamanoDao
import com.diaita.alimentos.model.RangoTamano
import com.diaita.base.enums.AppErrorCode
import com.diaita.base.error.AppResult

private const val TAG = "RangoTamanoRepository"

class RangoTamanoRepository(private val dao: RangoTamanoDao) {
    suspend fun leer(): AppResult<List<RangoTamano>> =
        try {
            AppResult.Success(dao.leer())
        } catch (e: SQLiteException) {
            Log.e(TAG, "No se pudieron leer los rangos de tamaño", e)
            AppResult.Error(AppErrorCode.ERROR_BASE_DATOS)
        }

    /** Se guardan todos o ninguno. */
    suspend fun guardar(rangos: List<RangoTamano>): AppResult<Unit> {
        if (!rangos.all { esValido(it) }) return AppResult.Error(AppErrorCode.RANGO_TAMANO_INVALIDO)

        return try {
            dao.insertar(rangos)
            AppResult.Success(Unit)
        } catch (e: SQLiteException) {
            Log.e(TAG, "No se pudieron guardar los rangos de tamaño", e)
            AppResult.Error(AppErrorCode.ERROR_BASE_DATOS)
        }
    }

    // Un rango abierto tiene un solo peso: ahí el primero y el último son el mismo.
    private fun esValido(rango: RangoTamano): Boolean {
        val pesos = listOfNotNull(rango.pesoMinG, rango.pesoMaxG)
        return pesos.isNotEmpty() && pesos.all { it > 0 } && pesos.first() <= pesos.last()
    }
}
