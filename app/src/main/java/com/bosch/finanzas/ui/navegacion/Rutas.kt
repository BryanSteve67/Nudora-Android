package com.bosch.finanzas.ui.navegacion

import kotlinx.serialization.Serializable

@Serializable
data class LoginRoute(val sesionCaducada: Boolean = false)

@Serializable
data object RegistroRoute

@Serializable
data object CuentasRoute

@Serializable
data class TransaccionesRoute(val cuentaId: Long, val cuentaNombre: String)

@Serializable
data class NuevaTransaccionRoute(val cuentaId: Long)

@Serializable
data class EditarTransaccionRoute(val cuentaId: Long, val transaccionId: Long)

@Serializable
data object ResumenRoute

@Serializable
data object CategoriasRoute