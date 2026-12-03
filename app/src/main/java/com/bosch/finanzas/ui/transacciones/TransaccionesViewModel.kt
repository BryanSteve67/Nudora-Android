package com.bosch.finanzas.ui.transacciones

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bosch.finanzas.data.remote.TransaccionResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.bosch.finanzas.data.DatosEventos
import com.bosch.finanzas.data.Fuentes
import com.bosch.finanzas.data.TransaccionesFuente

sealed interface TransaccionesUiState {
    data object Cargando : TransaccionesUiState
    data class Exito(val transacciones: List<TransaccionResponse>) : TransaccionesUiState
    data class Error(val mensaje: String) : TransaccionesUiState
}

class TransaccionesViewModel(
    private val cuentaId: Long,
    private val repositorio: TransaccionesFuente = Fuentes.transacciones()
) : ViewModel() {

    private val _estado = MutableStateFlow<TransaccionesUiState>(TransaccionesUiState.Cargando)
    val estado: StateFlow<TransaccionesUiState> = _estado.asStateFlow()

    init {
        cargar()
        // Cuando otra pantalla cambia datos (por ejemplo, el formulario), la lista se recarga.
        viewModelScope.launch {
            DatosEventos.cambios.collect { cargar(conIndicador = false) }
        }
    }

    fun cargar(conIndicador: Boolean = true) {
        if (conIndicador) _estado.value = TransaccionesUiState.Cargando
        viewModelScope.launch {
            repositorio.listar(cuentaId)
                .onSuccess { _estado.value = TransaccionesUiState.Exito(it.sortedWith(ORDEN)) }
                .onFailure {
                    _estado.value =
                        TransaccionesUiState.Error(it.message ?: "Error desconocido")
                }
        }
    }

    companion object {
        // Más reciente primero; a igual fecha, la última creada primero.
        private val ORDEN = compareByDescending<TransaccionResponse> { it.fecha }
            .thenByDescending { it.id }

        // El ViewModel necesita el id de la cuenta, así que se crea con esta fábrica.
        fun fabrica(cuentaId: Long) = viewModelFactory {
            initializer { TransaccionesViewModel(cuentaId) }
        }
    }
}