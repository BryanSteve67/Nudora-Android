package com.bosch.finanzas.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.DELETE
import retrofit2.http.Query

interface ApiService {

    @GET("api/health")
    suspend fun health(): HealthResponse

    @POST("api/auth/login")
    suspend fun login(@Body peticion: LoginRequest): LoginResponse

    @POST("api/auth/registro")
    suspend fun registro(@Body peticion: RegistroRequest): UsuarioResponse

    @GET("api/cuentas")
    suspend fun cuentas(): List<CuentaResponse>

    @POST("api/cuentas")
    suspend fun crearCuenta(@Body peticion: CuentaRequest): CuentaResponse

    @PUT("api/cuentas/{id}")
    suspend fun modificarCuenta(
        @Path("id") id: Long,
        @Body peticion: CuentaRequest
    ): CuentaResponse

    // confirmar = null hace que el parámetro no se envíe.
    @DELETE("api/cuentas/{id}")
    suspend fun borrarCuenta(
        @Path("id") id: Long,
        @Query("confirmar") confirmar: Boolean?
    )

    @GET("api/cuentas/{cuentaId}/transacciones")
    suspend fun transacciones(@Path("cuentaId") cuentaId: Long): List<TransaccionResponse>

    @GET("api/categorias")
    suspend fun categorias(@Query("tipo") tipo: String?): List<CategoriaResponse>

    @POST("api/cuentas/{cuentaId}/transacciones")
    suspend fun crearTransaccion(
        @Path("cuentaId") cuentaId: Long,
        @Body peticion: TransaccionRequest
    ): TransaccionResponse

    @GET("api/cuentas/{cuentaId}/transacciones/{transaccionId}")
    suspend fun transaccion(
        @Path("cuentaId") cuentaId: Long,
        @Path("transaccionId") transaccionId: Long
    ): TransaccionResponse

    @PUT("api/cuentas/{cuentaId}/transacciones/{transaccionId}")
    suspend fun modificarTransaccion(
        @Path("cuentaId") cuentaId: Long,
        @Path("transaccionId") transaccionId: Long,
        @Body peticion: TransaccionRequest
    ): TransaccionResponse

    @DELETE("api/cuentas/{cuentaId}/transacciones/{transaccionId}")
    suspend fun borrarTransaccion(
        @Path("cuentaId") cuentaId: Long,
        @Path("transaccionId") transaccionId: Long
    )

    @POST("api/categorias")
    suspend fun crearCategoria(@Body peticion: CategoriaRequest): CategoriaResponse

    @PUT("api/categorias/{id}")
    suspend fun renombrarCategoria(
        @Path("id") id: Long,
        @Body peticion: RenombrarCategoriaRequest
    ): CategoriaResponse

    @DELETE("api/categorias/{id}")
    suspend fun borrarCategoria(@Path("id") id: Long)
}