package com.bosch.finanzas.data.remote

import com.bosch.finanzas.data.TokenStore
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response

// Se ejecuta en TODAS las peticiones: añade el token y vigila los 401.
class AuthInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        if (esRutaPublica(original)) return chain.proceed(original)

        val token = TokenStore.token()
        val peticion = if (token != null) {
            original.newBuilder().header("Authorization", "Bearer $token").build()
        } else {
            original
        }

        val respuesta = chain.proceed(peticion)
        if (respuesta.code == 401) {
            TokenStore.limpiar()
            SesionEventos.notificarCaducada()
        }
        return respuesta
    }

    private fun esRutaPublica(peticion: Request): Boolean {
        val ruta = peticion.url.encodedPath
        return ruta.startsWith("/api/auth/") || ruta == "/api/health"
    }
}