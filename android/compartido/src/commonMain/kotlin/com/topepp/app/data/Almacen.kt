package com.topepp.app.data

/** Lo poco que la app deja en el teléfono. Cada sistema lo guarda a su manera. */
interface Almacen {
    fun texto(clave: String): String?
    /** false si no existe. */
    fun logico(clave: String): Boolean
    /** 0 si no existe. */
    fun entero(clave: String): Long
    /** Escribe en el orden recibido: iOS puede cortarse a la mitad. null borra la clave. */
    fun guardar(cambios: List<Pair<String, Any?>>)
}
