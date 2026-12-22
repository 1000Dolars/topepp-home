package com.topepp.app.logica

/** «Protección» -> «proteccion». */
fun normalizar(texto: String): String =
    descomponer(texto).filter { it.category != CharCategory.NON_SPACING_MARK }.lowercase()

private val prefijo = Regex("^topepp(?=\\d)", RegexOption.IGNORE_CASE)

private val prefijoSuelto = Regex("\\btopepp[\\s-]+(?=\\d{3,})")

/** Todo tipo de espacio pasa a ser uno normal: «\\s» no incluye los mismos en Android y en iOS. */
private fun unirEspacios(texto: String) = texto.map { if (it.isWhitespace()) ' ' else it }.joinToString("")

/** TOPEPP1043 -> #1043: si no, buscar la marca «topepp» encontraría casi todos los códigos. */
fun codigoBuscable(sku: String) = sku.replace(prefijo, "#")

/** Cada palabra con sus singulares: «arneses» también encuentra «arnes». Misma regla que tp.js. */
fun terminos(consulta: String): List<List<String>> =
    // «topepp 1043»: basta con el número, que está en el código.
    unirEspacios(normalizar(consulta)).replace(prefijoSuelto, "").split(' ').filter { it.isNotEmpty() }.map(::codigoBuscable).map { palabra ->
        listOf(palabra) + listOf(palabra.removeSuffix("s"), palabra.removeSuffix("es"))
            .filter { it != palabra && it.length >= 4 }
    }

/** Deben aparecer todas las palabras, en cualquier orden. */
fun coincide(texto: String, terminos: List<List<String>>): Boolean =
    terminos.all { formas -> formas.any(texto::contains) }
