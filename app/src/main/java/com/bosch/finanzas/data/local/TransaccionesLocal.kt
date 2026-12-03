package com.bosch.finanzas.data.local

import com.bosch.finanzas.data.TransaccionesFuente
import com.bosch.finanzas.data.remote.CategoriaResponse
import com.bosch.finanzas.data.remote.TransaccionResponse
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

class TransaccionesLocal(private val base: BaseLocal) : TransaccionesFuente {

    override suspend fun listar(cuentaId: Long): Result<List<TransaccionResponse>> = base.leer { d ->
        exigirCuenta(d, cuentaId)
        d.transacciones.filter { it.cuentaId == cuentaId }
    }

    override suspend fun obtener(cuentaId: Long, transaccionId: Long): Result<TransaccionResponse> =
        base.leer { d ->
            exigirCuenta(d, cuentaId)
            buscar(d, cuentaId, transaccionId)
        }

    override suspend fun crear(
        cuentaId: Long,
        categoriaId: Long,
        importe: BigDecimal,
        fecha: LocalDate,
        descripcion: String
    ): Result<TransaccionResponse> = base.modificar { d ->
        exigirCuenta(d, cuentaId)
        val datos = validar(d, categoriaId, importe, descripcion)

        val nueva = TransaccionResponse(
            id = d.siguienteId,
            cuentaId = cuentaId,
            categoriaId = datos.categoria.id,
            categoriaNombre = datos.categoria.nombre,
            tipo = datos.categoria.tipo, // el tipo sale de la categoría, como en el servidor
            importe = datos.importe,
            fecha = fecha,
            descripcion = datos.descripcion,
            creadoEn = Instant.now().toString()
        )
        d.copy(siguienteId = d.siguienteId + 1, transacciones = d.transacciones + nueva) to nueva
    }

    override suspend fun modificar(
        cuentaId: Long,
        transaccionId: Long,
        categoriaId: Long,
        importe: BigDecimal,
        fecha: LocalDate,
        descripcion: String
    ): Result<TransaccionResponse> = base.modificar { d ->
        exigirCuenta(d, cuentaId)
        val actual = buscar(d, cuentaId, transaccionId)
        val datos = validar(d, categoriaId, importe, descripcion)

        // Sustitución completa; se conservan el id, la cuenta y la fecha de creación.
        val nueva = actual.copy(
            categoriaId = datos.categoria.id,
            categoriaNombre = datos.categoria.nombre,
            tipo = datos.categoria.tipo,
            importe = datos.importe,
            fecha = fecha,
            descripcion = datos.descripcion
        )
        d.copy(transacciones = d.transacciones.map { if (it.id == transaccionId) nueva else it }) to nueva
    }

    override suspend fun borrar(cuentaId: Long, transaccionId: Long): Result<Unit> = base.modificar { d ->
        exigirCuenta(d, cuentaId)
        buscar(d, cuentaId, transaccionId)
        d.copy(transacciones = d.transacciones.filter { it.id != transaccionId }) to Unit
    }

    private fun exigirCuenta(d: DatosInvitado, cuentaId: Long) {
        if (d.cuentas.none { it.id == cuentaId }) throw noExiste("Esa cuenta ya no existe")
    }

    // La transacción debe existir y pertenecer a esa cuenta.
    private fun buscar(d: DatosInvitado, cuentaId: Long, transaccionId: Long): TransaccionResponse =
        d.transacciones.firstOrNull { it.id == transaccionId && it.cuentaId == cuentaId }
            ?: throw noExiste("Esa transacción ya no existe")

    private class DatosValidados(
        val categoria: CategoriaResponse,
        val importe: BigDecimal,
        val descripcion: String?
    )

    private fun validar(
        d: DatosInvitado,
        categoriaId: Long,
        importe: BigDecimal,
        descripcion: String
    ): DatosValidados {
        if (importe.signum() <= 0) throw invalido("importe", "El importe debe ser mayor que 0")
        val importeOk = normalizarImporte(importe, "importe")

        val categoria = d.categorias.firstOrNull { it.id == categoriaId }
            ?: throw invalido("categoriaId", "La categoría no existe")

        val texto = descripcion.trim()
        if (texto.length > 255) {
            throw invalido("descripcion", "La descripción no puede superar los 255 caracteres")
        }
        return DatosValidados(categoria, importeOk, texto.takeIf { it.isNotEmpty() })
    }
}