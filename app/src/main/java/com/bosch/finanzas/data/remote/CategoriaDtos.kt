package com.bosch.finanzas.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class CategoriaResponse(
    val id: Long,
    val nombre: String,
    val tipo: TipoCategoria,
    val creadoEn: String
)

@Serializable
data class CategoriaRequest(val nombre: String, val tipo: TipoCategoria)

// Para renombrar solo se envía el nombre: el tipo no cambia.
@Serializable
data class RenombrarCategoriaRequest(val nombre: String)
