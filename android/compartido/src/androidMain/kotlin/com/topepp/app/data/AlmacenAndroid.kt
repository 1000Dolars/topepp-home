package com.topepp.app.data

import android.content.Context

/** DELICADO: mismo archivo y mismos tipos que la primera versión. Si cambian, quien actualice pierde su carrito. */
class AlmacenAndroid(contexto: Context) : Almacen {
    private val disco = contexto.getSharedPreferences("carrito", Context.MODE_PRIVATE)

    override fun texto(clave: String): String? = disco.getString(clave, null)
    override fun logico(clave: String) = disco.getBoolean(clave, false)
    override fun entero(clave: String) = disco.getLong(clave, 0)

    /** En una sola escritura: o se guarda todo, o nada. */
    override fun guardar(cambios: List<Pair<String, Any?>>) {
        val edicion = disco.edit()
        for ((clave, valor) in cambios) when (valor) {
            null -> edicion.remove(clave)
            is String -> edicion.putString(clave, valor)
            is Boolean -> edicion.putBoolean(clave, valor)
            is Long -> edicion.putLong(clave, valor)
            else -> error("Tipo sin guardar: $clave")
        }
        edicion.apply()
    }
}
