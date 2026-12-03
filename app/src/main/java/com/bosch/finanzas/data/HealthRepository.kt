package com.bosch.finanzas.data

import com.bosch.finanzas.data.remote.ApiService
import com.bosch.finanzas.data.remote.RetrofitClient
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import retrofit2.HttpException

class HealthRepository(
    private val api: ApiService = RetrofitClient.apiService
) {

    suspend fun comprobar(): Result<String> = try {
        Result.success(api.health().estado)
    } catch (e: CancellationException) {
        throw e // una cancelación no es un error: se deja pasar
    } catch (e: HttpException) {
        Result.failure(Exception("El servidor respondió con el error ${e.code()}"))
    } catch (e: IOException) {
        Result.failure(Exception("No se pudo conectar con el servidor. ¿Está arrancado el backend?"))
    } catch (e: Exception) {
        Result.failure(Exception("Respuesta inesperada del servidor"))
    }
}