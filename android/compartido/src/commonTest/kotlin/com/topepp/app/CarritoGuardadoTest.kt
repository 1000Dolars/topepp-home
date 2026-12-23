package com.topepp.app

import androidx.lifecycle.viewModelScope
import com.topepp.app.data.Almacen
import com.topepp.app.data.CatalogoRepository
import com.topepp.app.data.json
import com.topepp.app.logica.Linea
import com.topepp.app.ui.CarritoViewModel
import com.topepp.app.ui.EstadoPago
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.job
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

/** DELICADO (dinero): el carrito que quedó en el teléfono, con las claves de las versiones ya instaladas. */
@OptIn(ExperimentalCoroutinesApi::class)
class CarritoGuardadoTest {
    /** Como el del teléfono, pero en memoria. Anota cada cambio en el orden en que llega. */
    private class AlmacenEnMemoria(vararg inicial: Pair<String, Any>) : Almacen {
        val datos = mutableMapOf(*inicial)
        val escrito = mutableListOf<Pair<String, Any?>>()

        override fun texto(clave: String) = datos[clave] as String?
        override fun logico(clave: String) = datos[clave] as Boolean? ?: false
        override fun entero(clave: String) = datos[clave] as Long? ?: 0
        override fun guardar(cambios: List<Pair<String, Any?>>) {
            escrito += cambios
            for ((clave, valor) in cambios) if (valor == null) datos.remove(clave) else datos[clave] = valor
        }
    }

    private val repositorio = CatalogoRepository(::leerCatalogo)

    /** Los ViewModel trabajan en el hilo de la pantalla, que en las pruebas no existe. */
    @BeforeTest fun ponerHilo() = Dispatchers.setMain(StandardTestDispatcher())
    @AfterTest fun quitarHilo() = Dispatchers.resetMain()

    private suspend fun CarritoViewModel.terminar() = viewModelScope.coroutineContext.job.children.toList().joinAll()

    private suspend fun lineaConPrecioViejo(): Linea {
        val p = repositorio.catalogo().productos.first { it.opciones.isEmpty() && it.min == it.max }
        return Linea(p.sku, p.nombre, p.foto, precio = 1, cantidad = 3, venta = p.venta)
    }

    @Test fun `un carrito con precio viejo se abre con el del catalogo y avisa`() = runTest {
        val vieja = lineaConPrecioViejo()
        val almacen = AlmacenEnMemoria("lineas" to json.encodeToString(listOf(vieja)))
        val carrito = CarritoViewModel(repositorio, almacen)
        carrito.terminar()

        val alDia = vieja.copy(precio = repositorio.catalogo().producto(vieja.sku)!!.min)
        assertTrue(carrito.cargado)
        assertTrue(carrito.actualizado)
        assertEquals(listOf(alDia), carrito.lineas)
        assertEquals(listOf(alDia), json.decodeFromString<List<Linea>>(almacen.texto("lineas")!!))
        assertEquals(true, almacen.datos["aviso"])
    }

    @Test fun `un carrito ilegible se abre vacio`() = runTest {
        val carrito = CarritoViewModel(repositorio, AlmacenEnMemoria("lineas" to "[{\"formato\":\"de otra versión\"}"))
        carrito.terminar()

        assertTrue(carrito.cargado)
        assertEquals(emptyList(), carrito.lineas)
        assertEquals(false, carrito.actualizado)
    }

    /** iOS no guarda varias claves a la vez: si se corta a la mitad, debe quedar el pedido y no un carrito vacío. */
    @Test fun `al aprobar el pago guarda el pedido antes de vaciar el carrito`() = runTest {
        val almacen = AlmacenEnMemoria()
        val carrito = CarritoViewModel(repositorio, almacen)
        carrito.terminar()
        carrito.agregar(lineaConPrecioViejo().copy(precio = 1250))
        almacen.escrito.clear()
        carrito.pagar(aprobar = true)
        carrito.terminar()

        assertEquals(listOf("pedido", "total", "lineas", "aviso"), almacen.escrito.map { it.first })
        val pago = assertIs<EstadoPago.Aprobado>(carrito.pago)
        assertTrue(Regex("DEMO-\\d{6}").matches(pago.pedido), pago.pedido)
        assertEquals(mapOf<String, Any>("pedido" to pago.pedido, "total" to 3750L, "lineas" to "[]"), almacen.datos)
        assertEquals(emptyList(), carrito.lineas)
        // Al volver a abrir la app, el pedido sigue ahí.
        assertEquals(pago, CarritoViewModel(repositorio, almacen).pago)
    }
}
