package com.topepp.app.ui.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.topepp.app.data.Bloque
import com.topepp.app.data.Opcion
import com.topepp.app.logica.CANTIDAD_MAXIMA
import com.topepp.app.logica.Linea
import com.topepp.app.logica.Partida
import com.topepp.app.logica.disponibles
import com.topepp.app.logica.enlaceWhatsapp
import com.topepp.app.logica.normalizar
import com.topepp.app.logica.soles
import com.topepp.app.logica.textoPrecio
import com.topepp.app.ui.FichaViewModel
import com.topepp.app.ui.tema.BarraSuperior
import com.topepp.app.ui.tema.Boton
import com.topepp.app.ui.tema.BotonIcono
import com.topepp.app.ui.tema.Cargando
import com.topepp.app.ui.tema.Colores
import com.topepp.app.ui.tema.EstiloBoton
import com.topepp.app.ui.tema.Foto
import com.topepp.app.ui.tema.Icono
import com.topepp.app.ui.tema.Margen
import com.topepp.app.ui.tema.Redondeo
import com.topepp.app.ui.tema.abrir
import kotlinx.coroutines.launch

/** Posición de las opciones en la lista de abajo: fotos, datos, opciones. */
private const val FILA_OPCIONES = 2

@Composable
fun PantallaFicha(
    vm: FichaViewModel,
    whatsapp: String,
    /** Devuelve false si se llegó al máximo por producto. */
    alAgregar: (Linea) -> Boolean,
    alVolver: () -> Unit,
    irACategoria: (String) -> Unit,
    irACarrito: () -> Unit,
    irACotizar: (Partida) -> Unit,
) {
    val contexto = LocalContext.current
    val avisos = remember { SnackbarHostState() }
    val tareas = rememberCoroutineScope()
    val lista = rememberLazyListState()
    val p = vm.producto
    val d = vm.detalle
    val foco = LocalFocusManager.current
    // En horizontal, con el teclado abierto, la barra de compra no dejaría ver el campo.
    val densidad = LocalDensity.current
    val sinSitio = WindowInsets.ime.getBottom(densidad) > 0 &&
        with(densidad) { LocalWindowInfo.current.containerSize.height.toDp() } < 480.dp
    // Muchas fichas empiezan con su propio título «Descripcion:», que repetiría el de la pantalla.
    val descripcion = remember(d) {
        agrupar(d?.descripcion.orEmpty().let { if (it.firstOrNull()?.esTituloDescripcion() == true) it.drop(1) else it })
    }

    fun pedirOpciones() {
        tareas.launch {
            avisos.currentSnackbarData?.dismiss()
            lista.animateScrollToItem(FILA_OPCIONES)
            avisos.showSnackbar("Elige: ${vm.faltan.joinToString(", ")}")
        }
    }

    fun cotizar() {
        foco.clearFocus()
        if (p == null) return
        // Si el precio depende de las opciones, ventas las necesita para responder.
        if (p.soloCotizar && vm.faltan.isNotEmpty()) return pedirOpciones()
        irACotizar(Partida(p.nombre, p.sku, vm.cantidad, vm.opcionesConNombre()))
    }

    fun comprar() {
        foco.clearFocus()
        val linea = vm.linea() ?: return pedirOpciones()
        val texto = if (alAgregar(linea)) "Añadido al carrito" else "Máximo $CANTIDAD_MAXIMA por producto"
        tareas.launch {
            avisos.currentSnackbarData?.dismiss()
            // Con botón, el aviso se quedaría fijo si no se indica la duración.
            val respuesta = avisos.showSnackbar(texto, "Ver carrito", duration = SnackbarDuration.Long)
            if (respuesta == SnackbarResult.ActionPerformed) irACarrito()
        }
    }

    Scaffold(
        Modifier.imePadding(),
        containerColor = Colores.Blanco,
        topBar = { BarraSuperior(p?.nombre.orEmpty(), alVolver) },
        snackbarHost = { SnackbarHost(avisos) },
        bottomBar = {
            if (p != null && !sinSitio) {
                BarraCompra(
                    precio = vm.precio?.let(::soles) ?: textoPrecio(p),
                    boton = if (p.soloCotizar) "Cotizar" else "Añadir al carrito",
                    alPulsar = { if (p.soloCotizar) cotizar() else comprar() },
                )
            }
        },
    ) { margenes ->
        if (p == null || d == null) return@Scaffold Cargando(Modifier.padding(margenes))
        LazyColumn(Modifier.fillMaxSize().padding(margenes), lista) {
            item { Galeria(d.fotos, vm.variante?.foto, p.nombre) }
            item {
                Column(Modifier.padding(Margen), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    vm.grupo?.let { g ->
                        Text(
                            g.nombre, Modifier.clickable { irACategoria(g.id) }.padding(vertical = 4.dp),
                            color = Colores.NaranjaTexto, style = MaterialTheme.typography.titleSmall,
                        )
                    }
                    Text(
                        p.nombre, Modifier.semantics { heading() },
                        style = MaterialTheme.typography.headlineMedium, color = Colores.Marino,
                    )
                    Text(
                        (p.marcas + "Código ${p.sku}").joinToString(" · "),
                        color = Colores.TextoSuave, style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        vm.precio?.let(::soles) ?: textoPrecio(p),
                        style = MaterialTheme.typography.headlineMedium, color = Colores.Marino,
                    )
                    d.resumen.forEach { TextoBloque(it, Modifier) }
                }
            }
            item {
                Column(Modifier.padding(horizontal = Margen), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    d.opciones.forEach { o ->
                        SelectorOpcion(o, vm.elegidas[o.clave], disponibles(d, o.clave, vm.elegidas)) { vm.elegir(o.clave, it) }
                    }
                    if (p.soloCotizar) {
                        Text(
                            "El precio depende de las opciones que elijas. Pide una cotización.",
                            Modifier.fillMaxWidth().clip(Redondeo).background(Colores.NaranjaSuave).padding(12.dp),
                            color = Colores.Marino,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Cantidad", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, color = Colores.Marino)
                        SelectorCantidad(vm.cantidad, vm::cambiarCantidad)
                    }
                    if (!p.soloCotizar) Boton("Cotizar por cantidad", ::cotizar, Modifier.fillMaxWidth(), EstiloBoton.BORDE)
                    Boton(
                        "Consultar por WhatsApp",
                        { contexto.abrir(enlaceWhatsapp(whatsapp, "Hola, quiero consultar por ${p.nombre} (código ${p.sku}).")) },
                        Modifier.fillMaxWidth(), EstiloBoton.BORDE,
                    )
                    Boton(
                        if (d.ficha.isNotEmpty()) "Ver ficha técnica (PDF)" else "Pedir ficha técnica por WhatsApp",
                        {
                            contexto.abrir(
                                d.ficha.ifEmpty { enlaceWhatsapp(whatsapp, "Hola, necesito la ficha técnica de ${p.nombre} (código ${p.sku}).") },
                            )
                        },
                        Modifier.fillMaxWidth(), EstiloBoton.BORDE,
                    )
                }
            }
            if (descripcion.isNotEmpty()) item { Subtitulo("Descripción") }
            items(descripcion) { grupo ->
                if (grupo.first().tipo == "tr") Tabla(grupo.map { it.celdas })
                else TextoBloque(grupo.single(), Modifier.padding(horizontal = Margen, vertical = 3.dp))
            }
            if (d.atributos.isNotEmpty()) {
                item { Subtitulo("Información adicional") }
                items(d.atributos) { FilaTabla(it) }
            }
            item { Box(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun Subtitulo(texto: String) {
    Text(
        texto, Modifier.padding(start = Margen, end = Margen, top = 28.dp, bottom = 6.dp).semantics { heading() },
        style = MaterialTheme.typography.titleLarge, color = Colores.Marino,
    )
}

@Composable
private fun Galeria(fotos: List<String>, fotoVariante: String?, nombre: String) {
    val paginas = rememberPagerState { fotos.size }
    LaunchedEffect(fotoVariante) {
        val i = fotos.indexOf(fotoVariante)
        if (i >= 0) paginas.animateScrollToPage(i)
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // Solo carga la foto visible: hay fichas con 24.
        // Como mucho media pantalla larga: en horizontal, la foto no debe tapar el precio.
        val alto = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() }
        HorizontalPager(paginas, Modifier.fillMaxWidth().heightIn(max = minOf(420.dp, alto * 0.55f))) { i ->
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Foto(fotos[i], "$nombre, foto ${i + 1} de ${fotos.size}", Modifier.aspectRatio(1f).padding(12.dp))
            }
        }
        if (fotos.size > 1) {
            Text(
                "${paginas.currentPage + 1} / ${fotos.size}",
                Modifier.clip(CircleShape).background(Colores.FondoSuave).padding(horizontal = 12.dp, vertical = 4.dp),
                color = Colores.TextoSuave, style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SelectorOpcion(opcion: Opcion, elegido: String?, disponibles: Set<String>, alElegir: (String) -> Unit) {
    Column {
        val nombre = opcion.valores.find { it.id == elegido }?.nombre
        Text(
            if (nombre == null) opcion.nombre else "${opcion.nombre}: $nombre",
            style = MaterialTheme.typography.titleMedium, color = Colores.Marino,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            opcion.valores.forEach { v ->
                val existe = v.id in disponibles
                FilterChip(
                    v.id == elegido, { alElegir(v.id) },
                    { Text(v.nombre, textDecoration = if (existe) null else TextDecoration.LineThrough) },
                    Modifier.heightIn(min = 40.dp).semantics { if (!existe) stateDescription = "No disponible con lo elegido" },
                )
            }
        }
    }
}

/** DELICADO (dinero): el número se puede escribir, y lo que se ve debe ser lo que se compra. [producto] distingue los botones de cada línea para el lector de pantalla. */
@Composable
fun SelectorCantidad(cantidad: Int, alCambiar: (Int) -> Unit, producto: String = "") {
    // Texto aparte: mientras se borra para escribir otro número, la cantidad no cambia.
    var texto by remember(cantidad) { mutableStateOf("$cantidad") }
    val foco = LocalFocusManager.current
    val de = if (producto.isEmpty()) "" else ", $producto"
    Row(Modifier.border(1.dp, Colores.TextoSuave, Redondeo), verticalAlignment = Alignment.CenterVertically) {
        BotonIcono(Icono.MENOS, "Menos$de", { alCambiar(cantidad - 1) }, activo = cantidad > 1)
        BasicTextField(
            texto,
            { t ->
                val cifras = t.filter(Char::isDigit).take(6)
                texto = if ((cifras.toIntOrNull() ?: 0) > CANTIDAD_MAXIMA) "$CANTIDAD_MAXIMA" else cifras
                texto.toIntOrNull()?.takeIf { it >= 1 }?.let(alCambiar)
            },
            Modifier.widthIn(min = 48.dp).width(IntrinsicSize.Min).onFocusChanged { if (!it.isFocused) texto = "$cantidad" }
                .semantics { contentDescription = "Cantidad$de: $cantidad"; liveRegion = LiveRegionMode.Polite },
            textStyle = MaterialTheme.typography.titleMedium.copy(color = Colores.Texto, textAlign = TextAlign.Center),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            // Al soltar el foco se repone el número si quedó vacío o en cero.
            keyboardActions = KeyboardActions(onDone = { foco.clearFocus() }),
            singleLine = true,
        )
        BotonIcono(Icono.MAS, "Más$de", { alCambiar(cantidad + 1) }, activo = cantidad < CANTIDAD_MAXIMA)
    }
}

@Composable
private fun BarraCompra(precio: String, boton: String, alPulsar: () -> Unit) {
    Column(Modifier.background(Colores.Blanco).navigationBarsPadding()) {
        HorizontalDivider(color = Colores.Linea)
        val margen = Modifier.padding(horizontal = Margen, vertical = 8.dp)
        if (LocalDensity.current.fontScale > 1.3f) {
            // Con letra muy grande no caben uno al lado del otro.
            Column(margen) {
                Text(precio, style = MaterialTheme.typography.titleLarge, color = Colores.Marino)
                Boton(boton, alPulsar, Modifier.fillMaxWidth())
            }
        } else {
            Row(margen, Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                Text(precio, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge, color = Colores.Marino)
                Boton(boton, alPulsar)
            }
        }
    }
}

@Composable
private fun TextoBloque(b: Bloque, modifier: Modifier) {
    when (b.tipo) {
        "h" -> Text(
            b.texto, modifier.padding(top = 10.dp).semantics { heading() },
            style = MaterialTheme.typography.titleMedium, color = Colores.Marino,
        )
        "tr" -> FilaTabla(b.celdas)
        else -> {
            val texto = remember(b) {
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(b.texto.take(b.negrita)) }
                    append(b.texto.drop(b.negrita))
                }
            }
            if (b.tipo == "li") {
                Row(modifier) {
                    Text("•", Modifier.padding(end = 8.dp), color = Colores.NaranjaTexto)
                    Text(texto)
                }
            } else {
                Text(texto, modifier)
            }
        }
    }
}

private fun Bloque.esTituloDescripcion() = normalizar(texto).trim(' ', ':', '.') == "descripcion"

/** Junta las filas seguidas de una tabla, para que se desplacen a la vez. */
private fun agrupar(bloques: List<Bloque>): List<List<Bloque>> {
    val grupos = mutableListOf<MutableList<Bloque>>()
    for (b in bloques) {
        if (b.tipo == "tr" && grupos.lastOrNull()?.last()?.tipo == "tr") grupos.last().add(b) else grupos.add(mutableListOf(b))
    }
    return grupos
}

/** Hasta 3 columnas caben en el ancho del teléfono; con más, la tabla se desplaza de lado. */
@Composable
private fun Tabla(filas: List<List<String>>) {
    if (filas.maxOf { it.size } <= 3) return Column { filas.forEach { FilaTabla(it) } }
    val ancho = 116.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)
    Column(Modifier.padding(horizontal = Margen).horizontalScroll(rememberScrollState())) {
        filas.forEach { celdas ->
            Row(Modifier.height(IntrinsicSize.Min)) {
                celdas.forEach { celda ->
                    Text(
                        // Una celda sola es un título: ocupa lo que necesite.
                        celda,
                        Modifier.then(if (celdas.size == 1) Modifier else Modifier.width(ancho)).fillMaxHeight()
                            .border(0.5.dp, Colores.Linea).padding(8.dp),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}

@Composable
private fun FilaTabla(celdas: List<String>) {
    Row(Modifier.padding(horizontal = Margen).fillMaxWidth().height(IntrinsicSize.Min).border(0.5.dp, Colores.Linea)) {
        celdas.forEachIndexed { i, celda ->
            if (i > 0) VerticalDivider(Modifier.fillMaxHeight(), color = Colores.Linea)
            Text(
                celda, Modifier.weight(1f).padding(8.dp), style = MaterialTheme.typography.bodySmall,
                fontWeight = if (i == 0 && celdas.size > 1) FontWeight.Bold else null,
            )
        }
    }
}
