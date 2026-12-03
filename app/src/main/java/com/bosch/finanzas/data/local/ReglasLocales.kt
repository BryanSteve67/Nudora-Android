package com.bosch.finanzas.data.local

import com.bosch.finanzas.data.ApiException
import com.bosch.finanzas.data.remote.CuentaResponse
import com.bosch.finanzas.data.remote.TipoCategoria
import com.bosch.finanzas.data.remote.TransaccionResponse
import java.math.BigDecimal
import java.math.RoundingMode

// Errores con el mismo formato que los de la API, para que las pantallas los traten igual.
internal fun noExiste(mensaje: String) = ApiException(mensaje, codigoHttp = 404)

internal fun conflicto(mensaje: String) = ApiException(mensaje, codigoHttp = 409)

internal fun invalido(campo: String, mensaje: String) =
    ApiException(mensaje, mapOf(campo to mensaje), 400)

// Regla del contrato: máximo 10 enteros y 2 decimales. Devuelve el importe con 2 decimales.
internal fun normalizarImporte(valor: BigDecimal, campo: String): BigDecimal {
    val simple = valor.stripTrailingZeros()
    val decimales = maxOf(simple.scale(), 0)
    val enteros = simple.precision() - simple.scale()
    if (decimales > 2 || enteros > 10) {
        throw invalido(campo, "Admite como máximo 10 enteros y 2 decimales")
    }
    return valor.setScale(2, RoundingMode.UNNECESSARY)
}

// Saldo = saldo inicial + ingresos - gastos. Nunca se guarda: se calcula al leer.
internal fun CuentaGuardada.aRespuesta(transacciones: List<TransaccionResponse>): CuentaResponse {
    val saldo = transacciones
        .filter { it.cuentaId == id }
        .fold(saldoInicial) { acumulado, t ->
            if (t.tipo == TipoCategoria.INGRESO) acumulado + t.importe else acumulado - t.importe
        }
    return CuentaResponse(
        id = id,
        nombre = nombre,
        saldoInicial = saldoInicial,
        saldo = saldo,
        creadoEn = creadoEn
    )
}