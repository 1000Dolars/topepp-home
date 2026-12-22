package com.topepp.app.logica

import com.topepp.app.data.Producto
import kotlinx.serialization.Serializable
import java.text.Collator
import java.util.Locale

enum class Orden(val texto: String) {
    RECOMENDADOS("Recomendados"), MENOR_PRECIO("Menor precio"), MAYOR_PRECIO("Mayor precio"), NOMBRE("Nombre: A-Z")
}

enum class TipoFiltro { MARCA, TALLA, COLOR }

/** Dentro de un grupo basta con cumplir uno; entre grupos hay que cumplirlos todos. */
@Serializable
data class Filtros(
    val marcas: Set<String> = emptySet(),
    val tallas: Set<String> = emptySet(),
    val colores: Set<String> = emptySet(),
    /** En céntimos. */
    val desde: Int? = null,
    val hasta: Int? = null,
) {
    val activos get() = marcas.size + tallas.size + colores.size + listOfNotNull(desde, hasta).size

    fun elegidos(tipo: TipoFiltro) = when (tipo) {
        TipoFiltro.MARCA -> marcas
        TipoFiltro.TALLA -> tallas
        TipoFiltro.COLOR -> colores
    }

    fun alternar(tipo: TipoFiltro, valor: String): Filtros {
        val nuevos = elegidos(tipo).let { if (valor in it) it - valor else it + valor }
        return when (tipo) {
            TipoFiltro.MARCA -> copy(marcas = nuevos)
            TipoFiltro.TALLA -> copy(tallas = nuevos)
            TipoFiltro.COLOR -> copy(colores = nuevos)
        }
    }
}

class Faceta(val titulo: String, val tipo: TipoFiltro, val valores: List<Pair<String, Int>>)

private const val SIN_TALLA = "Sin talla indicada"

private fun Producto.valores(tipo: TipoFiltro): Set<String> = when (tipo) {
    TipoFiltro.MARCA -> marcas.toSet()
    TipoFiltro.TALLA -> opciones.filterKeys { "talla" in it || "numero" in it }.values.flatten().toSet()
        .ifEmpty { setOf(SIN_TALLA) }
    TipoFiltro.COLOR -> opciones.filterKeys { "color" in it }.values.flatten().toSet()
}

private fun Producto.cumple(f: Filtros) =
    TipoFiltro.entries.all { tipo ->
        val elegidos = f.elegidos(tipo)
        elegidos.isEmpty() || valores(tipo).any(elegidos::contains)
    } && (f.desde == null || max >= f.desde) && (f.hasta == null || min <= f.hasta)

fun filtrar(
    productos: List<Producto>,
    consulta: String = "",
    filtros: Filtros = Filtros(),
    orden: Orden = Orden.RECOMENDADOS,
): List<Producto> {
    val terminos = terminos(consulta)
    val visibles = productos.filter { coincide(it.busqueda, terminos) && it.cumple(filtros) }
    return when (orden) {
        Orden.RECOMENDADOS -> visibles
        Orden.MENOR_PRECIO -> visibles.sortedBy { it.min }
        Orden.MAYOR_PRECIO -> visibles.sortedByDescending { it.min }
        Orden.NOMBRE -> visibles.sortedWith(compareBy(Collator.getInstance(Locale.forLanguageTag("es"))) { it.nombre })
    }
}

private val trasIgual = Regex("=\\s*(\\d+)")
private val primerNumero = Regex("(\\d+)")

/** «2XL = 36» -> 36, «42» -> 42: ordena las tallas de menor a mayor. */
private fun numero(talla: String) =
    (trasIgual.find(talla) ?: primerNumero.find(talla))?.groupValues?.get(1)?.toInt() ?: 0

/**
 * Grupos de filtros con cuántos productos tiene cada valor. Omite los que no ayudan a elegir, salvo
 * los ya [elegidos]: aparecen aunque tengan cero, para poder quitarlos.
 */
fun facetas(productos: List<Producto>, elegidos: Filtros = Filtros()): List<Faceta> {
    fun contar(tipo: TipoFiltro) = (elegidos.elegidos(tipo).associateWith { 0 } +
        productos.flatMap { it.valores(tipo) }.groupingBy { it }.eachCount()).toList()
    val porCantidad = compareByDescending<Pair<String, Int>> { it.second }.thenBy { it.first }
    val porTalla = compareBy<Pair<String, Int>>({ numero(it.first) }, { it.first })
    val (sinTalla, tallas) = contar(TipoFiltro.TALLA).sortedWith(porTalla).partition { it.first == SIN_TALLA }
    val (guantes, otras) = tallas.partition { it.first.startsWith("Talla") }
    val (calzado, ropa) = otras.partition { (t, _) -> t.all(Char::isDigit) }
    return listOf(
        Faceta("Marca", TipoFiltro.MARCA, contar(TipoFiltro.MARCA).sortedWith(porCantidad)),
        Faceta("Talla de guante", TipoFiltro.TALLA, guantes),
        Faceta("Número de calzado", TipoFiltro.TALLA, calzado),
        Faceta("Talla de ropa", TipoFiltro.TALLA, ropa),
        Faceta("Productos sin talla", TipoFiltro.TALLA, if (tallas.isEmpty() && SIN_TALLA !in elegidos.tallas) emptyList() else sinTalla),
        Faceta("Color", TipoFiltro.COLOR, contar(TipoFiltro.COLOR).sortedWith(porCantidad)),
    ).filter { f ->
        f.valores.size >= (if (f.tipo == TipoFiltro.TALLA) 1 else 2) || f.valores.any { it.first in elegidos.elegidos(f.tipo) }
    }
}
