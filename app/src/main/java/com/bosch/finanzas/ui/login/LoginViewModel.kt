package com.bosch.finanzas.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bosch.finanzas.data.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val contrasena: String = "",
    val cargando: Boolean = false,
    val error: String? = null,
    val sesionIniciada: Boolean = false
)

class LoginViewModel(
    private val repositorio: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(LoginUiState())
    val estado: StateFlow<LoginUiState> = _estado.asStateFlow()

    fun alCambiarEmail(valor: String) {
        _estado.update { it.copy(email = valor, error = null) }
    }

    fun alCambiarContrasena(valor: String) {
        _estado.update { it.copy(contrasena = valor, error = null) }
    }

    fun iniciarSesion() {
        val actual = _estado.value
        if (actual.cargando) return
        if (actual.email.isBlank() || actual.contrasena.isEmpty()) {
            _estado.update { it.copy(error = "Introduce tu email y tu contraseña") }
            return
        }
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            repositorio.login(actual.email, actual.contrasena)
                .onSuccess {
                    _estado.update { s -> s.copy(cargando = false, sesionIniciada = true) }
                }
                .onFailure { e ->
                    _estado.update { s ->
                        s.copy(cargando = false, error = e.message ?: "Error desconocido")
                    }
                }
        }
    }

    // La pantalla avisa de que ya ha reaccionado al inicio de sesión.
    // Se reinicia todo el estado para no arrastrar datos tras cerrar sesión.
    fun alConsumirSesion() {
        _estado.value = LoginUiState()
    }
}