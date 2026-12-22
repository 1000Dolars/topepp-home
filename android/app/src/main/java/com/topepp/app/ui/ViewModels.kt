package com.topepp.app.ui

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.core.content.edit
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.topepp.app.data.Catalogo
import com.topepp.app.data.CatalogoRepository
import com.topepp.app.data.Categoria
import com.topepp.app.data.Detalle
import com.topepp.app.data.Producto
import com.topepp.app.data.json
import com.topepp.app.logica.CANTIDAD_MAXIMA
import com.topepp.app.logica.Faceta
import com.topepp.app.logica.Filtros
import com.topepp.app.logica.Linea
import com.topepp.app.logica.Orden
import com.topepp.app.logica.actualizar
import com.topepp.app.logica.agregar
import com.topepp.app.logica.cambiarCantidad
import com.topepp.app.logica.facetas
import com.topepp.app.logica.filtrar
import com.topepp.app.logica.opcionesConNombre
import com.topepp.app.logica.pagarDemostracion
import com.topepp.app.logica.precioElegido
import com.topepp.app.logica.total
import com.topepp.app.logica.varianteElegida
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** En los tres primeros, SavedStateHandle conserva lo elegido si Android cierra la app en segundo plano. */
class ListadoViewModel(
    repositorio: CatalogoRepository,
    private val idCategoria: String,
    consultaInicial: String,
    guardado: SavedStateHandle,
) : ViewModel() {
    var consulta by mutableStateOf(guardado.get<String>("texto") ?: consultaInicial)
    var filtros by mutableStateOf(guardado.get<String>("filtros")?.let { json.decodeFromString<Filtros>(it) } ?: Filtros())
    var orden by mutableStateOf(guardado.get<String>("orden")?.let(Orden::valueOf) ?: Orden.RECOMENDADOS)

    var catalogo by mutableStateOf<Catalogo?>(null)
        private set
    /** null mientras se calcula por primera vez. */
    var resultado by mutableStateOf<List<Producto>?>(null)
        private set
    var facetas by mutableStateOf<List<Faceta>>(emptyList())
        private set

    val categoria: Categoria? get() = catalogo?.categorias?.get(idCategoria)

    init {
        viewModelScope.launch {
            val c = repositorio.catalogo()
            val base = c.productosDe(idCategoria)
            catalogo = c
            // collectLatest: si se escribe otra letra, abandona la búsqueda anterior.
            snapshotFlow { Triple(consulta, filtros, orden) }.collectLatest { (texto, f, o) ->
                guardado["texto"] = texto
                guardado["filtros"] = json.encodeToString(f)
                guardado["orden"] = o.name
                withContext(Dispatchers.Default) { facetas(filtrar(base, texto), f) to filtrar(base, texto, f, o) }
                    .let { (grupos, lista) -> facetas = grupos; resultado = lista }
            }
        }
    }
}

class FichaViewModel(repositorio: CatalogoRepository, sku: String, private val guardado: SavedStateHandle) : ViewModel() {
    var producto by mutableStateOf<Producto?>(null)
        private set
    var detalle by mutableStateOf<Detalle?>(null)
        private set
    var grupo by mutableStateOf<Categoria?>(null)
        private set
    /** Clave de la opción -> id del valor. */
    var elegidas by mutableStateOf<Map<String, String>>(emptyMap())
        private set
    var cantidad by mutableIntStateOf(guardado["cantidad"] ?: 1)
        private set
    /** Opciones con un solo valor posible: no hay nada que elegir. */
    private var fijas = emptyMap<String, String>()

    val variante get() = detalle?.let { varianteElegida(it, elegidas) }
    val precio: Int? get() = producto?.let { p -> detalle?.let { precioElegido(p, it, elegidas) } }
    /** Nombres de las opciones que faltan por elegir. */
    val faltan get() = detalle?.opciones.orEmpty().filter { it.clave !in elegidas }.map { it.nombre }

    init {
        viewModelScope.launch {
            val catalogo = repositorio.catalogo()
            val d = repositorio.detalle(sku)
            fijas = d.opciones.filter { it.valores.size == 1 }.associate { it.clave to it.valores.single().id }
            elegidas = guardado.get<String>("elegidas")?.let { json.decodeFromString<Map<String, String>>(it) } ?: fijas
            producto = catalogo.producto(sku)
            grupo = producto?.let { catalogo.categorias[it.grupo] }
            detalle = d
        }
    }

    fun elegir(clave: String, valor: String) {
        if (clave in fijas) return
        val variantes = detalle?.variantes.orEmpty()
        val nuevas = if (elegidas[clave] == valor) elegidas - clave else elegidas + (clave to valor)
        val existe = variantes.isEmpty() || variantes.any { v -> nuevas.all { (k, x) -> v.opciones[k] == x } }
        // Si la combinación no existe, manda lo último que se tocó.
        elegidas = if (existe) nuevas else fijas + (clave to valor)
        guardado["elegidas"] = json.encodeToString(elegidas)
    }

    fun cambiarCantidad(nueva: Int) {
        cantidad = nueva.coerceIn(1, CANTIDAD_MAXIMA)
        guardado["cantidad"] = cantidad
    }

