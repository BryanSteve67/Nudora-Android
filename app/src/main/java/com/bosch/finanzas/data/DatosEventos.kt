package com.bosch.finanzas.data

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

// Avisa de que los datos pueden haber cambiado (se creó, modificó o borró algo)
// para que los listados que siguen vivos se recarguen.
object DatosEventos {
    private val _cambios = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val cambios: SharedFlow<Unit> = _cambios.asSharedFlow()

    fun notificarCambio() {
        _cambios.tryEmit(Unit)
    }
}