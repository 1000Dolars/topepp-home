package com.topepp.app.logica

import java.text.Normalizer
import java.util.Locale

private val tildes = Regex("\\p{Mn}+")
private val espacios = Regex("\\s+")

/** «Protección» -> «proteccion». */
fun normalizar(texto: String): String =
    Normalizer.normalize(texto, Normalizer.Form.NFD).replace(tildes, "").lowercase(Locale.ROOT)

private val prefijo = Regex("^topepp(?=\\d)", RegexOption.IGNORE_CASE)

private val prefijoSuelto = Regex("\\btopepp[\\s-]+(?=\\d{3,})")

/** TOPEPP1043 -> #1043: si no, buscar la marca «topepp» encontraría casi todos los códigos. */
fun codigoBuscable(sku: String) = sku.replace(prefijo, "#")

/** Cada palabra con sus singulares: «arneses» también encuentra «arnes». Misma regla que tp.js. */
fun terminos(consulta: String): List<List<String>> =
    // «topepp 1043»: basta con el número, que está en el código.
    normalizar(consulta).replace(prefijoSuelto, "").split(espacios).filter { it.isNotEmpty() }.map(::codigoBuscable).map { palabra ->
        listOf(palabra) + listOf(palabra.removeSuffix("s"), palabra.removeSuffix("es"))
            .filter { it != palabra && it.length >= 4 }
    }

/** Deben aparecer todas las palabras, en cualquier orden. */
fun coincide(texto: String, terminos: List<List<String>>): Boolean =
    terminos.all { formas -> formas.any(texto::contains) }
