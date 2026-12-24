package com.diaita.perfil

import java.time.LocalDate

private val EDADES_VALIDAS = 18..100
private val ALTURAS_VALIDAS_CM = 100..250

/** Se quiso guardar un perfil que la pantalla tendría que haber frenado. */
class PerfilInvalidoException(mensaje: String) : RuntimeException(mensaje)

/** El mensaje para mostrar debajo del campo, o `null` si la fecha sirve. */
fun errorDeFechaNacimiento(fechaNacimiento: LocalDate, hoy: LocalDate = LocalDate.now()): String? =
    if (calcularEdad(fechaNacimiento, hoy) in EDADES_VALIDAS) {
        null
    } else {
        "Tenés que tener entre ${EDADES_VALIDAS.first} y ${EDADES_VALIDAS.last} años"
    }

/** El mensaje para mostrar debajo del campo, o `null` si la altura sirve. */
fun errorDeAltura(alturaCm: Int): String? =
    if (alturaCm in ALTURAS_VALIDAS_CM) {
        null
    } else {
        "La altura tiene que ser un número entero entre ${ALTURAS_VALIDAS_CM.first} y ${ALTURAS_VALIDAS_CM.last} cm"
    }
