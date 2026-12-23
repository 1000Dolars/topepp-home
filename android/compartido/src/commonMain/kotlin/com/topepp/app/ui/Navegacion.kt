package com.topepp.app.ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.topepp.app.data.Almacen
import com.topepp.app.data.Catalogo
import com.topepp.app.data.CatalogoRepository
import com.topepp.app.data.json
import com.topepp.app.logica.Partida
import com.topepp.app.ui.pantallas.PantallaCarrito
import com.topepp.app.ui.pantallas.PantallaCategorias
import com.topepp.app.ui.pantallas.PantallaContacto
import com.topepp.app.ui.pantallas.PantallaCotizacion
import com.topepp.app.ui.pantallas.PantallaFicha
import com.topepp.app.ui.pantallas.PantallaInicio
import com.topepp.app.ui.pantallas.PantallaListado
import com.topepp.app.ui.pantallas.PantallaPago
import com.topepp.app.ui.tema.Colores
import com.topepp.app.ui.tema.Icono
import com.topepp.app.ui.tema.IconoTrazo
import kotlinx.serialization.Serializable

// Rutas tipadas: si un argumento no coincide, falla al compilar y no al abrir la pantalla.
@Serializable data object RutaInicio
@Serializable data object RutaCategorias
@Serializable data object RutaCarrito
@Serializable data object RutaContacto
@Serializable data class RutaListado(val categoria: String, val enfocar: Boolean = false, val consulta: String = "")
@Serializable data class RutaFicha(val sku: String)
@Serializable data object RutaPago
/** Sin [sku] y sin [carrito], el cliente describe lo que necesita. [opciones] va en JSON. */
@Serializable data class RutaCotizacion(
    val carrito: Boolean = false, val sku: String? = null, val cantidad: Int = 1, val opciones: String = "{}",
)

private class Pestana(val ruta: Any, val icono: Icono, val nombre: String)

private val pestanas = listOf(
    Pestana(RutaInicio, Icono.INICIO, "Inicio"),
    Pestana(RutaCategorias, Icono.CATEGORIAS, "Categorías"),
    Pestana(RutaCarrito, Icono.CARRITO, "Carrito"),
    Pestana(RutaContacto, Icono.CONTACTO, "Contacto"),
)

