package com.topepp.app.data

import platform.Foundation.NSUserDefaults

/** Mismas claves que en Android. Aquí cada clave se escribe por separado: por eso importa el orden. */
class AlmacenIos : Almacen {
    private val disco = NSUserDefaults.standardUserDefaults

    override fun texto(clave: String): String? = disco.stringForKey(clave)
    override fun logico(clave: String) = disco.boolForKey(clave)
    override fun entero(clave: String): Long = disco.integerForKey(clave)

    override fun guardar(cambios: List<Pair<String, Any?>>) {
        for ((clave, valor) in cambios) when (valor) {
            null -> disco.removeObjectForKey(clave)
            is String -> disco.setObject(valor, clave)
            is Boolean -> disco.setBool(valor, clave)
            is Long -> disco.setInteger(valor, clave)
            else -> error("Tipo sin guardar: $clave")
        }
    }
}
