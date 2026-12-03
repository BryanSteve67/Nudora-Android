package com.bosch.finanzas.data.remote

import java.math.BigDecimal
import java.time.LocalDate
import kotlinx.serialization.Serializable

@Serializable
enum class TipoCategoria { INGRESO, GASTO }

@Serializable
data class TransaccionResponse(
    val id: Long,
    val cuentaId: Long,
    val categoriaId: Long,
    val categoriaNombre: String,
    val tipo: TipoCategoria,
    @Serializable(with = BigDecimalSerializer::class) val importe: BigDecimal,
    @Serializable(with = LocalDateSerializer::class) val fecha: LocalDate,
    val descripcion: String? = null,
    val creadoEn: String
)

// Si descripcion es null, el campo no se envía (es opcional en el contrato).
@Serializable
data class TransaccionRequest(
    val categoriaId: Long,
    @Serializable(with = BigDecimalSerializer::class) val importe: BigDecimal,
    @Serializable(with = LocalDateSerializer::class) val fecha: LocalDate,
    val descripcion: String? = null
)

