package com.adoptia.backend.data

import com.adoptia.backend.data.model.NuevoRefugio
import com.adoptia.backend.data.model.Refugio
import com.adoptia.backend.data.model.Usuario
import kotlinx.serialization.json.Json
import java.security.MessageDigest

// Usuarios guardados en MySQL de Railway (antes solo estaban en usuarios.json).
// Las contraseñas se guardan cifradas con SHA-256, nunca como texto.
class UsuarioRepository {

    // Al arrancar el servidor: crea la tabla y, si está vacía, carga los usuarios de usuarios.json.
    init {
        val vacia = Database.conexion().use { c ->
            c.createStatement().use { st ->
                st.executeUpdate(
                    """
                    CREATE TABLE IF NOT EXISTS usuarios (
                        usuario VARCHAR(100) PRIMARY KEY,
                        password_hash VARCHAR(64) NOT NULL,
                        rol VARCHAR(20) NOT NULL,
                        nombre VARCHAR(150) NOT NULL,
                        telefono VARCHAR(30) NOT NULL DEFAULT '',
                        correo VARCHAR(150) NOT NULL DEFAULT '',
                        direccion VARCHAR(255) NOT NULL DEFAULT ''
                    )
                    """.trimIndent()
                )
                st.executeQuery("SELECT COUNT(*) FROM usuarios").use { rs ->
                    rs.next()
                    rs.getInt(1) == 0
                }
            }
        }
        if (vacia) cargarUsuariosIniciales()
    }

    private fun cargarUsuariosIniciales() {
        val texto = this::class.java.classLoader
            .getResourceAsStream("usuarios.json")
            ?.bufferedReader()
            ?.readText()
            ?: "[]"
        val iniciales: List<Usuario> = Json.decodeFromString(texto)
        iniciales.forEach { insertar(it.usuario, it.password, it.rol, it.nombre) }
    }

    private fun cifrar(password: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(password.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

    private fun insertar(
        usuario: String,
        password: String,
        rol: String,
        nombre: String,
        telefono: String = "",
        correo: String = "",
        direccion: String = ""
    ) {
        Database.conexion().use { c ->
            c.prepareStatement(
                "INSERT INTO usuarios (usuario, password_hash, rol, nombre, telefono, correo, direccion) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)"
            ).use { ps ->
                ps.setString(1, usuario)
                ps.setString(2, cifrar(password))
                ps.setString(3, rol)
                ps.setString(4, nombre)
                ps.setString(5, telefono)
                ps.setString(6, correo)
                ps.setString(7, direccion)
                ps.executeUpdate()
            }
        }
    }

    // Regresa el usuario si la contraseña coincide; null si no.
    fun login(usuario: String, password: String): Usuario? =
        Database.conexion().use { c ->
            c.prepareStatement(
                "SELECT usuario, rol, nombre FROM usuarios WHERE usuario = ? AND password_hash = ?"
            ).use { ps ->
                ps.setString(1, usuario.trim())
                ps.setString(2, cifrar(password))
                ps.executeQuery().use { rs ->
                    if (rs.next()) {
                        Usuario(
                            usuario = rs.getString("usuario"),
                            password = "",
                            rol = rs.getString("rol"),
                            nombre = rs.getString("nombre")
                        )
                    } else {
                        null
                    }
                }
            }
        }

    fun existe(usuario: String): Boolean =
        Database.conexion().use { c ->
            c.prepareStatement("SELECT 1 FROM usuarios WHERE usuario = ?").use { ps ->
                ps.setString(1, usuario.trim())
                ps.executeQuery().use { rs -> rs.next() }
            }
        }

    fun registrarRefugio(r: NuevoRefugio) =
        insertar(
            usuario = r.usuario.trim(),
            password = r.password,
            rol = "REFUGIO",
            nombre = r.nombre.trim(),
            telefono = r.telefono.trim(),
            correo = r.correo.trim(),
            direccion = r.direccion.trim()
        )

    fun listarRefugios(): List<Refugio> =
        Database.conexion().use { c ->
            c.createStatement().use { st ->
                st.executeQuery(
                    "SELECT usuario, nombre, telefono, correo, direccion " +
                            "FROM usuarios WHERE rol = 'REFUGIO' ORDER BY nombre"
                ).use { rs ->
                    val lista = mutableListOf<Refugio>()
                    while (rs.next()) {
                        lista.add(
                            Refugio(
                                usuario = rs.getString("usuario"),
                                nombre = rs.getString("nombre"),
                                telefono = rs.getString("telefono"),
                                correo = rs.getString("correo"),
                                direccion = rs.getString("direccion")
                            )
                        )
                    }
                    lista
                }
            }
        }
}