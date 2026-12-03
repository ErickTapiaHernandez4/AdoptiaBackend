package com.adoptia.backend.routes

import com.adoptia.backend.data.Fotos
import com.adoptia.backend.data.MascotaRepository
import com.adoptia.backend.data.model.Mascota
import com.adoptia.backend.data.model.Solicitud
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.mascotaRoutes() {
    val repo = MascotaRepository()

    get("/api/mascotas") {
        call.respond(repo.listarMascotas())
    }

    // El refugio publica una mascota (con foto opcional)
    post("/api/mascotas") {
        val mascota = call.receive<Mascota>()
        if (mascota.nombre.isBlank() || mascota.tipo.isBlank() || mascota.edad.isBlank()) {
            call.respond(HttpStatusCode.BadRequest, "Nombre, tipo y edad son obligatorios")
            return@post
        }
        val foto = try {
            Fotos.reducir(mascota.foto)
        } catch (e: Exception) {
            call.respond(HttpStatusCode.BadRequest, "No se pudo leer la foto, usa JPG o PNG")
            return@post
        }
        repo.agregarMascota(mascota.copy(foto = foto))
        call.respond(HttpStatusCode.Created, "ok")
    }

    // El refugio elimina una de sus mascotas
    delete("/api/mascotas/{id}") {
        val id = call.parameters["id"]?.toIntOrNull()
        if (id == null) {
            call.respond(HttpStatusCode.BadRequest, "Mascota inválida")
            return@delete
        }
        repo.eliminarMascota(id)
        call.respond("ok")
    }

    get("/api/solicitudes") {
        call.respond(repo.listarSolicitudes())
    }

    post("/api/solicitudes") {
        val solicitud = call.receive<Solicitud>()
        repo.crearSolicitud(solicitud.mascotaId, solicitud.cliente)
        call.respond(HttpStatusCode.Created, "ok")
    }

    // accion: "aprobar" o "rechazar"
    post("/api/solicitudes/{id}/{accion}") {
        val id = call.parameters["id"]?.toIntOrNull()
        val accion = call.parameters["accion"]
        if (id == null || (accion != "aprobar" && accion != "rechazar")) {
            call.respond(HttpStatusCode.BadRequest, "Solicitud inválida")
            return@post
        }
        repo.cambiarEstado(id, if (accion == "aprobar") "APROBADA" else "RECHAZADA")
        call.respond("ok")
    }
}