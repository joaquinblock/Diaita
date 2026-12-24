package com.diaita.perfil

import java.time.LocalDate

class PerfilRepository(private val dao: PerfilDao) {
    /** `null` si todavía no se cargó el perfil. */
    suspend fun leer(): Perfil? = dao.leer()

    /** Pisa el perfil anterior. Lanza `PerfilInvalidoException`, sin tocar la base, si algo está fuera de rango. */
    suspend fun guardar(perfil: Perfil, hoy: LocalDate = LocalDate.now()) {
        val error = errorDeFechaNacimiento(perfil.fechaNacimiento, hoy) ?: errorDeAltura(perfil.alturaCm)
        if (error != null) throw PerfilInvalidoException(error)
        dao.guardar(perfil)
    }
}
