package com.topepp.app.ui.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.topepp.app.logica.Linea
import com.topepp.app.logica.MetodoPago
import com.topepp.app.logica.envioGratis
import com.topepp.app.logica.soles
import com.topepp.app.logica.total
import com.topepp.app.ui.CarritoViewModel
import com.topepp.app.ui.EstadoPago
import com.topepp.app.ui.tema.BarraSuperior
import com.topepp.app.ui.tema.Boton
import com.topepp.app.ui.tema.BotonIcono
import com.topepp.app.ui.tema.Cargando
import com.topepp.app.ui.tema.Colores
import com.topepp.app.ui.tema.EstiloBoton
import com.topepp.app.ui.tema.Foto
import com.topepp.app.ui.tema.Icono
import com.topepp.app.ui.tema.Margen
import com.topepp.app.ui.tema.Mensaje
import com.topepp.app.ui.tema.Redondeo

@Composable
fun PantallaCarrito(
    vm: CarritoViewModel,
    irAProductos: () -> Unit,
    irAFicha: (String) -> Unit,
    irAPagar: () -> Unit,
    irACotizar: () -> Unit,
) {
    Column(Modifier.fillMaxSize().imePadding()) {
        BarraSuperior("Carrito", null)
        if (!vm.cargado) return@Column Cargando()
        LaunchedEffect(Unit) { vm.avisoVisto() }
        if (vm.lineas.isEmpty()) {
            Mensaje(
                "Tu carrito está vacío",
                if (vm.actualizado) "Los productos que tenías ya no se pueden comprar desde la app."
                else "Añade productos para comprarlos o pedir una cotización.",
                "Ver productos", irAProductos,
            )
            return@Column
        }
        // Con el teléfono en horizontal, el resumen fijo no dejaría sitio a los productos.
        val alto = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() }
        val foco = LocalFocusManager.current
        // Suelta el campo de cantidad: si quedó vacío, vuelve a mostrar el número que se usará.
        val pagar = { foco.clearFocus(); irAPagar() }
        val cotizar = { foco.clearFocus(); irACotizar() }
        val resumenFijo = alto >= 480.dp
        LazyColumn(
            Modifier.weight(1f), contentPadding = PaddingValues(Margen), verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (vm.actualizado) item { AvisoCatalogo() }
            items(vm.lineas, key = { it.id }) { l ->
                TarjetaLinea(l, { irAFicha(l.sku) }) { vm.cambiarCantidad(l.id, it) }
            }
            if (!resumenFijo) item { Resumen(vm.lineas.total(), pagar, cotizar) }
        }
        if (resumenFijo) {
            HorizontalDivider(color = Colores.Linea)
            Resumen(vm.lineas.total(), pagar, cotizar, Modifier.padding(Margen))
        }
    }
}

@Composable
private fun AvisoCatalogo() {
    Text(
        "El catálogo cambió desde tu última visita: actualizamos precios o presentaciones, o quitamos productos que ya no se pueden comprar.",
        Modifier.fillMaxWidth().clip(Redondeo).background(Colores.NaranjaSuave).padding(12.dp), color = Colores.Marino,
    )
}

@Composable
private fun Resumen(total: Long, irAPagar: () -> Unit, irACotizar: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        FilaTotal(total)
        Text(
            if (envioGratis(total)) "Tu pedido tiene envío gratis" else "Envío gratis en compras mayores a S/ 1000",
            color = Colores.TextoSuave, style = MaterialTheme.typography.bodyMedium,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Boton("Cotizar lista", irACotizar, Modifier.weight(1f), EstiloBoton.BORDE)
            Boton("Ir a pagar", irAPagar, Modifier.weight(1f))
        }
    }
}

@Composable
private fun FilaTotal(total: Long) {
    Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically) {
        Text("Total", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, color = Colores.Marino)
        Text(soles(total), style = MaterialTheme.typography.headlineMedium, color = Colores.Marino)
    }
}

