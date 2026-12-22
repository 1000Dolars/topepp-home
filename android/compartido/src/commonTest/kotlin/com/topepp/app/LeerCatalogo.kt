package com.topepp.app

/** Lee un archivo del catálogo que va dentro de la app. Gradle le pasa la carpeta a cada sistema. */
expect fun leerCatalogo(ruta: String): String
