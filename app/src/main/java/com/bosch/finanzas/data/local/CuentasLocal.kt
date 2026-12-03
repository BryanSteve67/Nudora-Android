package com.bosch.finanzas.data.local

import com.bosch.finanzas.data.CuentasFuente
import com.bosch.finanzas.data.remote.CuentaResponse
import java.math.BigDecimal
import java.time.Instant

class CuentasLocal(private val base: BaseLocal) : CuentasFuente {

    override suspend fun listar(): Result<List<CuentaResponse>> = base.leer { d ->
        d.cuentas.sortedBy { it.id }.map { it.aRespuesta(d.transacciones) }
    }

    override suspend fun crear(nombre: String, saldoInicial: BigDecimal?): Result<CuentaResponse> =
        base.modificar { d ->
            val limpio = validarNombre(nombre)
            val saldo = normalizarImporte(saldoInicial ?: BigDecimal.ZERO, "saldoInicial")
            if (d.cuentas.any { it.nombre == limpio }) throw conflicto("Ya tienes una cuenta con ese nombre")

            val nueva = CuentaGuardada(d.siguienteId, limpio, saldo, Instant.now().toString())
            d.copy(siguienteId = d.siguienteId + 1, cuentas = d.cuentas + nueva) to
                    nueva.aRespuesta(emptyList())
        }

    override suspend fun modificar(
        id: Long,
        nombre: String,
        saldoInicial: BigDecimal
    ): Result<CuentaResponse> = base.modificar { d ->
        val actual = d.cuentas.firstOrNull { it.id == id } ?: throw noExiste("Esa cuenta ya no existe")
        val limpio = validarNombre(nombre)
        val saldo = normalizarImporte(saldoInicial, "saldoInicial")
        if (d.cuentas.any { it.id != id && it.nombre == limpio }) {
            throw conflicto("Ya tienes una cuenta con ese nombre")
        }

        val nueva = actual.copy(nombre = limpio, saldoInicial = saldo)
        d.copy(cuentas = d.cuentas.map { if (it.id == id) nueva else it }) to
                nueva.aRespuesta(d.transacciones)
    }

    override suspend fun borrar(id: Long, confirmar: Boolean): Result<Unit> = base.modificar { d ->
        if (d.cuentas.none { it.id == id }) throw noExiste("Esa cuenta ya no existe")
        // Igual que el servidor: con transacciones hace falta confirmar para borrar todo.
        val tieneTransacciones = d.transacciones.any { it.cuentaId == id }
        if (tieneTransacciones && !confirmar) {
            throw conflicto("No se puede eliminar la cuenta sin confirmarlo")
        }

        d.copy(
            cuentas = d.cuentas.filter { it.id != id },
            transacciones = d.transacciones.filter { it.cuentaId != id }
        ) to Unit
    }

    private fun validarNombre(nombre: String): String {
        val limpio = nombre.trim()
        if (limpio.isEmpty()) throw invalido("nombre", "El nombre es obligatorio")
        if (limpio.length > 60) throw invalido("nombre", "El nombre no puede superar los 60 caracteres")
        return limpio
    }
}