    fun opcionesConNombre() = detalle?.let { opcionesConNombre(it, elegidas) }.orEmpty()

    fun linea(): Linea? {
        val p = producto ?: return null
        return Linea(p.sku, p.nombre, p.foto, precio ?: return null, cantidad, elegidas, opcionesConNombre(), p.venta)
    }
}

sealed interface EstadoPago {
    data object Pendiente : EstadoPago
    data object Procesando : EstadoPago
    data object Rechazado : EstadoPago
    data class Aprobado(val pedido: String, val total: Long) : EstadoPago
}

/**
 * Uno para toda la app. Se guarda en [disco] (productos, cantidades, opciones y el último pedido de
 * demostración; ningún dato personal), así que sigue ahí al volver a abrir la app.
 */
class CarritoViewModel(private val repositorio: CatalogoRepository, private val disco: SharedPreferences) : ViewModel() {
    var lineas by mutableStateOf<List<Linea>>(emptyList())
        private set
    /** false mientras se recupera el carrito de la visita anterior. */
    var cargado by mutableStateOf(false)
        private set
    /** El catálogo cambió algo del carrito desde la última visita: hay que avisar al cliente. */
    var actualizado by mutableStateOf(disco.getBoolean(AVISO, false))
        private set
    var pago by mutableStateOf<EstadoPago>(
        disco.getString(PEDIDO, null)?.let { EstadoPago.Aprobado(it, disco.getLong(TOTAL, 0)) } ?: EstadoPago.Pendiente,
    )
        private set

    init {
        val anteriores = try {
            json.decodeFromString<List<Linea>>(disco.getString(LINEAS, null) ?: "[]")
        } catch (_: IllegalArgumentException) {
            emptyList() // guardado por otra versión de la app, con otro formato
        }
        viewModelScope.launch {
            // DELICADO (dinero): nunca se muestra un precio guardado sin comprobarlo antes.
            val alDia = anteriores.mapNotNull { linea ->
                repositorio.catalogo().producto(linea.sku)?.let { actualizar(linea, it, repositorio.detalle(it.sku)) }
            }
            if (alDia.map(::condiciones) != anteriores.map(::condiciones)) {
                actualizado = true
                disco.edit { putBoolean(AVISO, true) }
            }
            // Se suma lo que se haya añadido mientras se comprobaba.
            if (anteriores.isNotEmpty()) cambiar((alDia + lineas).fold(emptyList()) { todas, l -> todas.agregar(l) })
            cargado = true
        }
    }

    /** Lo que el cliente aceptó al añadir el producto. */
    private fun condiciones(l: Linea) = Triple(l.id, l.precio, l.venta)

    private fun cambiar(nuevas: List<Linea>) {
        lineas = nuevas
        disco.edit { putString(LINEAS, json.encodeToString(nuevas)) }
    }

    /** Devuelve false si el máximo por producto recortó la cantidad. */
    fun agregar(linea: Linea): Boolean {
        val antes = lineas.sumOf { it.cantidad }
        cambiar(lineas.agregar(linea))
        return lineas.sumOf { it.cantidad } - antes == linea.cantidad
    }

    fun cambiarCantidad(id: String, cantidad: Int) {
        actualizado = false
        cambiar(lineas.cambiarCantidad(id, cantidad))
    }

    /** El aviso ya se mostró: sigue en pantalla, pero no vuelve a salir al abrir la app otra vez. */
    fun avisoVisto() = disco.edit { remove(AVISO) }

    fun reiniciarPago() {
        if (pago == EstadoPago.Procesando) return
        pago = EstadoPago.Pendiente
        disco.edit { remove(PEDIDO); remove(TOTAL) }
    }

    fun pagar(aprobar: Boolean) {
        // Evita dos pagos por tocar dos veces seguidas.
        if (pago == EstadoPago.Procesando || lineas.isEmpty()) return
        pago = EstadoPago.Procesando
        val total = lineas.total()
        viewModelScope.launch {
            pago = if (pagarDemostracion(aprobar)) {
                val pedido = "DEMO-%06d".format(System.currentTimeMillis() % 1_000_000)
                // En una sola escritura: el carrito nunca se vacía sin que quede el pedido.
                disco.edit { putString(PEDIDO, pedido); putLong(TOTAL, total); putString(LINEAS, "[]"); remove(AVISO) }
                lineas = emptyList()
                actualizado = false
                EstadoPago.Aprobado(pedido, total)
            } else {
                EstadoPago.Rechazado
            }
        }
    }

    private companion object {
        const val LINEAS = "lineas"
        const val AVISO = "aviso"
        const val PEDIDO = "pedido"
        const val TOTAL = "total"
    }
}

/**
 * DELICADO (datos personales): sin SavedStateHandle a propósito. Lo escrito aguanta un giro de
 * pantalla, pero no se entrega a Android ni sobrevive al cierre de la app.
 */
class CotizacionViewModel : ViewModel() {
    var nombre by mutableStateOf("")
    var ruc by mutableStateOf("")
    var nota by mutableStateOf("")
    /** Los errores aparecen al intentar enviar, no mientras se escribe. */
    var intentado by mutableStateOf(false)
}
