package com.diaita.base.error

import com.diaita.base.enums.AppErrorCode

/** Lo que devuelve la capa de datos en vez de lanzar: el dato, o un código que la pantalla traduce a texto. */
sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>

    // Nothing: un error no lleva dato, y así sirve para cualquier AppResult<T>.
    data class Error(val code: AppErrorCode) : AppResult<Nothing>
}
