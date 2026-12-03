package com.bosch.finanzas.ui.registro

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bosch.finanzas.data.ApiException
import com.bosch.finanzas.data.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegistroUiState(
    val nombre: String = "",
    val email: String = "",
    val contrasena: String = "",
    val cargando: Boolean = false,
    val error: String? = null,
    val erroresCampo: Map<String, String> = emptyMap(),
    val cuentaCreada: Boolean = false,
    val sesionIniciada: Boolean = false
)

class RegistroViewModel(
    private val repositorio: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(RegistroUiState())
    val estado: StateFlow<RegistroUiState> = _estado.asStateFlow()

    fun alCambiarNombre(valor: String) {
        _estado.update { it.copy(nombre = valor, error = null, erroresCampo = it.erroresCampo - "nombre") }
    }

    fun alCambiarEmail(valor: String) {
        _estado.update { it.copy(email = valor, error = null, erroresCampo = it.erroresCampo - "email") }
    }

    fun alCambiarContrasena(valor: String) {
        _estado.update { it.copy(contrasena = valor, error = null, erroresCampo = it.erroresCampo - "contrasena") }
    }

    fun registrar() {
        val actual = _estado.value
        if (actual.cargando) return
        if (actual.nombre.isBlank() || actual.email.isBlank() || actual.contrasena.isEmpty()) {
            _estado.update { it.copy(error = "Rellena todos los campos") }
            return
        }
        _estado.update { it.copy(cargando = true, error = null, erroresCampo = emptyMap()) }

        viewModelScope.launch {
            // Si la cuenta ya se creó en un intento anterior, solo falta iniciar sesión.
            if (!actual.cuentaCreada) {
                val registro = repositorio.registro(actual.nombre, actual.email, actual.contrasena)
                registro.onFailure { e ->
                    val api = e as? ApiException
                    _estado.update {
                        it.copy(
                            cargando = false,
                            error = e.message ?: "Error desconocido",
                            erroresCampo = api?.erroresPorCampo.orEmpty()
                        )
                    }
                }
                if (registro.isFailure) return@launch
                _estado.update { it.copy(cuentaCreada = true) }
            }

            repositorio.login(actual.email, actual.contrasena)
                .onSuccess {
                    _estado.update { it.copy(cargando = false, sesionIniciada = true) }
                }
                .onFailure { e ->
                    _estado.update {
                        it.copy(
                            cargando = false,
                            error = "Tu cuenta está creada, pero no se pudo iniciar sesión: ${e.message}"
                        )
                    }
                }
        }
    }

    // Vuelve al estado inicial: al salir de la pantalla o tras iniciar sesión.
    fun reiniciar() {
        _estado.value = RegistroUiState()
    }
}