package com.bosch.finanzas.data.remote

import java.math.BigDecimal
import kotlinx.serialization.Serializable

@Serializable
data class CuentaResponse(
    val id: Long,
    val nombre: String,
    @Serializable(with = BigDecimalSerializer::class) val saldoInicial: BigDecimal,
    @Serializable(with = BigDecimalSerializer::class) val saldo: BigDecimal,
    val creadoEn: String
)

// Sirve para crear (POST) y modificar (PUT). Si saldoInicial es null,
// el campo no se envía y el servidor usa su valor por defecto (0).
@Serializable
data class CuentaRequest(
    val nombre: String,
    @Serializable(with = BigDecimalSerializer::class) val saldoInicial: BigDecimal? = null
)