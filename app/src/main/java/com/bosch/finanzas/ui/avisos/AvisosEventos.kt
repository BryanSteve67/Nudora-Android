package com.bosch.finanzas.ui.avisos

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

// Canal para mostrar un aviso breve al usuario desde cualquier ViewModel.
// Es un evento puntual (no un estado): si fuera un estado, se volvería a mostrar al girar el móvil.
object AvisosEventos {
    private val _avisos = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val avisos: SharedFlow<String> = _avisos.asSharedFlow()

    fun mostrar(mensaje: String) {
        _avisos.tryEmit(mensaje)
    }
}