/** [abrir] muestra un enlace (WhatsApp, teléfono, correo o PDF) con la app que tenga el cliente. */
@Composable
fun AppUi(repositorio: CatalogoRepository, almacen: Almacen, abrir: (String) -> Unit) {
    val nav = rememberNavController()
    val carrito = viewModel { CarritoViewModel(repositorio, almacen) }
    val catalogo by produceState<Catalogo?>(null) { value = repositorio.catalogo() }
    val destino = nav.currentBackStackEntryAsState().value?.destination
    // Ficha, Pago y Cotización tienen su propio botón abajo.
    val conBarra = destino != null &&
        (destino.hasRoute<RutaListado>() || pestanas.any { destino.hasRoute(it.ruta::class) })

    val irACategoria = { id: String -> nav.navigate(RutaListado(id)) }
    val irABuscar = { nav.navigate(RutaListado(Catalogo.TODOS, enfocar = true)) }
    val irAFicha = { sku: String -> nav.navigate(RutaFicha(sku)) }

    Scaffold(
        containerColor = Colores.Blanco,
        // Cada pantalla deja sitio a la barra de estado: así su fondo llega hasta arriba.
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (conBarra) {
                Barra(carrito.lineas.sumOf { it.cantidad }, { destino.hasRoute(it::class) }) { ir(nav, it) }
            }
        },
    ) { margenes ->
        Box(
            Modifier.padding(margenes).consumeWindowInsets(margenes)
                // En horizontal, la cámara y los botones de Android quedan a los lados.
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
        ) {
            NavHost(
                nav, startDestination = RutaInicio,
                enterTransition = { fadeIn(tween(200)) }, exitTransition = { fadeOut(tween(120)) },
                popEnterTransition = { fadeIn(tween(200)) }, popExitTransition = { fadeOut(tween(120)) },
            ) {
                composable<RutaInicio> {
                    PantallaInicio(catalogo, abrir, irABuscar, irACategoria, irAFicha) { nav.navigate(RutaCotizacion()) }
                }
                composable<RutaCategorias> { PantallaCategorias(catalogo, irABuscar, irACategoria) }
                composable<RutaListado> { entrada ->
                    val r = entrada.toRoute<RutaListado>()
                    PantallaListado(
                        viewModel { ListadoViewModel(repositorio, r.categoria, r.consulta, createSavedStateHandle()) },
                        r.enfocar, volver(nav), irACategoria, irAFicha,
                        buscarEnTodo = { nav.navigate(RutaListado(Catalogo.TODOS, consulta = it)) },
                    )
                }
                composable<RutaFicha> { entrada ->
                    val sku = entrada.toRoute<RutaFicha>().sku
                    PantallaFicha(
                        viewModel { FichaViewModel(repositorio, sku, createSavedStateHandle()) },
                        whatsapp = catalogo?.empresa?.whatsapp.orEmpty(),
                        abrir = abrir,
                        alAgregar = carrito::agregar,
                        alVolver = volver(nav),
                        irACategoria = irACategoria,
                        // No usa ir(): así «atrás» regresa a esta ficha y no se pierde la búsqueda.
                        irACarrito = { nav.navigate(RutaCarrito) { launchSingleTop = true } },
                        irACotizar = { p ->
                            nav.navigate(RutaCotizacion(sku = p.sku, cantidad = p.cantidad, opciones = json.encodeToString(p.opciones)))
                        },
                    )
                }
                composable<RutaCarrito> {
                    PantallaCarrito(
                        carrito,
                        irAProductos = { irACategoria(Catalogo.TODOS) },
                        irAFicha = irAFicha,
                        irAPagar = { carrito.reiniciarPago(); nav.navigate(RutaPago) },
                        irACotizar = { nav.navigate(RutaCotizacion(carrito = true)) },
                    )
                }
                composable<RutaPago> { PantallaPago(carrito, volver(nav)) { ir(nav, RutaInicio) } }
                composable<RutaCotizacion> { entrada ->
                    val r = entrada.toRoute<RutaCotizacion>()
                    val c = catalogo ?: return@composable
                    val partidas = if (r.carrito) {
                        carrito.lineas.map { Partida(it.nombre, it.sku, it.cantidad, it.opciones, it.venta) }
                    } else {
                        listOfNotNull(r.sku?.let(c::producto)).map {
                            Partida(it.nombre, it.sku, r.cantidad, json.decodeFromString(r.opciones), it.venta)
                        }
                    }
                    PantallaCotizacion(viewModel { CotizacionViewModel() }, partidas, c.empresa.whatsapp, abrir, volver(nav))
                }
                composable<RutaContacto> { PantallaContacto(catalogo?.empresa, abrir) { nav.navigate(RutaCotizacion()) } }
            }
        }
    }
}

@Composable
private fun Barra(unidades: Int, esActual: (Any) -> Boolean, ir: (Any) -> Unit) {
    // Cuatro pestañas no caben con la letra del sistema al 200 %: «Categorías» se partía en dos líneas.
    val densidad = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(densidad.density, densidad.fontScale.coerceAtMost(1.3f))) {
        NavigationBar(containerColor = Colores.Blanco) {
            pestanas.forEach { p ->
                NavigationBarItem(
                    esActual(p.ruta), { ir(p.ruta) },
                    icon = {
                        BadgedBox({
                            if (p.ruta == RutaCarrito && unidades > 0) {
                                Badge(containerColor = Colores.Naranja, contentColor = Colores.Marino) { Text("$unidades") }
                            }
                        }) { IconoTrazo(p.icono) }
                    },
                    label = { Text(p.nombre) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Colores.Blanco, selectedTextColor = Colores.Azul, indicatorColor = Colores.Azul,
                        unselectedIconColor = Colores.TextoSuave, unselectedTextColor = Colores.TextoSuave,
                    ),
                )
            }
        }
    }
}

/** Ignora el segundo toque de un doble toque, que cerraría también Inicio y dejaría la app en blanco. */
@Composable
private fun volver(nav: NavHostController) = dropUnlessResumed { nav.popBackStack() }

/** Cada botón de la barra abre siempre la raíz de su pestaña. */
private fun ir(nav: NavHostController, ruta: Any) {
    nav.navigate(ruta) {
        popUpTo(nav.graph.findStartDestination().id)
        launchSingleTop = true
    }
}
