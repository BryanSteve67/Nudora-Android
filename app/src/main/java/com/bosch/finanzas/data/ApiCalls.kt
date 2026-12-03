package com.bosch.finanzas.data

import com.bosch.finanzas.data.remote.ErrorResponse
import com.bosch.finanzas.data.remote.RetrofitClient
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import retrofit2.HttpException

// Ejecuta una llamada a la API y traduce cualquier fallo a un ApiException
// con mensaje en español. "mensajesPorCodigo" permite personalizar códigos concretos.
internal suspend fun <T> llamarApi(
    mensajesPorCodigo: Map<Int, String> = emptyMap(),
    bloque: suspend () -> T
): Result<T> = try {
    Result.success(bloque())
} catch (e: CancellationException) {
    throw e
} catch (e: HttpException) {
    val mensaje = mensajesPorCodigo[e.code()] ?: when (e.code()) {
        400 -> "Revisa los datos introducidos"
        401 -> "Tu sesión ha caducado. Inicia sesión de nuevo."
        else -> "El servidor respondió con el error ${e.code()}"
    }
    val errores = if (e.code() == 400) e.cuerpoDeError()?.errores.orEmpty() else emptyMap()
    Result.failure(ApiException(mensaje, errores, e.code()))
} catch (e: IOException) {
    Result.failure(ApiException("No se pudo conectar con el servidor. ¿Está arrancado el backend?"))
} catch (e: Exception) {
    Result.failure(ApiException("Respuesta inesperada del servidor"))
}

// Lee el JSON de error del backend; si no se puede interpretar, devuelve null.
private fun HttpException.cuerpoDeError(): ErrorResponse? = try {
    response()?.errorBody()?.string()?.let {
        RetrofitClient.json.decodeFromString<ErrorResponse>(it)
    }
} catch (e: Exception) {
    null
}