package com.bosch.finanzas.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import java.time.Instant
import java.time.format.DateTimeParseException

// Guarda el estado de la sesión: el token de una cuenta con login o la marca de modo invitado.
object TokenStore {

    private const val NOMBRE_ARCHIVO = "sesion"
    private const val CLAVE_TOKEN = "token"
    private const val CLAVE_CADUCA = "caduca_en"
    private const val CLAVE_INVITADO = "invitado"

    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.applicationContext
            .getSharedPreferences(NOMBRE_ARCHIVO, Context.MODE_PRIVATE)
    }

    fun guardar(token: String, caducaEn: String) {
        prefs.edit {
            putString(CLAVE_TOKEN, token)
            putString(CLAVE_CADUCA, caducaEn)
            remove(CLAVE_INVITADO)
        }
    }

    fun token(): String? = prefs.getString(CLAVE_TOKEN, null)

    fun activarInvitado() {
        prefs.edit {
            clear()
            putBoolean(CLAVE_INVITADO, true)
        }
    }

    fun esInvitado(): Boolean = prefs.getBoolean(CLAVE_INVITADO, false)

    // Un invitado siempre tiene sesión; una cuenta, solo si el token no ha caducado.
    fun haySesionValida(): Boolean {
        if (esInvitado()) return true
        if (token() == null) return false
        val caduca = prefs.getString(CLAVE_CADUCA, null) ?: return false
        return try {
            Instant.parse(caduca).isAfter(Instant.now())
        } catch (e: DateTimeParseException) {
            false
        }
    }

    fun limpiar() {
        prefs.edit { clear() }
    }
}