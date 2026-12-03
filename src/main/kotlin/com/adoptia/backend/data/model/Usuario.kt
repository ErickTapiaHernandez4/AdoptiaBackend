package com.adoptia.backend.data.model

import kotlinx.serialization.Serializable

// Usuario tal como viene en usuarios.json (solo se usa para cargar los usuarios iniciales).
@Serializable
data class Usuario(
    val usuario: String,
    val password: String,
    val rol: String,
    val nombre: String
)

@Serializable
data class LoginRequest(
    val usuario: String,
    val password: String
)

@Serializable
data class LoginResponse(
    val token: String,
    val rol: String,
    val nombre: String
)

// Refugio con sus datos de contacto (lo que ven el administrador y los clientes).
@Serializable
data class Refugio(
    val usuario: String,
    val nombre: String,
    val telefono: String = "",
    val correo: String = "",
    val direccion: String = ""
)

// Lo que manda el administrador para registrar un refugio nuevo.
@Serializable
data class NuevoRefugio(
    val usuario: String,
    val password: String,
    val nombre: String,
    val telefono: String = "",
    val correo: String = "",
    val direccion: String = ""
)