package com.topepp.app.logica

/** Separa cada letra de su tilde: «é» -> «e» + «´». */
expect fun descomponer(texto: String): String

/** Orden alfabético español: la ñ va después de la n, y las tildes y mayúsculas no separan palabras. */
expect fun comparadorEspanol(): Comparator<String>
