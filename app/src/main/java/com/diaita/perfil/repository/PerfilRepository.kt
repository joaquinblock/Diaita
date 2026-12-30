package com.diaita.perfil.repository

import android.util.Log
import androidx.sqlite.SQLiteException
import com.diaita.base.enums.AppErrorCode
import com.diaita.base.error.AppResult
import com.diaita.perfil.constants.ALTURAS_VALIDAS_CM
import com.diaita.perfil.constants.EDADES_VALIDAS
import com.diaita.perfil.dao.PerfilDao
import com.diaita.perfil.domain.helpers.calcularEdad
import com.diaita.perfil.model.Perfil
import java.time.LocalDate

private const val TAG = "PerfilRepository"

class PerfilRepository(private val dao: PerfilDao) {
    /** `Success(null)` si todavía no se cargó el perfil. */
    suspend fun leer(): AppResult<Perfil?> =
        try {
            AppResult.Success(dao.leer())
        } catch (e: SQLiteException) {
            Log.e(TAG, "No se pudo leer el perfil", e)
            AppResult.Error(AppErrorCode.ERROR_BASE_DATOS)
        }

    /** Pisa el perfil anterior. Si algo está fuera de rango, devuelve el error sin tocar la base. */
    suspend fun guardar(perfil: Perfil, hoy: LocalDate = LocalDate.now()): AppResult<Unit> {
        val edad = calcularEdad(perfil.fechaNacimiento, hoy)
        if (edad !in EDADES_VALIDAS) return AppResult.Error(AppErrorCode.EDAD_INVALIDA)
        if (perfil.alturaCm !in ALTURAS_VALIDAS_CM) return AppResult.Error(AppErrorCode.ALTURA_INVALIDA)

        return try {
            dao.guardar(perfil)
            AppResult.Success(Unit)
        } catch (e: SQLiteException) {
            Log.e(TAG, "No se pudo guardar el perfil", e)
            AppResult.Error(AppErrorCode.ERROR_BASE_DATOS)
        }
    }
}
