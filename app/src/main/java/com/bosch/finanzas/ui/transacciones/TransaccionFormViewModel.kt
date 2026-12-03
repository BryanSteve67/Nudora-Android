package com.bosch.finanzas.ui.transacciones

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bosch.finanzas.data.ApiException
import com.bosch.finanzas.data.DatosEventos
import com.bosch.finanzas.data.remote.CategoriaResponse
import com.bosch.finanzas.data.remote.TipoCategoria
import com.bosch.finanzas.ui.avisos.AvisosEventos
import java.time.LocalDate
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.bosch.finanzas.data.CategoriasFuente
import com.bosch.finanzas.data.Fuentes
import com.bosch.finanzas.data.TransaccionesFuente

data class TransaccionFormUiState(
    val cargandoDatos: Boolean = true,
    val errorDatos: String? = null,
    val categorias: List<CategoriaResponse> = emptyList(),
    val tipo: TipoCategoria = TipoCategoria.GASTO,
    val categoriaId: Long? = null,
    val importe: String = "",
    val fecha: LocalDate = LocalDate.now(),
    val descripcion: String = "",
    val guardando: Boolean = false,
    val error: String? = null,
    val erroresCampo: Map<String, String> = emptyMap(),
    val confirmandoBorrado: Boolean = false,
    val borrando: Boolean = false,
    val errorBorrado: String? = null,
    val finalizada: Boolean = false // true cuando se guardó o se borró: hay que volver
) {
    // Solo se ofrecen las categorías del tipo elegido (Gasto o Ingreso).
    val categoriasDelTipo: List<CategoriaResponse>
        get() = categorias.filter { it.tipo == tipo }
}

