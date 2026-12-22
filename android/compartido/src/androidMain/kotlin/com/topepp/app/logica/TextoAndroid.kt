package com.topepp.app.logica

import java.text.Collator
import java.text.Normalizer
import java.util.Locale

actual fun descomponer(texto: String): String = Normalizer.normalize(texto, Normalizer.Form.NFD)

actual fun comparadorEspanol(): Comparator<String> {
    val orden = Collator.getInstance(Locale.forLanguageTag("es"))
    return Comparator { a, b -> orden.compare(a, b) }
}
