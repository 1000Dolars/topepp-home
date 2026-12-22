package com.topepp.app

import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSProcessInfo
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.stringWithContentsOfFile

@OptIn(ExperimentalForeignApi::class)
actual fun leerCatalogo(ruta: String): String {
    val carpeta = checkNotNull(NSProcessInfo.processInfo.environment["CATALOGO"]) { "Falta CATALOGO" }
    return checkNotNull(NSString.stringWithContentsOfFile("$carpeta/$ruta", NSUTF8StringEncoding, null)) { ruta }
}
