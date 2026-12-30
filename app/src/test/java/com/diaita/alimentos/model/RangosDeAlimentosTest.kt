package com.diaita.alimentos.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class RangosDeAlimentosTest {
    @Test
    fun `la cantidad de referencia tiene que ser mayor que 0`() {
        verificarRechazo("cantidad_referencia tiene que ser mayor que 0: 0.0") {
            huevoDeEjemplo.copy(cantidadReferencia = 0.0)
        }
    }

    @Test
    fun `ningún nutriente puede ser negativo`() {
        verificarRechazo("calorias_kcal no puede ser negativo: -1.0") { huevoDeEjemplo.copy(caloriasKcal = -1.0) }
        verificarRechazo("proteinas_g no puede ser negativo: -1.0") { huevoDeEjemplo.copy(proteinasG = -1.0) }
        verificarRechazo("grasas_g no puede ser negativo: -1.0") { huevoDeEjemplo.copy(grasasG = -1.0) }
        verificarRechazo("carbohidratos_disponibles_g no puede ser negativo: -1.0") {
            huevoDeEjemplo.copy(carbohidratosDisponiblesG = -1.0)
        }
        verificarRechazo("azucares_g no puede ser negativo: -1.0") { huevoDeEjemplo.copy(azucaresG = -1.0) }
        verificarRechazo("fibra_g no puede ser negativo: -1.0") { huevoDeEjemplo.copy(fibraG = -1.0) }
    }

    @Test
    fun `la capacidad de un recipiente tiene que ser mayor que 0`() {
        verificarRechazo("capacidad_ml tiene que ser mayor que 0: 0.0") { tazaDeEjemplo.copy(capacidadMl = 0.0) }
    }

    @Test
    fun `la cantidad de una medida tiene que ser mayor que 0`() {
        verificarRechazo("cantidad tiene que ser mayor que 0: 0.0") { huevoGrandeDeEjemplo.copy(cantidad = 0.0) }
    }

    @Test
    fun `el factor comestible no puede ser 0 ni pasar de 1`() {
        for (factor in listOf(0.0, 1.01)) {
            verificarRechazo("factor_comestible tiene que ser mayor que 0 y hasta 1: $factor") {
                huevoGrandeDeEjemplo.copy(factorComestible = factor)
            }
        }
    }

    @Test
    fun `un factor comestible de 1 es válido`() {
        assertEquals(1.0, huevoGrandeDeEjemplo.copy(factorComestible = 1.0).factorComestible, 0.0)
    }

    @Test
    fun `los pesos de un rango tienen que ser mayores que 0`() {
        verificarRechazo("peso_min_g tiene que ser mayor que 0: 0.0") { rangoDeEjemplo.copy(pesoMinG = 0.0) }
        verificarRechazo("peso_max_g tiene que ser mayor que 0: 0.0") { rangoDeEjemplo.copy(pesoMaxG = 0.0) }
    }

    @Test
    fun `el mínimo de un rango no puede pasar al máximo`() {
        verificarRechazo("peso_min_g no puede ser mayor que peso_max_g: 63.0 y 62.0") {
            rangoDeEjemplo.copy(pesoMinG = 63.0)
        }
    }

    @Test
    fun `un rango sin ningún peso no es válido`() {
        verificarRechazo("el rango necesita peso_min_g o peso_max_g") {
            rangoDeEjemplo.copy(pesoMinG = null, pesoMaxG = null)
        }
    }

    @Test
    fun `la cantidad de una medida en un plato tiene que ser mayor que 0`() {
        verificarRechazo("cantidad tiene que ser mayor que 0: 0.0") {
            PlatoMedida(idPlato = 1, idMedida = 1, cantidad = 0.0)
        }
    }

    @Test
    fun `la cantidad de una medida en un registro tiene que ser mayor que 0`() {
        verificarRechazo("cantidad tiene que ser mayor que 0: 0.0") {
            RegistroMedida(idRegistro = 1, idMedida = 1, cantidad = 0.0)
        }
    }

    private fun verificarRechazo(mensaje: String, crear: () -> Unit) {
        val error = assertThrows(IllegalArgumentException::class.java) { crear() }

        assertEquals(mensaje, error.message)
    }
}