// transaccionId == null significa "transacción nueva"; si no, se edita esa transacción.
class TransaccionFormViewModel(
    private val cuentaId: Long,
    private val transaccionId: Long?,
    private val transacciones: TransaccionesFuente = Fuentes.transacciones(),
    private val categorias: CategoriasFuente = Fuentes.categorias()
) : ViewModel() {

    val esEdicion: Boolean get() = transaccionId != null

    private val _estado = MutableStateFlow(TransaccionFormUiState())
    val estado: StateFlow<TransaccionFormUiState> = _estado.asStateFlow()

    init {
        cargarDatos()
    }

    // Carga las categorías y, si se edita, la transacción. Las dos peticiones salen a la vez.
    fun cargarDatos() {
        _estado.update { it.copy(cargandoDatos = true, errorDatos = null) }
        viewModelScope.launch {
            val pedidoCategorias = async { categorias.listar() }
            val pedidoTransaccion = transaccionId?.let { id ->
                async { transacciones.obtener(cuentaId, id) }
            }
            val resultadoCategorias = pedidoCategorias.await()
            val resultadoTransaccion = pedidoTransaccion?.await()

            val fallo = resultadoCategorias.exceptionOrNull() ?: resultadoTransaccion?.exceptionOrNull()
            if (fallo != null) {
                if ((fallo as? ApiException)?.codigoHttp == 404) {
                    // La transacción (o la cuenta) ya no existe: no hay nada que editar.
                    // Se vuelve atrás con un aviso en lugar de ofrecer un "Reintentar" inútil.
                    AvisosEventos.mostrar(fallo.message ?: "Ya no existe")
                    finalizar()
                } else {
                    _estado.update {
                        it.copy(cargandoDatos = false, errorDatos = fallo.message ?: "Error desconocido")
                    }
                }
                return@launch
            }

            val lista = resultadoCategorias.getOrDefault(emptyList())
            val existente = resultadoTransaccion?.getOrNull()
            _estado.update { s ->
                if (existente == null) {
                    s.copy(cargandoDatos = false, categorias = lista)
                } else {
                    // Se rellena el formulario con los datos de la transacción.
                    s.copy(
                        cargandoDatos = false,
                        categorias = lista,
                        tipo = existente.tipo,
                        categoriaId = existente.categoriaId,
                        importe = existente.importe.toPlainString(),
                        fecha = existente.fecha,
                        descripcion = existente.descripcion.orEmpty()
                    )
                }
            }
        }
    }

    fun alCambiarTipo(tipo: TipoCategoria) = _estado.update {
        if (it.tipo == tipo) it
        else it.copy(
            tipo = tipo,
            categoriaId = null, // la categoría elegida ya no sería del tipo correcto
            error = null,
            erroresCampo = it.erroresCampo - "categoriaId"
        )
    }

    fun alElegirCategoria(id: Long) = _estado.update {
        it.copy(categoriaId = id, error = null, erroresCampo = it.erroresCampo - "categoriaId")
    }

    fun alCambiarImporte(valor: String) = _estado.update {
        it.copy(importe = valor, error = null, erroresCampo = it.erroresCampo - "importe")
    }

    fun alCambiarFecha(fecha: LocalDate) = _estado.update {
        it.copy(fecha = fecha, error = null, erroresCampo = it.erroresCampo - "fecha")
    }

    fun alCambiarDescripcion(valor: String) = _estado.update {
        // Límite del contrato: 255 caracteres.
        it.copy(descripcion = valor.take(255), error = null, erroresCampo = it.erroresCampo - "descripcion")
    }

    fun guardar() {
        val f = _estado.value
        if (f.guardando || f.borrando) return

        val categoriaId = f.categoriaId
        if (categoriaId == null) {
            mostrarError("Elige una categoría")
            return
        }
        // Se acepta coma o punto como separador decimal.
        val importe = f.importe.trim().replace(',', '.').toBigDecimalOrNull()
        if (importe == null) {
            mostrarError("Introduce un importe válido")
            return
        }

        _estado.update { it.copy(guardando = true, error = null, erroresCampo = emptyMap()) }
        viewModelScope.launch {
            val resultado = if (transaccionId == null) {
                transacciones.crear(cuentaId, categoriaId, importe, f.fecha, f.descripcion)
            } else {
                transacciones.modificar(cuentaId, transaccionId, categoriaId, importe, f.fecha, f.descripcion)
            }
            resultado
                .onSuccess { finalizar() }
                .onFailure { e ->
                    val api = e as? ApiException
                    if (api?.codigoHttp == 404) {
                        // Ya no existe: se vuelve al listado con un aviso, y el listado se recarga.
                        AvisosEventos.mostrar(e.message ?: "Ya no existe")
                        finalizar()
                    } else {
                        _estado.update { s ->
                            s.copy(
                                guardando = false,
                                error = e.message ?: "Error desconocido",
                                erroresCampo = api?.erroresPorCampo.orEmpty()
                            )
                        }
                    }
                }
        }
    }

    fun pedirBorrado() {
        if (!esEdicion) return
        _estado.update { it.copy(confirmandoBorrado = true, errorBorrado = null) }
    }

    fun cancelarBorrado() {
        if (_estado.value.borrando) return
        _estado.update { it.copy(confirmandoBorrado = false, errorBorrado = null) }
    }

    fun confirmarBorrado() {
        val id = transaccionId ?: return
        if (_estado.value.borrando) return
        _estado.update { it.copy(borrando = true, errorBorrado = null) }

        viewModelScope.launch {
            transacciones.borrar(cuentaId, id)
                .onSuccess { finalizar() }
                .onFailure { e ->
                    if ((e as? ApiException)?.codigoHttp == 404) {
                        // Ya no existe: el resultado deseado ya se ha cumplido.
                        finalizar()
                    } else {
                        _estado.update { s ->
                            s.copy(borrando = false, errorBorrado = e.message ?: "Error desconocido")
                        }
                    }
                }
        }
    }

    // Cierra el formulario y avisa de que los datos pueden haber cambiado,
    // para que el listado se recargue aunque no haya llegado a salir de la pantalla.
    private fun finalizar() {
        DatosEventos.notificarCambio()
        _estado.update {
            it.copy(
                cargandoDatos = false,
                guardando = false,
                borrando = false,
                confirmandoBorrado = false,
                finalizada = true
            )
        }
    }

    private fun mostrarError(mensaje: String) = _estado.update { it.copy(error = mensaje) }

    companion object {
        fun fabrica(cuentaId: Long, transaccionId: Long?) = viewModelFactory {
            initializer { TransaccionFormViewModel(cuentaId, transaccionId) }
        }
    }
}