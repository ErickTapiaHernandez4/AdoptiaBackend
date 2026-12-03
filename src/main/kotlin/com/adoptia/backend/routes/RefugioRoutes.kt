package com.adoptia.backend.routes

import com.adoptia.backend.data.UsuarioRepository
import com.adoptia.backend.data.model.NuevoRefugio
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

// Refugios: el ADMINISTRADOR los registra; todos pueden ver sus datos de contacto.
fun Route.refugioRoutes(usuarios: UsuarioRepository) {

    get("/api/refugios") {
        call.respond(usuarios.listarRefugios())
    }

    post("/api/refugios") {
        val r = call.receive<NuevoRefugio>()
        val error = when {
            r.nombre.isBlank() || r.usuario.isBlank() || r.password.isBlank() ->
                "Nombre, usuario y contraseña son obligatorios"
            r.telefono.isBlank() && r.correo.isBlank() ->
                "Agrega al menos un teléfono o un correo de contacto"
            r.usuario.trim().contains(" ") -> "El usuario no puede tener espacios"
            r.password.length < 6 -> "La contraseña debe tener al menos 6 caracteres"
            usuarios.existe(r.usuario) -> "Ese usuario ya existe, elige otro"
            else -> null
        }
        if (error != null) {
            call.respond(HttpStatusCode.BadRequest, error)
            return@post
        }
        usuarios.registrarRefugio(r)
        call.respond(HttpStatusCode.Created, "Refugio registrado")
    }
}