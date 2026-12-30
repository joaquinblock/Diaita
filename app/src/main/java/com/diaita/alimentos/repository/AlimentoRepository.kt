package com.diaita.alimentos.repository

import android.util.Log
import androidx.sqlite.SQLiteException
import com.diaita.alimentos.dao.AlimentoDao
import com.diaita.alimentos.model.Alimento
import com.diaita.base.enums.AppErrorCode
import com.diaita.base.error.AppResult

private const val TAG = "AlimentoRepository"

class AlimentoRepository(private val dao: AlimentoDao) {
    suspend fun leer(): AppResult<List<Alimento>> =
        try {
            AppResult.Success(dao.leer())
        } catch (e: SQLiteException) {
            Log.e(TAG, "No se pudieron leer los alimentos", e)
            AppResult.Error(AppErrorCode.ERROR_BASE_DATOS)
        }

    /** Se guardan todos o ninguno. */
    suspend fun guardar(alimentos: List<Alimento>): AppResult<Unit> {
        if (alimentos.any { it.cantidadReferencia <= 0 }) return AppResult.Error(AppErrorCode.CANTIDAD_INVALIDA)
        if (alimentos.any { tieneNutrienteNegativo(it) }) return AppResult.Error(AppErrorCode.NUTRIENTE_NEGATIVO)

        return try {
            dao.insertar(alimentos)
            AppResult.Success(Unit)
        } catch (e: SQLiteException) {
            Log.e(TAG, "No se pudieron guardar los alimentos", e)
            AppResult.Error(AppErrorCode.ERROR_BASE_DATOS)
        }
    }

    // Un nutriente en null está pendiente, y eso es válido.
    private fun tieneNutrienteNegativo(alimento: Alimento): Boolean =
        listOfNotNull(
            alimento.caloriasKcal,
            alimento.proteinasG,
            alimento.grasasG,
            alimento.carbohidratosDisponiblesG,
            alimento.azucaresG,
            alimento.fibraG,
        ).any { it < 0 }
}
