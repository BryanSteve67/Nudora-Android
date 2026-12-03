package com.bosch.finanzas.data

import com.bosch.finanzas.data.remote.ApiService
import com.bosch.finanzas.data.remote.CuentaRequest
import com.bosch.finanzas.data.remote.CuentaResponse
import com.bosch.finanzas.data.remote.RetrofitClient
import java.math.BigDecimal

class CuentasRepository(
    private val api: ApiService = RetrofitClient.apiService
) : CuentasFuente {

    override
    suspend fun listar(): Result<List<CuentaResponse>> = llamarApi { api.cuentas() }

    override
    suspend fun crear(nombre: String, saldoInicial: BigDecimal?): Result<CuentaResponse> = llamarApi(
        mapOf(409 to "Ya tienes una cuenta con ese nombre")
    ) {
        api.crearCuenta(CuentaRequest(nombre.trim(), saldoInicial))
    }

    override
    suspend fun modificar(id: Long, nombre: String, saldoInicial: BigDecimal): Result<CuentaResponse> = llamarApi(
        mapOf(
            404 to "Esa cuenta ya no existe",
            409 to "Ya tienes una cuenta con ese nombre"
        )
    ) {
        api.modificarCuenta(id, CuentaRequest(nombre.trim(), saldoInicial))
    }

    override
    suspend fun borrar(id: Long, confirmar: Boolean): Result<Unit> = llamarApi(
        mapOf(
            404 to "Esa cuenta ya no existe",
            409 to "No se puede eliminar la cuenta sin confirmarlo"
        )
    ) {
        api.borrarCuenta(id, if (confirmar) true else null)
    }
}