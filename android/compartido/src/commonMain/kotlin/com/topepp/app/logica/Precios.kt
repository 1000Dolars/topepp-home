package com.topepp.app.logica

import com.topepp.app.data.Detalle
import com.topepp.app.data.Producto
import com.topepp.app.data.Variante

/** 123405 -> «S/ 1,234.05», como en la tienda. */
fun soles(centimos: Long): String {
    // Del revés, para agrupar de tres en tres desde las unidades.
    val enteros = (centimos / 100).toString().reversed().chunked(3).joinToString(",").reversed()
    return "S/ $enteros." + (centimos % 100).toString().padStart(2, '0')
}

fun soles(centimos: Int) = soles(centimos.toLong())

fun textoPrecio(p: Producto) = if (p.min == p.max) soles(p.min) else "${soles(p.min)} – ${soles(p.max)}"

/** La variante que coincide con todo lo elegido. [elegidas]: clave de la opción -> id del valor. */
fun varianteElegida(detalle: Detalle, elegidas: Map<String, String>): Variante? =
    detalle.variantes.find { it.opciones == elegidas }

/** Precio en céntimos, o null si aún no se puede comprar (faltan opciones, no existe o solo se cotiza). */
fun precioElegido(producto: Producto, detalle: Detalle, elegidas: Map<String, String>): Int? = when {
    producto.soloCotizar || detalle.opciones.any { it.clave !in elegidas } -> null
    detalle.variantes.isEmpty() -> producto.min
    else -> varianteElegida(detalle, elegidas)?.precio
}

/** Lo elegido, con los textos que se muestran: «Talla» -> «M». */
fun opcionesConNombre(detalle: Detalle, elegidas: Map<String, String>): Map<String, String> =
    detalle.opciones.mapNotNull { o ->
        o.valores.find { it.id == elegidas[o.clave] }?.let { o.nombre to it.nombre }
    }.toMap()

/** Valores de una opción compatibles con el resto de lo elegido. */
fun disponibles(detalle: Detalle, clave: String, elegidas: Map<String, String>): Set<String> {
    if (detalle.variantes.isEmpty()) {
        return detalle.opciones.first { it.clave == clave }.valores.mapTo(mutableSetOf()) { it.id }
    }
    val resto = elegidas - clave
    return detalle.variantes.filter { v -> resto.all { (k, valor) -> v.opciones[k] == valor } }
        .mapNotNullTo(mutableSetOf()) { it.opciones[clave] }
}
