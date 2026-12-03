package com.bosch.finanzas.data.remote

import kotlinx.serialization.Serializable

// Formato de error del backend (ProblemDetail). Según el contrato,
// "errores" solo aparece en las validaciones (400).
@Serializable
data class ErrorResponse(
    val status: Int? = null,
    val title: String? = null,
    val detail: String? = null,
    val instance: String? = null,
    val errores: Map<String, String>? = null
)