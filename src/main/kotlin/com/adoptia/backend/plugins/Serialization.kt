package com.adoptia.backend.plugins

import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.*
import kotlinx.serialization.json.Json

fun Application.configureSerialization() {
    install(ContentNegotiation) {
        // ignoreUnknownKeys: si la app manda un campo de más, no truena.
        json(Json(DefaultJson) { ignoreUnknownKeys = true })
    }
}