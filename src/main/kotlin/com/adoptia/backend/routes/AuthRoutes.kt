package com.adoptia.backend.routes

import com.adoptia.backend.data.UsuarioRepository
import com.adoptia.backend.data.model.LoginRequest
import com.adoptia.backend.data.model.LoginResponse
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

// Inicio de sesión: revisa los usuarios en MySQL de Railway.
fun Route.authRoutes(usuarios: UsuarioRepository) {

    post("/api/login") {
        val request = call.receive<LoginRequest>()
        val usuario = usuarios.login(request.usuario, request.password)

        if (usuario == null) {
            call.respond(HttpStatusCode.Unauthorized, "Credenciales inválidas")
            return@post
        }

        call.respond(
            LoginResponse(
                token = "local-token-${usuario.usuario}",
                rol = usuario.rol,
                nombre = usuario.nombre
            )
        )
    }
}