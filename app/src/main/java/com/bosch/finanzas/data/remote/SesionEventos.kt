package com.bosch.finanzas.data.remote

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

// Canal para avisar a la interfaz de que el servidor ha rechazado el token (401).
object SesionEventos {
    private val _caducada = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val caducada: SharedFlow<Unit> = _caducada.asSharedFlow()

    fun notificarCaducada() {
        _caducada.tryEmit(Unit)
    }
}