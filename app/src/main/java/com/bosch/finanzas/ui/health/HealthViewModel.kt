package com.bosch.finanzas.ui.health

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bosch.finanzas.data.HealthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface HealthUiState {
    data object Cargando : HealthUiState
    data class Exito(val estado: String) : HealthUiState
    data class Error(val mensaje: String) : HealthUiState
}

class HealthViewModel(
    private val repositorio: HealthRepository = HealthRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow<HealthUiState>(HealthUiState.Cargando)
    val estado: StateFlow<HealthUiState> = _estado.asStateFlow()

    init {
        comprobar()
    }

    fun comprobar() {
        _estado.value = HealthUiState.Cargando
        viewModelScope.launch {
            repositorio.comprobar()
                .onSuccess { _estado.value = HealthUiState.Exito(it) }
                .onFailure { _estado.value = HealthUiState.Error(it.message ?: "Error desconocido") }
        }
    }
}