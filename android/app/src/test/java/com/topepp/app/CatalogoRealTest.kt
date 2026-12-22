package com.topepp.app

import com.topepp.app.data.Catalogo
import com.topepp.app.data.Detalle
import com.topepp.app.data.Indice
import com.topepp.app.data.json
import com.topepp.app.logica.Filtros
import com.topepp.app.logica.Linea
import com.topepp.app.logica.Orden
import com.topepp.app.logica.TipoFiltro
import com.topepp.app.logica.actualizar
import com.topepp.app.logica.facetas
import com.topepp.app.logica.filtrar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Usa los mismos archivos que van dentro de la app. */
class CatalogoRealTest {
    private fun leer(ruta: String) = checkNotNull(javaClass.getResource("/$ruta")) { ruta }.readText()
    private val catalogo = Catalogo(json.decodeFromString<Indice>(leer("indice.json")))
    private fun buscar(texto: String) = filtrar(catalogo.productos, texto).map { it.nombre }

    @Test fun `estan todos los productos y categorias`() {
        assertEquals(1262, catalogo.productos.size)
        assertEquals(165, catalogo.categorias.size)
        assertEquals(1262, catalogo.productosDe(Catalogo.TODOS).size)
    }

    @Test fun `cada producto tiene su detalle y se entiende`() {
        for (p in catalogo.productos) {
            val d = json.decodeFromString<Detalle>(leer("detalle/${p.sku}.json"))
            assertTrue(p.sku, d.fotos.isNotEmpty() && d.descripcion.isNotEmpty())
            assertTrue(p.sku, d.fotos.all { it.startsWith("https://") })
            assertEquals(p.sku, p.soloCotizar, p.min != p.max && d.variantes.isEmpty())
        }
    }

    @Test fun `las categorias del menu existen y tienen productos`() {
        val menu = catalogo.epp.flatMap { it.categorias } + catalogo.industrial + catalogo.otros
        for (id in menu) assertTrue(id, catalogo.productosDe(id).isNotEmpty())
        assertEquals(8, catalogo.portada.size)
    }

    @Test fun `busca sin tildes, en plural y por codigo`() {
        assertTrue(buscar("cascos").isNotEmpty())
        assertEquals(buscar("tapón auditivo"), buscar("TAPON AUDITIVO"))
        assertEquals(listOf("11-561 ANSELL"), buscar("topepp1043"))
        assertEquals("código con espacio", listOf("11-561 ANSELL"), buscar("topepp 1043"))
        assertTrue("marca y medida", buscar("bolsas topepp 220").isNotEmpty())
        assertEquals(emptyList<String>(), buscar("xyzxyz"))
        assertEquals(1262, buscar("   ").size)
    }

    @Test fun `busca por categoria y por la marca TOPEPP`() {
        assertTrue(buscar("calzado").size >= 43)
        assertTrue(buscar("papelería").isNotEmpty())
        // Casi todos los códigos empiezan por TOPEPP: no deben contar como marca.
        val topepp = filtrar(catalogo.productos, "topepp")
        assertTrue("${topepp.size}", topepp.size in 190..210)
    }

    @Test fun `las tallas de ropa van de menor a mayor`() {
        val ropa = facetas(catalogo.productos).single { it.titulo == "Talla de ropa" }.valores.map { it.first }
        val orden = listOf("S = 28", "M = 30", "L = 32", "XL = 34", "2XL = 36", "4XL = 40", "5XL = 42")
        assertEquals(orden, ropa.filter { it in orden })
    }

    @Test fun `se pueden ver los guantes sin talla indicada`() {
        val guantes = catalogo.productosDe("categoria/seguridad-industrial/para-las-manos/")
        assertEquals(39, facetas(guantes).single { it.titulo == "Productos sin talla" }.valores.single().second)
        val sinTallas = catalogo.productos.filter { it.opciones.isEmpty() }
        assertTrue(facetas(sinTallas).none { it.tipo == TipoFiltro.TALLA })
    }

    @Test fun `la foto de cada variante esta en la galeria`() {
        for (p in catalogo.productos) {
            val d = json.decodeFromString<Detalle>(leer("detalle/${p.sku}.json"))
            assertTrue(p.sku, d.variantes.all { it.foto.isEmpty() || it.foto in d.fotos })
        }
    }

    @Test fun `los numeros de los filtros cuentan lo buscado y no todo el catalogo`() {
        val guantes = filtrar(catalogo.productos, "guante")
        for (faceta in facetas(guantes)) for ((valor, cuantos) in faceta.valores) {
            val f = Filtros().alternar(faceta.tipo, valor)
            assertEquals("${faceta.titulo}: $valor", cuantos, filtrar(catalogo.productos, "guante", f).size)
        }
    }

    @Test fun `un filtro elegido sigue visible aunque la busqueda nueva no lo tenga`() {
        val elegidos = Filtros(marcas = setOf("LOGITECH"))
        val marcas = facetas(filtrar(catalogo.productos, "guante"), elegidos).first { it.titulo == "Marca" }
        assertEquals(0, marcas.valores.toMap()["LOGITECH"])
    }

    @Test fun `un carrito guardado recupera el precio actual de cada variante`() {
        var comprobadas = 0
        for (p in catalogo.productos) {
            val d = json.decodeFromString<Detalle>(leer("detalle/${p.sku}.json"))
            for (v in d.variantes) {
                val vieja = Linea(p.sku, "Nombre viejo", "", precio = 1, cantidad = 3, elegidas = v.opciones)
                assertEquals("${p.sku} ${v.opciones}", v.precio, actualizar(vieja, p, d)?.precio)
                comprobadas++
            }
        }
        assertEquals(2384, comprobadas)
    }

    @Test fun `filtra por marca y precio, y ordena`() {
        val r = filtrar(catalogo.productos, "", Filtros(marcas = setOf("3M"), hasta = 5000), Orden.MAYOR_PRECIO)
        assertTrue(r.isNotEmpty() && r.all { "3M" in it.marcas && it.min <= 5000 })
        assertEquals(r.map { it.min }.sortedDescending(), r.map { it.min })
    }

    @Test fun `el numero de cada filtro coincide con lo que muestra`() {
        val guantes = catalogo.productosDe("categoria/seguridad-industrial/para-las-manos/")
        for (grupo in facetas(guantes)) for ((valor, n) in grupo.valores) {
            assertEquals("${grupo.titulo}: $valor", n, filtrar(guantes, "", Filtros().alternar(grupo.tipo, valor)).size)
        }
    }
}
