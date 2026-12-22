package com.topepp.app

import java.io.File

actual fun leerCatalogo(ruta: String): String = File(System.getProperty("catalogo"), ruta).readText()
