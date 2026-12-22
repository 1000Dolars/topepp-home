package com.topepp.app.data

import com.topepp.app.logica.codigoBuscable
import com.topepp.app.logica.normalizar
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Los archivos los genera scripts/exportar_app.py. Los precios van en céntimos. */
val json = Json { ignoreUnknownKeys = true }

@Serializable
data class Indice(
    val empresa: Empresa,
    val epp: List<Zona>,
    val industrial: List<String>,
    val otros: List<String>,
    val portada: List<Int>,
    val categorias: List<Categoria>,
    val productos: List<Producto>,
)

@Serializable
data class Empresa(val whatsapp: String, val telefonos: List<String>, val correo: String, val direccion: String)

/** Zona del cuerpo que protege. La primera categoría es la principal. */
@Serializable
data class Zona(val nombre: String, val categorias: List<String>)

@Serializable
data class Categoria(
    val id: String,
    val nombre: String,
    /** Nombre sin ambigüedad: «Rodilleras: Para soldar». */
    val titulo: String,
    val foto: String,
    val hijas: List<String>,
    /** Posiciones en la lista de productos. */
    val productos: List<Int>,
)

@Serializable
data class Producto(
    val sku: String,
    val nombre: String,
    val min: Int,
    val max: Int,
    val marcas: List<String> = emptyList(),
    val foto: String = "",
    val tipo: String = "",
    val venta: String = "",
    val grupo: String = "",
    val opciones: Map<String, List<String>> = emptyMap(),
    val destacado: Boolean = false,
    /** El precio depende de la opción y no tenemos el de cada una. */
    val soloCotizar: Boolean = false,
    /** Nombre de su categoría. No viene en el archivo: lo rellena [Catalogo]. */
    val categoria: String = "",
) {
    /** Se normaliza una sola vez, no en cada tecla del buscador. */
    val busqueda by lazy(LazyThreadSafetyMode.PUBLICATION) {
        normalizar((listOf(nombre, codigoBuscable(sku), tipo, categoria) + marcas).joinToString(" "))
    }
}

@Serializable
data class Detalle(
    val fotos: List<String> = emptyList(),
    val resumen: List<Bloque> = emptyList(),
    val descripcion: List<Bloque> = emptyList(),
    val atributos: List<List<String>> = emptyList(),
    val opciones: List<Opcion> = emptyList(),
    val variantes: List<Variante> = emptyList(),
    /** PDF de la ficha técnica; vacío si no hay. */
    val ficha: String = "",
)

/** Trozo de descripción: título (h), párrafo (p), punto (li) o fila de tabla (tr). */
@Serializable
data class Bloque(
    @SerialName("t") val tipo: String,
    @SerialName("x") val texto: String = "",
    /** Caracteres iniciales en negrita. */
    @SerialName("b") val negrita: Int = 0,
    @SerialName("c") val celdas: List<String> = emptyList(),
)

@Serializable
data class Opcion(val clave: String, val nombre: String, val valores: List<Valor>)

@Serializable
data class Valor(val id: String, val nombre: String)

@Serializable
data class Variante(val opciones: Map<String, String>, val precio: Int, val foto: String = "")

/** El índice, con accesos rápidos por SKU y por categoría. */
class Catalogo(indice: Indice) {
    val empresa = indice.empresa
    val epp = indice.epp
    val industrial = indice.industrial
    val otros = indice.otros
    val categorias = indice.categorias.associateBy { it.id }
    val productos = indice.productos.map { it.copy(categoria = categorias[it.grupo]?.nombre.orEmpty()) }
    val portada = indice.portada.map(productos::get)
    private val porSku = productos.associateBy { it.sku }

    fun producto(sku: String) = porSku[sku]
    fun productosDe(categoria: String) = categorias[categoria]?.productos.orEmpty().map(productos::get)

    companion object {
        const val TODOS = "productos/"
    }
}
