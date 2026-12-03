package com.bosch.finanzas.data

import com.bosch.finanzas.data.remote.ApiService
import com.bosch.finanzas.data.remote.LoginRequest
import com.bosch.finanzas.data.remote.RegistroRequest
import com.bosch.finanzas.data.remote.RetrofitClient

class AuthRepository(
    private val api: ApiService = RetrofitClient.apiService
) {

    suspend fun login(email: String, contrasena: String): Result<Unit> = llamarApi(
        mapOf(
            401 to "Email o contraseña incorrectos",
            400 to "Revisa que el email y la contraseña sean válidos"
        )
    ) {
        val respuesta = api.login(LoginRequest(email.trim(), contrasena))
        TokenStore.guardar(respuesta.token, respuesta.caducaEn)
    }

    suspend fun registro(nombre: String, email: String, contrasena: String): Result<Unit> = llamarApi(
        mapOf(409 to "Ya existe una cuenta con ese email")
    ) {
        api.registro(RegistroRequest(email.trim(), contrasena, nombre.trim()))
        Unit
    }
}