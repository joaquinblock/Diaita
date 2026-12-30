package com.diaita.gasto.domain.helpers

import com.diaita.perfil.enums.Sexo
import com.diaita.perfil.enums.Trabajo
import com.diaita.perfil.model.Perfil
import java.time.LocalDate

internal const val PESO_DE_EJEMPLO_KG = 80.0

// Margen para comparar decimales: los valores esperados tienen que coincidir hasta el quinto.
internal const val TOLERANCIA_KCAL = 0.000005

internal val hoyDeEjemplo: LocalDate = LocalDate.of(2026, 12, 23)

internal val perfilDeEjemplo = perfilConEdad(26)

/** El perfil de ejemplo, con el cumpleaños justo en `hoyDeEjemplo`. */
internal fun perfilConEdad(edad: Int) = Perfil(
    sexo = Sexo.HOMBRE,
    fechaNacimiento = hoyDeEjemplo.minusYears(edad.toLong()),
    alturaCm = 178,
    trabajo = Trabajo.SENTADO,
)
