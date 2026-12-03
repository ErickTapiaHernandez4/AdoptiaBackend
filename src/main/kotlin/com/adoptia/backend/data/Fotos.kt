package com.adoptia.backend.data

import java.awt.Color
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.Base64
import javax.imageio.ImageIO

// Reduce las fotos que suben los refugios para que no pesen mucho en la base de datos.
object Fotos {

    // Recibe la foto en Base64 y regresa otra en Base64: JPEG de máximo 800 px por lado.
    fun reducir(base64: String?, maximo: Int = 800): String? {
        if (base64.isNullOrBlank()) return null

        val bytes = Base64.getMimeDecoder().decode(base64.substringAfter("base64,"))
        val original = ImageIO.read(ByteArrayInputStream(bytes))
            ?: throw IllegalArgumentException("Formato de foto no soportado, usa JPG o PNG")

        val factor = minOf(1.0, maximo.toDouble() / maxOf(original.width, original.height))
        val ancho = maxOf(1, (original.width * factor).toInt())
        val alto = maxOf(1, (original.height * factor).toInt())

        // Fondo blanco por si la imagen es PNG con transparencia
        val nueva = BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB)
        val g = nueva.createGraphics()
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR)
        g.color = Color.WHITE
        g.fillRect(0, 0, ancho, alto)
        g.drawImage(original, 0, 0, ancho, alto, null)
        g.dispose()

        val salida = ByteArrayOutputStream()
        ImageIO.write(nueva, "jpg", salida)
        return Base64.getEncoder().encodeToString(salida.toByteArray())
    }
}