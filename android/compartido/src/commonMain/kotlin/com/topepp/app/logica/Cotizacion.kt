package com.topepp.app.logica

private val ruc = Regex("\\d{11}")

/** Opcional: quien compra como persona no tiene RUC de empresa. */
fun rucValido(texto: String) = texto.isEmpty() || ruc.matches(texto)

fun enlaceWhatsapp(numero: String, mensaje: String) =
    "https://wa.me/$numero?text=" + codificar(mensaje)

private const val SIN_CODIFICAR = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_.*"

/** Cada byte que no sea una letra o número simple pasa a «%XX»: así ningún texto rompe el enlace. */
private fun codificar(texto: String) = texto.encodeToByteArray().joinToString("") { byte ->
    val letra = byte.toInt().toChar()
    if (letra in SIN_CODIFICAR) letra.toString() else "%" + byte.toHexString(HexFormat.UpperCase)
}

/** Codifica letras como «″» y deja igual lo demás, también los «%XX» que ya traiga. */
fun enlaceAscii(enlace: String) = enlace.encodeToByteArray().joinToString("") { byte ->
    if (byte >= 0) byte.toInt().toChar().toString() else "%" + byte.toHexString(HexFormat.UpperCase)
}

/** Un producto de la cotización. */
data class Partida(
    val nombre: String,
    val sku: String,
    val cantidad: Int,
    val opciones: Map<String, String> = emptyMap(),
    /** «1 caja x 50 unidades»: sin esto, ventas no sabe si 50 son cajas o unidades. */
    val venta: String = "",
)

/**
 * Texto que recibe ventas por WhatsApp. [ruc] y [nota] pueden venir vacíos, y [partidas] también:
 * pasa cuando el cliente cotiza sin haber elegido productos.
 */
fun mensajeCotizacion(nombre: String, ruc: String, nota: String, partidas: List<Partida>): String {
    val productos = partidas.joinToString("\n") { p ->
        val opciones = p.opciones.entries.joinToString("") { (opcion, valor) -> ", $opcion: $valor" }
        "• ${p.cantidad} × ${p.nombre} (código ${p.sku})$opciones" +
            if (p.venta.isEmpty()) "" else ". Presentación: ${p.venta}"
    }
    val datos = listOfNotNull(
        "RUC: $ruc".takeIf { ruc.isNotEmpty() },
        // Sin productos, la nota es el pedido y no un comentario.
        (if (partidas.isEmpty()) nota else "Comentario: $nota").takeIf { nota.isNotEmpty() },
    ).joinToString("\n")
    val saludo = "Hola, soy $nombre. " + if (partidas.isEmpty()) "Quiero una cotización." else "Quiero cotizar:"
    return listOf(saludo, productos, datos).filter { it.isNotEmpty() }.joinToString("\n\n")
}
