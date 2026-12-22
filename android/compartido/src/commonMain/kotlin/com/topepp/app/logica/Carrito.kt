package com.topepp.app.logica

import com.topepp.app.data.Detalle
import com.topepp.app.data.Producto
import kotlinx.serialization.Serializable

const val CANTIDAD_MAXIMA = 999

/** Un producto con unas opciones concretas. */
@Serializable
data class Linea(
    val sku: String,
    val nombre: String,
    val foto: String,
    /** Precio de una unidad, en céntimos. */
    val precio: Int,
    val cantidad: Int,
    /** Clave de la opción -> id del valor. Identifican la variante aunque la web corrija sus textos. */
    val elegidas: Map<String, String> = emptyMap(),
    /** Lo mismo, con los textos que se muestran: «Talla» -> «M». */
    val opciones: Map<String, String> = emptyMap(),
    /** Qué trae cada unidad que se compra: «1 caja x 50 unidades». */
    val venta: String = "",
) {
    /** Ordenadas: si la web cambia el orden de las opciones, sigue siendo la misma línea. */
    val id get() = sku + elegidas.toList().sortedBy { it.first }.toMap()
    val subtotal get() = precio.toLong() * cantidad
}

fun List<Linea>.agregar(nueva: Linea): List<Linea> =
    if (none { it.id == nueva.id }) this + nueva
    else map { if (it.id == nueva.id) it.copy(cantidad = (it.cantidad + nueva.cantidad).coerceAtMost(CANTIDAD_MAXIMA)) else it }

/** Con cero, la línea se quita. */
fun List<Linea>.cambiarCantidad(id: String, cantidad: Int): List<Linea> =
    if (cantidad <= 0) filter { it.id != id }
    else map { if (it.id == id) it.copy(cantidad = cantidad.coerceAtMost(CANTIDAD_MAXIMA)) else it }

/**
 * DELICADO (dinero): pone al día una línea guardada en otra visita, con el precio del catálogo actual.
 * Devuelve null si el producto o la opción ya no existe, o si ya no se puede comprar.
 */
fun actualizar(linea: Linea, producto: Producto, detalle: Detalle): Linea? {
    val opciones = opcionesConNombre(detalle, linea.elegidas)
    if (opciones.size != linea.elegidas.size) return null
    val precio = precioElegido(producto, detalle, linea.elegidas) ?: return null
    return linea.copy(
        nombre = producto.nombre, foto = producto.foto, precio = precio, opciones = opciones, venta = producto.venta,
    )
}

/** DELICADO (dinero): vale para el prototipo. Con cobros reales, el total lo calcula el servidor. */
fun List<Linea>.total(): Long = sumOf { it.subtotal }

/** La tienda dice «en compras mayores a S/ 1000»: con 1000 exactos no basta. */
fun envioGratis(total: Long) = total > 100_000
