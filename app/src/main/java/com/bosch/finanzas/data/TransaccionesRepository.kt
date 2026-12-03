package com.bosch.finanzas.data

import com.bosch.finanzas.data.remote.ApiService
import com.bosch.finanzas.data.remote.RetrofitClient
import com.bosch.finanzas.data.remote.TransaccionRequest
import com.bosch.finanzas.data.remote.TransaccionResponse
import java.math.BigDecimal
import java.time.LocalDate

class TransaccionesRepository(
    private val api: ApiService = RetrofitClient.apiService
) : TransaccionesFuente {

    override
    suspend fun listar(cuentaId: Long): Result<List<TransaccionResponse>> = llamarApi(
        mapOf(404 to "Esa cuenta ya no existe")
    ) {
        api.transacciones(cuentaId)
    }

    override
    suspend fun obtener(cuentaId: Long, transaccionId: Long): Result<TransaccionResponse> = llamarApi(
        mapOf(404 to "Esa transacción ya no existe")
    ) {
        api.transaccion(cuentaId, transaccionId)
    }

    override
    suspend fun crear(
        cuentaId: Long,
        categoriaId: Long,
        importe: BigDecimal,
        fecha: LocalDate,
        descripcion: String
    ): Result<TransaccionResponse> = llamarApi(
        mapOf(404 to "Esa cuenta ya no existe")
    ) {
        api.crearTransaccion(cuentaId, peticion(categoriaId, importe, fecha, descripcion))
    }

    override
    suspend fun modificar(
        cuentaId: Long,
        transaccionId: Long,
        categoriaId: Long,
        importe: BigDecimal,
        fecha: LocalDate,
        descripcion: String
    ): Result<TransaccionResponse> = llamarApi(
        mapOf(404 to "Esa transacción ya no existe")
    ) {
        api.modificarTransaccion(cuentaId, transaccionId, peticion(categoriaId, importe, fecha, descripcion))
    }

    override
    suspend fun borrar(cuentaId: Long, transaccionId: Long): Result<Unit> = llamarApi(
        mapOf(404 to "Esa transacción ya no existe")
    ) {
        api.borrarTransaccion(cuentaId, transaccionId)
    }

    // Una descripción vacía no se envía: el campo es opcional en el contrato.
    private fun peticion(
        categoriaId: Long,
        importe: BigDecimal,
        fecha: LocalDate,
        descripcion: String
    ) = TransaccionRequest(
        categoriaId = categoriaId,
        importe = importe,
        fecha = fecha,
        descripcion = descripcion.trim().takeIf { it.isNotEmpty() }
    )
}