@Composable
private fun TarjetaLinea(l: Linea, abrirFicha: () -> Unit, alCambiar: (Int) -> Unit) {
    Column(
        Modifier.fillMaxWidth().border(1.dp, Colores.Linea, Redondeo).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                Modifier.weight(1f).clickable(onClickLabel = "Ver producto", onClick = abrirFicha),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Foto(l.foto, null, Modifier.size(72.dp))
                Column {
                    Text(l.nombre, style = MaterialTheme.typography.titleSmall, color = Colores.Marino)
                    l.opciones.forEach { (nombre, valor) ->
                        Text("$nombre: $valor", style = MaterialTheme.typography.bodySmall, color = Colores.TextoSuave)
                    }
                    Text(if (l.venta.isEmpty()) "${soles(l.precio)} c/u" else "${soles(l.precio)} · ${l.venta}", style = MaterialTheme.typography.bodySmall, color = Colores.TextoSuave)
                }
            }
            BotonIcono(Icono.CERRAR, "Quitar ${l.nombre}", { alCambiar(0) })
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            SelectorCantidad(l.cantidad, alCambiar, l.nombre)
            Text(
                soles(l.subtotal), Modifier.weight(1f).padding(start = 12.dp),
                style = MaterialTheme.typography.titleMedium, color = Colores.Marino,
            )
        }
    }
}

/** DELICADO (dinero): demostración. No hay campos de tarjeta a propósito, para que nadie escriba datos reales. */
@Composable
fun PantallaPago(vm: CarritoViewModel, alVolver: () -> Unit, irAInicio: () -> Unit) {
    var metodo by rememberSaveable { mutableStateOf(MetodoPago.TARJETA) }
    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        // Salir a mitad vaciaría el carrito sin mostrar el resultado.
        val procesando = vm.pago == EstadoPago.Procesando
        NavigationBackHandler(rememberNavigationEventState(NavigationEventInfo.None), isBackEnabled = procesando) {}
        BarraSuperior("Pago", if (procesando) null else alVolver)
        AvisoDemostracion()
        when (val pago = vm.pago) {
            is EstadoPago.Aprobado -> Mensaje(
                "Pedido de demostración", "Número ${pago.pedido}, por ${soles(pago.total)}. No se ha cobrado ni enviado nada.",
                "Volver al inicio", irAInicio,
            )
            EstadoPago.Rechazado -> Mensaje(
                "Pago rechazado (simulado)", "Tu carrito sigue igual. Puedes volver a intentarlo.",
                "Reintentar", vm::reiniciarPago,
            )
            EstadoPago.Procesando -> Cargando()
            EstadoPago.Pendiente -> if (!vm.cargado) {
                Cargando()
            } else if (vm.lineas.isEmpty()) {
                Mensaje("Tu carrito está vacío", "No hay nada que pagar.", "Volver al inicio", irAInicio)
            } else {
                Column(
                    Modifier.verticalScroll(rememberScrollState()).padding(Margen),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    if (vm.actualizado) AvisoCatalogo()
                    vm.lineas.forEach { l ->
                        Row {
                            val opciones = l.opciones.entries.joinToString("") { ", ${it.key}: ${it.value}" }
                            Text("${l.cantidad} × ${l.nombre}$opciones", Modifier.weight(1f).padding(end = 12.dp))
                            Text(soles(l.subtotal))
                        }
                    }
                    HorizontalDivider(color = Colores.Linea)
                    val total = vm.lineas.total()
                    FilaTotal(total)
                    Text(
                        if (envioGratis(total)) "Tu pedido tiene envío gratis" else "No incluye el costo de envío",
                        color = Colores.TextoSuave, style = MaterialTheme.typography.bodyMedium,
                    )
                    Text("¿Cómo quieres pagar?", style = MaterialTheme.typography.titleMedium, color = Colores.Marino)
                    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetodoPago.entries.forEach { m -> FilaMetodo(m, m == metodo) { metodo = m } }
                    }
                    Boton("Simular pago aprobado", { vm.pagar(aprobar = true) }, Modifier.fillMaxWidth())
                    Boton("Simular rechazo", { vm.pagar(aprobar = false) }, Modifier.fillMaxWidth(), EstiloBoton.BORDE)
                }
            }
        }
    }
}

@Composable
private fun AvisoDemostracion() {
    Text(
        "Demostración: no se cobra nada",
        Modifier.fillMaxWidth().background(Colores.Naranja).padding(horizontal = Margen, vertical = 10.dp),
        style = MaterialTheme.typography.titleSmall, color = Colores.Marino,
    )
}

@Composable
private fun FilaMetodo(metodo: MetodoPago, elegido: Boolean, alElegir: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(Redondeo).border(if (elegido) 2.dp else 1.dp, if (elegido) Colores.Azul else Colores.Linea, Redondeo)
            .selectable(elegido, role = Role.RadioButton, onClick = alElegir).heightIn(min = 52.dp).padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(elegido, null)
        Text(metodo.texto)
    }
}
