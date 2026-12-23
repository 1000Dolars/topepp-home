package com.topepp.app

import com.topepp.app.data.Detalle
import com.topepp.app.data.Opcion
import com.topepp.app.data.Producto
import com.topepp.app.data.Valor
import com.topepp.app.data.Variante
import com.topepp.app.logica.Linea
import com.topepp.app.logica.Partida
import com.topepp.app.logica.actualizar
import com.topepp.app.logica.agregar
import com.topepp.app.logica.cambiarCantidad
import com.topepp.app.logica.coincide
import com.topepp.app.logica.comparadorEspanol
import com.topepp.app.logica.disponibles
import com.topepp.app.logica.enlaceAscii
import com.topepp.app.logica.enlaceWhatsapp
import com.topepp.app.logica.envioGratis
import com.topepp.app.logica.mensajeCotizacion
import com.topepp.app.logica.normalizar
import com.topepp.app.logica.precioElegido
import com.topepp.app.logica.rucValido
import com.topepp.app.logica.soles
import com.topepp.app.logica.terminos
import com.topepp.app.logica.textoPrecio
import com.topepp.app.logica.total
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LogicaTest {
    private fun producto(min: Int = 1000, max: Int = min, soloCotizar: Boolean = false) =
        Producto(sku = "A1", nombre = "Casco", min = min, max = max, soloCotizar = soloCotizar)

    private fun opcion(clave: String, vararg ids: String) = Opcion(clave, clave, ids.map { Valor(it, it) })

    private fun linea(sku: String = "A1", precio: Int = 1000, cantidad: Int = 1, elegidas: Map<String, String> = emptyMap()) =
        Linea(sku, "Casco", "", precio, cantidad, elegidas)

    // ---------- Buscador ----------

    @Test fun `plurales y tildes`() {
        val texto = normalizar("Casco de protección con ARNÉS")
        assertTrue(coincide(texto, terminos("cascos")))
        assertTrue(coincide(texto, terminos("arneses proteccion")))
        assertFalse(coincide(texto, terminos("casco guante")))
    }

    // ---------- Orden por nombre ----------

    @Test fun `ordena la ene despues de la n`() =
        assertEquals(listOf("nube", "ñandu", "oso"), listOf("oso", "ñandu", "nube").sortedWith(comparadorEspanol()))

    @Test fun `ordena sin separar mayusculas ni tildes`() =
        assertEquals(listOf("arnés", "Botas", "casco"), listOf("casco", "Botas", "arnés").sortedWith(comparadorEspanol()))

    /** Al copiar de una web o un PDF llegan espacios «duros» (U+00A0), que cada sistema trata distinto. */
    @Test fun `separa las palabras pegadas desde una web`() {
        assertEquals(terminos("guante nitrilo"), terminos("guante\u00A0nitrilo"))
        assertEquals(terminos("topepp 1043"), terminos("topepp\u00A01043"))
    }

    /** Hay fichas técnicas con «″» o «´» en su dirección: iOS 15 y 16 no las abren si no van codificadas. */
    @Test fun `codifica solo lo que no es ASCII en un enlace`() {
        assertEquals("https://a.pe/tubo-2%E2%80%B3.pdf?x=%20&y=1", enlaceAscii("https://a.pe/tubo-2″.pdf?x=%20&y=1"))
    }

    // ---------- Precios ----------

    @Test fun `formato de soles`() {
        assertEquals("S/ 9.00", soles(900))
        assertEquals("S/ 1,234.05", soles(123_405))
        assertEquals("S/ 10.00 – S/ 20.00", textoPrecio(producto(1000, 2000)))
    }

    @Test fun `soles con millones`() = assertEquals("S/ 2,497,500,000.00", soles(249_750_000_000L))

    @Test fun `precio segun la variante`() {
        val d = Detalle(
            opciones = listOf(opcion("talla", "s", "m"), opcion("color", "rojo", "azul")),
            variantes = listOf(
                Variante(mapOf("talla" to "s", "color" to "rojo"), 1000),
                Variante(mapOf("talla" to "m", "color" to "azul"), 2000),
            ),
        )
        val p = producto(1000, 2000)
        assertNull(precioElegido(p, d, mapOf("talla" to "s")), "faltan opciones")
        assertEquals(2000, precioElegido(p, d, mapOf("talla" to "m", "color" to "azul")))
        assertNull(precioElegido(p, d, mapOf("talla" to "s", "color" to "azul")), "combinación que no existe")
        assertEquals(setOf("rojo"), disponibles(d, "color", mapOf("talla" to "s")))
        assertEquals(setOf("s", "m"), disponibles(d, "talla", mapOf("talla" to "s")))
    }

    @Test fun `sin precio por variante no se puede comprar`() {
        val d = Detalle(opciones = listOf(opcion("talla", "s")))
        assertNull(precioElegido(producto(1000, 2000, soloCotizar = true), d, mapOf("talla" to "s")))
        assertEquals(1000, precioElegido(producto(), d, mapOf("talla" to "s")), "un solo precio")
        assertEquals(1000, precioElegido(producto(), Detalle(), emptyMap()), "sin opciones")
    }

    // ---------- Carrito ----------

    @Test fun `junta lo igual y separa variantes`() {
        val c = emptyList<Linea>().agregar(linea()).agregar(linea(cantidad = 2))
            .agregar(linea(elegidas = mapOf("Talla" to "M")))
        assertEquals(listOf(3, 1), c.map { it.cantidad })
        assertEquals(4000L, c.total())
    }

    @Test fun `un carrito guardado se pone al dia o se descarta`() {
        val d = Detalle(opciones = listOf(opcion("Talla", "S", "M")))
        val guardada = linea(precio = 500, cantidad = 4, elegidas = mapOf("Talla" to "M"))
        val nueva = actualizar(guardada, producto(min = 1200), d)
        assertEquals(1200, nueva?.precio)
        assertEquals(4, nueva?.cantidad, "la cantidad no cambia")
        assertEquals(guardada.id, nueva?.id, "es la misma línea")
        assertNull(actualizar(linea(elegidas = mapOf("Talla" to "XL")), producto(), d), "la talla ya no existe")
        assertNull(actualizar(linea(), producto(), d), "ahora pide talla")
        assertNull(actualizar(guardada, producto(), Detalle()), "ya no tiene opciones")
        assertNull(actualizar(guardada, producto(1000, 2000, soloCotizar = true), d), "ahora solo se cotiza")
    }

    @Test fun `si la web corrige un texto la linea sigue en el carrito`() {
        val guardada = linea(elegidas = mapOf("pa_talla" to "8")).copy(opciones = mapOf("Numero" to "Talla 8 = M"))
        val d = Detalle(opciones = listOf(Opcion("pa_talla", "Número", listOf(Valor("8", "Talla 8 (M)")))))
        val nueva = actualizar(guardada, producto(), d)
        assertEquals(guardada.id, nueva?.id)
        assertEquals(mapOf("Número" to "Talla 8 (M)"), nueva?.opciones)
    }

    @Test fun `el orden de las opciones no duplica la linea`() {
        val c = listOf(linea(elegidas = mapOf("color" to "rojo", "talla" to "m")))
            .agregar(linea(elegidas = mapOf("talla" to "m", "color" to "rojo")))
        assertEquals(2, c.single().cantidad)
        assertEquals("A1{color=rojo, talla=m}", c.single().id)
    }

    @Test fun `cantidad entre 1 y 999 y cero quita`() {
        val c = listOf(linea(cantidad = 998)).agregar(linea(cantidad = 50))
        assertEquals(999, c.single().cantidad)
        assertEquals(emptyList<Linea>(), c.cambiarCantidad(c.single().id, 0))
    }

    @Test fun `el total no se desborda`() {
        val c = List(50) { linea(sku = "P$it", precio = 5_000_000, cantidad = 999) }
        assertEquals(249_750_000_000L, c.total())
    }

    @Test fun `envio gratis solo por encima de 1000 soles`() {
        assertFalse(envioGratis(100_000))
        assertTrue(envioGratis(100_001))
    }

    // ---------- Cotización ----------

    @Test fun `ruc opcional de 11 digitos`() {
        assertTrue(rucValido(""))
        assertTrue(rucValido("20123456789"))
        assertFalse(rucValido("2012345678"))
        assertFalse(rucValido("2012345678a"))
    }

    @Test fun `el mensaje no puede romper el enlace`() {
        assertEquals(
            "https://wa.me/51962848748?text=Guante%20%26%20casco%20%2B%201%0A%C2%BFprecio%3F",
            enlaceWhatsapp("51962848748", "Guante & casco + 1\n¿precio?"),
        )
    }

    @Test fun `el enlace admite emojis`() =
        assertEquals("https://wa.me/1?text=%F0%9F%A7%A4", enlaceWhatsapp("1", "🧤"))

    @Test fun `la cotizacion lleva todo lo que ventas necesita`() {
        val partidas = listOf(
            Partida("Guante de nitrilo", "G1", 50, mapOf("Talla" to "M", "Color" to "Azul")),
            Partida("Mascarilla", "C1", 10, venta = "1 caja x 50 unidades"),
        )
        assertEquals(
            """
            Hola, soy Ana Ruiz. Quiero cotizar:

            • 50 × Guante de nitrilo (código G1), Talla: M, Color: Azul
            • 10 × Mascarilla (código C1). Presentación: 1 caja x 50 unidades

            RUC: 20123456789
            Comentario: Entrega en Arequipa
            """.trimIndent(),
            mensajeCotizacion("Ana Ruiz", "20123456789", "Entrega en Arequipa", partidas),
        )
    }

    @Test fun `la cotizacion no deja lineas vacias`() {
        assertEquals(
            "Hola, soy Ana. Quiero cotizar:\n\n• 1 × Casco (código C1)",
            mensajeCotizacion("Ana", "", "", listOf(Partida("Casco", "C1", 1))),
        )
        assertEquals("Hola, soy Ana. Quiero una cotización.\n\n20 cascos", mensajeCotizacion("Ana", "", "20 cascos", emptyList()))
    }
}
