package com.diaita.spike.peso

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PesoUiState(
    val estadoBalanza: EstadoBalanza? = null,
    val pesajes: List<Pesaje> = emptyList(),
    val error: String? = null,
)

class PesoViewModel(private val repository: PesoRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(PesoUiState())
    val uiState: StateFlow<PesoUiState> = _uiState.asStateFlow()

    /** Relee el estado y los pesajes. Un permiso revocado o Health Connect caído se muestra como error. */
    fun actualizar() {
        viewModelScope.launch {
            try {
                _uiState.value = PesoUiState(repository.estadoBalanza(), repository.pesajes())
            } catch (cancelacion: CancellationException) {
                // Cancelar la corrutina (al cerrar la pantalla) no es un error: se deja seguir.
                throw cancelacion
            } catch (error: Exception) {
                _uiState.update { it.copy(error = error.message ?: error.toString()) }
            }
        }
    }

    fun cargarManual(pesoKg: Double) {
        repository.cargarManual(pesoKg)
        actualizar()
    }

    companion object {
        fun factory(repository: PesoRepository) = viewModelFactory {
            initializer { PesoViewModel(repository) }
        }
    }
}
