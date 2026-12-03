package com.bosch.finanzas.data

// Error "listo para mostrar": mensaje en español, los errores de validación
// por campo (si el servidor los envió) y el código HTTP (si lo hubo).
class ApiException(
    mensaje: String,
    val erroresPorCampo: Map<String, String> = emptyMap(),
    val codigoHttp: Int? = null
) : Exception(mensaje)