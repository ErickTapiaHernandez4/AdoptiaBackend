package com.adoptia.backend.plugins

import com.adoptia.backend.data.UsuarioRepository
import com.adoptia.backend.routes.authRoutes
import com.adoptia.backend.routes.mascotaRoutes
import com.adoptia.backend.routes.refugioRoutes
import io.ktor.server.application.*
import io.ktor.server.routing.*

fun Application.configureRouting() {
    val usuarios = UsuarioRepository()

    routing {
        authRoutes(usuarios)
        refugioRoutes(usuarios)
        mascotaRoutes()
    }
}