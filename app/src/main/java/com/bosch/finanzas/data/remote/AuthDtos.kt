package com.bosch.finanzas.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(val email: String, val contrasena: String)

@Serializable
data class LoginResponse(val token: String, val tipo: String, val caducaEn: String)

@Serializable
data class RegistroRequest(val email: String, val contrasena: String, val nombre: String)

@Serializable
data class UsuarioResponse(val id: Long, val email: String, val nombre: String, val creadoEn: String)