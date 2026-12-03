package com.bosch.finanzas.ui.categorias

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bosch.finanzas.data.ApiException
import com.bosch.finanzas.data.CategoriasRepository
import com.bosch.finanzas.data.remote.CategoriaResponse
import com.bosch.finanzas.data.remote.TipoCategoria
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.bosch.finanzas.ui.avisos.AvisosEventos

sealed interface CategoriasUiState {
    data object Cargando : CategoriasUiState
    data class Exito(val categorias: List<CategoriaResponse>) : CategoriasUiState
    data class Error(val mensaje: String) : CategoriasUiState
}

// Estado del diálogo de crear o renombrar. categoriaId == null significa "categoría nueva".
data class CategoriaFormUiState(
    val categoriaId: Long? = null,
    val tipo: TipoCategoria = TipoCategoria.GASTO,
    val nombre: String = "",
    val cargando: Boolean = false,
    val error: String? = null,
    val erroresCampo: Map<String, String> = emptyMap()
) {
    val esNueva: Boolean get() = categoriaId == null
}

// Estado del aviso de borrado. null = no hay borrado en curso.
data class BorradoCategoriaUiState(
    val categoriaId: Long,
    val nombre: String,
    val tipo: TipoCategoria,
    val cargando: Boolean = false,
    val error: String? = null
)

class CategoriasViewModel(
    private val repositorio: CategoriasRepository = CategoriasRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow<CategoriasUiState>(CategoriasUiState.Cargando)
    val estado: StateFlow<CategoriasUiState> = _estado.asStateFlow()

    private val _formulario = MutableStateFlow<CategoriaFormUiState?>(null)
    val formulario: StateFlow<CategoriaFormUiState?> = _formulario.asStateFlow()

    private val _borrado = MutableStateFlow<BorradoCategoriaUiState?>(null)
    val borrado: StateFlow<BorradoCategoriaUiState?> = _borrado.asStateFlow()

    fun cargar(conIndicador: Boolean = true) {
        if (conIndicador) _estado.value = CategoriasUiState.Cargando
        viewModelScope.launch {
            repositorio.listar()
                .onSuccess { lista ->
                    // El contrato no garantiza orden: se ordena por nombre, sin distinguir mayúsculas.
                    val ordenada = lista.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.nombre })
                    _estado.value = CategoriasUiState.Exito(ordenada)
                }
                .onFailure {
                    _estado.value = CategoriasUiState.Error(it.message ?: "Error desconocido")
                }
        }
    }

    // ----- Crear y renombrar -----

    fun nuevaCategoria() {
        _formulario.value = CategoriaFormUiState()
    }

    fun editarCategoria(categoria: CategoriaResponse) {
        _formulario.value = CategoriaFormUiState(
            categoriaId = categoria.id,
            tipo = categoria.tipo,
            nombre = categoria.nombre
        )
    }

    fun cerrarFormulario() {
        if (_formulario.value?.cargando == true) return
        _formulario.value = null
    }

    fun alCambiarNombre(valor: String) = actualizarFormulario {
        it.copy(nombre = valor, error = null, erroresCampo = it.erroresCampo - "nombre")
    }

    fun alCambiarTipo(tipo: TipoCategoria) = actualizarFormulario {
        it.copy(tipo = tipo, error = null, erroresCampo = it.erroresCampo - "tipo")
    }

    fun guardar() {
        val f = _formulario.value ?: return
        if (f.cargando) return
        if (f.nombre.isBlank()) {
            actualizarFormulario { it.copy(error = "Introduce un nombre") }
            return
        }

        actualizarFormulario { it.copy(cargando = true, error = null, erroresCampo = emptyMap()) }
        viewModelScope.launch {
            val resultado = if (f.categoriaId == null) {
                repositorio.crear(f.nombre, f.tipo)
            } else {
                repositorio.renombrar(f.categoriaId, f.nombre)
            }
            resultado
                .onSuccess {
                    _formulario.value = null
                    cargar(conIndicador = false)
                }
                .onFailure { e ->
                    val api = e as? ApiException
                    if (api?.codigoHttp == 404) {
                        // La categoría ya no existe: se cierra el diálogo, se avisa y se refresca la lista.
                        _formulario.value = null
                        AvisosEventos.mostrar(e.message ?: "Esa categoría ya no existe")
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

    private fun actualizarFormulario(cambio: (CategoriaFormUiState) -> CategoriaFormUiState) {
        _formulario.update { f -> f?.let(cambio) }
    }

    // ----- Borrar -----

    fun pedirBorrado(categoria: CategoriaResponse) {
        _borrado.value = BorradoCategoriaUiState(categoria.id, categoria.nombre, categoria.tipo)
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
            repositorio.borrar(b.categoriaId)
                .onSuccess { terminarBorrado() }
                .onFailure { e ->
                    if ((e as? ApiException)?.codigoHttp == 404) {
                        // Ya no existe: el resultado deseado ya se ha cumplido.
                        terminarBorrado()
                    } else {
                        // Incluye el 409: la categoría tiene transacciones y sigue existiendo.
                        _borrado.update {
                            it?.copy(cargando = false, error = e.message ?: "Error desconocido")
                        }
                    }
                }
        }
    }

    private fun terminarBorrado() {
        _borrado.value = null
        cargar(conIndicador = false)
    }
}