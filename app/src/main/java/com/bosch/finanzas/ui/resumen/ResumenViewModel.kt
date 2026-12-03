package com.bosch.finanzas.ui.resumen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bosch.finanzas.data.remote.TransaccionResponse
import java.time.YearMonth
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.bosch.finanzas.data.CuentasFuente
import com.bosch.finanzas.data.Fuentes
import com.bosch.finanzas.data.TransaccionesFuente

sealed interface ResumenUiState {
    data object Cargando : ResumenUiState
    data class Exito(val resumen: ResumenMes, val hayCuentas: Boolean) : ResumenUiState
    data class Error(val mensaje: String) : ResumenUiState
}

class ResumenViewModel(
    private val cuentas: CuentasFuente = Fuentes.cuentas(),
    private val transacciones: TransaccionesFuente = Fuentes.transacciones()
) : ViewModel() {

    private val _estado = MutableStateFlow<ResumenUiState>(ResumenUiState.Cargando)
    val estado: StateFlow<ResumenUiState> = _estado.asStateFlow()

    // Todas las transacciones de todas las cuentas: se descargan una vez y el mes se filtra en local.
    private var todas: List<TransaccionResponse> = emptyList()
    private var hayCuentas: Boolean = false
    private var mes: YearMonth = YearMonth.now()

    fun cargar(conIndicador: Boolean = true) {
        if (conIndicador) _estado.value = ResumenUiState.Cargando
        viewModelScope.launch {
            val resultadoCuentas = cuentas.listar()
            val listaCuentas = resultadoCuentas.getOrNull()
            if (listaCuentas == null) {
                _estado.value = ResumenUiState.Error(
                    resultadoCuentas.exceptionOrNull()?.message ?: "Error desconocido"
                )
                return@launch
            }

            // Una petición por cuenta, todas a la vez.
            val resultados = listaCuentas
                .map { cuenta -> async { transacciones.listar(cuenta.id) } }
                .awaitAll()

            val fallo = resultados.firstNotNullOfOrNull { it.exceptionOrNull() }
            if (fallo != null) {
                _estado.value = ResumenUiState.Error(fallo.message ?: "Error desconocido")
                return@launch
            }

            todas = resultados.flatMap { it.getOrDefault(emptyList()) }
            hayCuentas = listaCuentas.isNotEmpty()
            publicar()
        }
    }

    fun mesAnterior() = cambiarMes(mes.minusMonths(1))

    fun mesSiguiente() = cambiarMes(mes.plusMonths(1))

    private fun cambiarMes(nuevo: YearMonth) {
        // Solo se puede cambiar de mes cuando ya hay datos cargados.
        if (_estado.value !is ResumenUiState.Exito) return
        mes = nuevo
        publicar()
    }

    private fun publicar() {
        _estado.value = ResumenUiState.Exito(calcularResumen(todas, mes), hayCuentas)
    }
}