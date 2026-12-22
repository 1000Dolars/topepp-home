package com.topepp.app.logica

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSLocale
import platform.Foundation.NSMakeRange
import platform.Foundation.NSString
import platform.Foundation.compare
import platform.Foundation.create
import platform.Foundation.decomposedStringWithCanonicalMapping

@OptIn(BetaInteropApi::class)
actual fun descomponer(texto: String): String = NSString.create(string = texto).decomposedStringWithCanonicalMapping

@OptIn(BetaInteropApi::class, ExperimentalForeignApi::class)
actual fun comparadorEspanol(): Comparator<String> {
    val espanol = NSLocale("es")
    return Comparator { a, b ->
        NSString.create(string = a).compare(b, 0u, NSMakeRange(0u, a.length.toULong()), espanol).toInt()
    }
}
