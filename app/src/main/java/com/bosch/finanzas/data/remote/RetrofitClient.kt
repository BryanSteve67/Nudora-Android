package com.bosch.finanzas.data.remote

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.bosch.finanzas.BuildConfig

object RetrofitClient {

    // La dirección sale de la configuración de compilación (build.gradle.kts y local.properties).
    // Debe terminar en "/" y las rutas del ApiService no llevan "/" inicial.
    private const val BASE_URL = BuildConfig.API_BASE_URL

    val json = Json { ignoreUnknownKeys = true }

    private val clienteHttp = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor())
        .build()

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(clienteHttp)
            .addConverterFactory(
                json.asConverterFactory("application/json; charset=UTF-8".toMediaType())
            )
            .build()
            .create(ApiService::class.java)
    }
}