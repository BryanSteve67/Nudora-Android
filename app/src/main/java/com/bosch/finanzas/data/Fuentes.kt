package com.bosch.finanzas.data

import com.bosch.finanzas.data.remote.CategoriaResponse
import com.bosch.finanzas.data.remote.CuentaResponse
import com.bosch.finanzas.data.remote.TransaccionResponse
import java.math.BigDecimal
import java.time.LocalDate
import com.bosch.finanzas.data.local.CategoriasLocal
import com.bosch.finanzas.data.local.CuentasLocal
import com.bosch.finanzas.data.local.InvitadoLocal
import com.bosch.finanzas.data.local.TransaccionesLocal

// Una "fuente de datos" es de dónde salen los datos: la API del servidor o (más adelante) el móvil.
// Los ViewModel dependen de estas interfaces, no de la API concreta.

interface CuentasFuente {
    suspend fun listar(): Result<List<CuentaResponse>>
    suspend fun crear(nombre: String, saldoInicial: BigDecimal?): Result<CuentaResponse>
    suspend fun modificar(id: Long, nombre: String, saldoInicial: BigDecimal): Result<CuentaResponse>
    suspend fun borrar(id: Long, confirmar: Boolean): Result<Unit>
}

interface TransaccionesFuente {
    suspend fun listar(cuentaId: Long): Result<List<TransaccionResponse>>
    suspend fun obtener(cuentaId: Long, transaccionId: Long): Result<TransaccionResponse>
    suspend fun crear(
        cuentaId: Long,
        categoriaId: Long,
        importe: BigDecimal,
        fecha: LocalDate,
        descripcion: String
    ): Result<TransaccionResponse>

    suspend fun modificar(
        cuentaId: Long,
        transaccionId: Long,
        categoriaId: Long,
        importe: BigDecimal,
        fecha: LocalDate,
        descripcion: String
    ): Result<TransaccionResponse>

    suspend fun borrar(cuentaId: Long, transaccionId: Long): Result<Unit>
}

// Solo lectura: en modo invitado las categorías serán fijas.
interface CategoriasFuente {
    suspend fun listar(): Result<List<CategoriaResponse>>
}

// Punto único donde se decide qué fuente usar según el tipo de sesión.
object Fuentes {
    fun cuentas(): CuentasFuente =
        if (TokenStore.esInvitado()) CuentasLocal(InvitadoLocal.base) else CuentasRepository()

    fun transacciones(): TransaccionesFuente =
        if (TokenStore.esInvitado()) TransaccionesLocal(InvitadoLocal.base) else TransaccionesRepository()

    fun categorias(): CategoriasFuente =
        if (TokenStore.esInvitado()) CategoriasLocal(InvitadoLocal.base) else CategoriasRepository()
}