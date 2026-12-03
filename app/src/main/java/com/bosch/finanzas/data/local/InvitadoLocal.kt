package com.bosch.finanzas.data.local

import android.content.Context
import java.io.File

// Punto de acceso a los datos del invitado: una sola base para toda la app.
object InvitadoLocal {

    private lateinit var baseLocal: BaseLocal

    fun init(context: Context) {
        val archivo = File(context.applicationContext.filesDir, "invitado.json")
        baseLocal = BaseLocal(AlmacenInvitadoArchivo(archivo))
    }

    val base: BaseLocal
        get() = baseLocal
}