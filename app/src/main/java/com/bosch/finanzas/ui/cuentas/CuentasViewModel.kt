package com.bosch.finanzas.ui.cuentas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bosch.finanzas.data.ApiException
import com.bosch.finanzas.data.remote.CuentaResponse
import java.math.BigDecimal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.bosch.finanzas.ui.avisos.AvisosEventos
import com.bosch.finanzas.data.CuentasFuente
import com.bosch.finanzas.data.Fuentes

sealed interface CuentasUiState {
    data object Cargando : CuentasUiState
    data class Exito(val cuentas: List<CuentaResponse>) : CuentasUiState
    data class Error(val mensaje: String) : CuentasUiState
}

// Estado del formulario (diálogo). cuentaId == null significa "cuenta nueva".
data class CuentaFormUiState(
    val cuentaId: Long? = null,
    val nombre: String = "",
    val saldoInicial: String = "",
    val cargando: Boolean = false,
    val error: String? = null,
    val erroresCampo: Map<String, String> = emptyMap()
) {
    val esNueva: Boolean get() = cuentaId == null
}

// Estado del aviso de borrado. null = no hay borrado en curso.
data class BorradoUiState(
    val cuentaId: Long,
    val nombre: String,
    val conTransacciones: Boolean = false, // true tras recibir el 409 del servidor
    val cargando: Boolean = false,
    val error: String? = null
)

class CuentasViewModel(
    private val repositorio: CuentasFuente = Fuentes.cuentas()
) : ViewModel() {

    private val _estado = MutableStateFlow<CuentasUiState>(CuentasUiState.Cargando)
    val estado: StateFlow<CuentasUiState> = _estado.asStateFlow()

    // null = el formulario está cerrado
    private val _formulario = MutableStateFlow<CuentaFormUiState?>(null)
    val formulario: StateFlow<CuentaFormUiState?> = _formulario.asStateFlow()

    private val _borrado = MutableStateFlow<BorradoUiState?>(null)
    val borrado: StateFlow<BorradoUiState?> = _borrado.asStateFlow()

    fun cargar(conIndicador: Boolean = true) {
        if (conIndicador) _estado.value = CuentasUiState.Cargando
        viewModelScope.launch {
            repositorio.listar()
                .onSuccess { _estado.value = CuentasUiState.Exito(it) }
                .onFailure {
                    _estado.value = CuentasUiState.Error(it.message ?: "Error desconocido")
                }
        }
    }

    fun nuevaCuenta() {
        _formulario.value = CuentaFormUiState()
    }

    fun editarCuenta(cuenta: CuentaResponse) {
        _formulario.value = CuentaFormUiState(
            cuentaId = cuenta.id,
            nombre = cuenta.nombre,
            saldoInicial = cuenta.saldoInicial.toPlainString()
        )
    }

    fun cerrarFormulario() {
        if (_formulario.value?.cargando == true) return
        _formulario.value = null
    }

    fun alCambiarNombre(valor: String) = actualizarFormulario {
        it.copy(nombre = valor, error = null, erroresCampo = it.erroresCampo - "nombre")
    }

    fun alCambiarSaldo(valor: String) = actualizarFormulario {
        it.copy(saldoInicial = valor, error = null, erroresCampo = it.erroresCampo - "saldoInicial")
    }

    fun guardar() {
        val f = _formulario.value ?: return
        if (f.cargando) return

        if (f.nombre.isBlank()) {
            mostrarErrorFormulario("Introduce un nombre")
            return
        }
        // Se acepta coma o punto como separador decimal.
        val texto = f.saldoInicial.trim().replace(',', '.')
        val saldo = texto.toBigDecimalOrNull()
        if (texto.isNotEmpty() && saldo == null) {
            mostrarErrorFormulario("El saldo inicial no es un número válido")
            return
        }
        // Al modificar, el contrato exige enviar siempre el saldo inicial.
        if (f.cuentaId != null && saldo == null) {
            mostrarErrorFormulario("Introduce el saldo inicial")
            return
        }

        actualizarFormulario { it.copy(cargando = true, error = null, erroresCampo = emptyMap()) }

        viewModelScope.launch {
            val resultado = if (f.cuentaId == null) {
                repositorio.crear(f.nombre, saldo)
            } else {
                repositorio.modificar(f.cuentaId, f.nombre, checkNotNull(saldo))
            }
            resultado
                .onSuccess {
                    _formulario.value = null
                    cargar(conIndicador = false)
                }
                .onFailure { e ->
                    val api = e as? ApiException
                    if (api?.codigoHttp == 404) {
                        // La cuenta ya no existe: se cierra el diálogo, se avisa y se refresca la lista.
                        _formulario.value = null
                        AvisosEventos.mostrar(e.message ?: "Esa cuenta ya no existe")
                        cargar(conIndicador = false)
                    } else {
                        actualizarFormulario {
                            it.copy(
                                cargando = false,
                                error = e.message ?: "Error desconocido",
                                erroresCampo = api?.erroresPorCampo.orEmpty()
                            )
                        }
                    }
                }
        }
    }

    fun pedirBorrado() {
        val f = _formulario.value ?: return
        val id = f.cuentaId ?: return
        if (f.cargando) return
        // El nombre sale de la lista cargada, no del campo (que puede estar editado).
        val cuenta = (_estado.value as? CuentasUiState.Exito)?.cuentas?.firstOrNull { it.id == id }
        _borrado.value = BorradoUiState(cuentaId = id, nombre = cuenta?.nombre ?: f.nombre)
    }

    fun cancelarBorrado() {
        if (_borrado.value?.cargando == true) return
        _borrado.value = null
    }

    fun confirmarBorrado() {
        val b = _borrado.value ?: return
        if (b.cargando) return
        _borrado.update { it?.copy(cargando = true, error = null) }

        viewModelScope.launch {
            repositorio.borrar(b.cuentaId, confirmar = b.conTransacciones)
                .onSuccess { terminarBorrado() }
                .onFailure { e ->
                    val api = e as? ApiException
                    when {
                        // Ya no existe: el resultado deseado ya se ha cumplido.
                        api?.codigoHttp == 404 -> terminarBorrado()
                        // El servidor avisa de que hay transacciones: pasamos al aviso fuerte.
                        api?.codigoHttp == 409 && !b.conTransacciones ->
                            _borrado.update { it?.copy(cargando = false, conTransacciones = true) }

                        else ->
                            _borrado.update {
                                it?.copy(cargando = false, error = e.message ?: "Error desconocido")
                            }
                    }
                }
        }
    }

    private fun terminarBorrado() {
        _borrado.value = null
        _formulario.value = null
        cargar(conIndicador = false)
    }

    private fun mostrarErrorFormulario(mensaje: String) =
        actualizarFormulario { it.copy(error = mensaje) }

    private fun actualizarFormulario(cambio: (CuentaFormUiState) -> CuentaFormUiState) {
        _formulario.update { f -> f?.let(cambio) }
    }
}
