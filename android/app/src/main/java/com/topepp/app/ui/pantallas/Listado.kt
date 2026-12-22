package com.topepp.app.ui.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.topepp.app.data.Catalogo
import com.topepp.app.data.Categoria
import com.topepp.app.logica.Faceta
import com.topepp.app.logica.Filtros
import com.topepp.app.logica.Orden
import com.topepp.app.ui.ListadoViewModel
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
import com.topepp.app.ui.tema.TarjetaProducto
import com.topepp.app.ui.tema.Titulo

@Composable
fun PantallaListado(
    vm: ListadoViewModel,
    /** Al venir del buscador de Inicio, el teclado se abre solo. */
    enfocar: Boolean,
    alVolver: () -> Unit,
    irACategoria: (String) -> Unit,
    irAFicha: (String) -> Unit,
    buscarEnTodo: (String) -> Unit,
) {
    var verFiltros by rememberSaveable { mutableStateOf(false) }
    val rejilla = rememberLazyGridState()
    val catalogo = vm.catalogo
    val categoria = vm.categoria
    val resultado = vm.resultado

    Column(Modifier.fillMaxSize()) {
        BarraBuscador(vm, enfocar, alVolver)
        if (catalogo == null || categoria == null || resultado == null) return@Column Cargando()

        // Al cambiar lo que se busca, se vuelve arriba; al regresar de una ficha, no.
        val criterio = listOf(vm.consulta, vm.filtros, vm.orden).toString()
        var anterior by rememberSaveable { mutableStateOf(criterio) }
        LaunchedEffect(criterio) {
            if (criterio != anterior) {
                anterior = criterio
                rejilla.scrollToItem(0)
            }
        }

        LazyVerticalGrid(
            // 150 y no 160: así caben dos columnas en un teléfono de 360 dp.
            GridCells.Adaptive(150.dp), Modifier.fillMaxSize().imePadding(), rejilla,
            contentPadding = PaddingValues(Margen),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }, contentType = "cabecera") {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Titulo(if (categoria.id == Catalogo.TODOS) "Todos los productos" else categoria.titulo)
                    // «Pies» no tiene subcategorías, sino hermanas: botas, zapatillas y dieléctricos.
                    val hijas = categoria.hijas.ifEmpty {
                        catalogo.epp.find { categoria.id in it.categorias }?.categorias.orEmpty() - categoria.id
                    }.mapNotNull(catalogo.categorias::get)
                    if (hijas.isNotEmpty() && vm.consulta.isBlank()) Subcategorias(hijas, irACategoria)
                    Herramientas(vm, resultado.size) { verFiltros = true }
                }
            }
            if (resultado.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }, contentType = "vacio") {
                    if (categoria.id != Catalogo.TODOS && vm.consulta.isNotBlank() && vm.filtros.activos == 0) {
                        Mensaje(
                            "No encontramos productos", "Solo buscamos en ${categoria.nombre}.", "Buscar en todos los productos",
                            { buscarEnTodo(vm.consulta) },
                        )
                    } else {
                        Mensaje(
                            "No encontramos productos", "Prueba con otra palabra o quita algún filtro.", "Quitar búsqueda y filtros",
                            { vm.consulta = ""; vm.filtros = Filtros() },
                        )
                    }
                }
            }
            items(resultado, key = { it.sku }, contentType = { "producto" }) { p ->
                TarjetaProducto(p, catalogo.categorias[p.grupo]?.nombre.orEmpty(), { irAFicha(p.sku) })
            }
        }
        if (verFiltros) HojaFiltros(vm, resultado.size) { verFiltros = false }
    }
}

@Composable
private fun BarraBuscador(vm: ListadoViewModel, enfocar: Boolean, alVolver: () -> Unit) {
    val foco = remember { FocusRequester() }
    val gestorFoco = LocalFocusManager.current
    // Solo la primera vez: al volver de una ficha no debe saltar el teclado.
    var pendiente by rememberSaveable { mutableStateOf(enfocar) }
    LaunchedEffect(Unit) {
        if (pendiente) {
            pendiente = false
            foco.requestFocus()
        }
    }
    Column(Modifier.background(Colores.Blanco).statusBarsPadding()) {
        Row(Modifier.padding(start = 4.dp, end = Margen, top = 6.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            BotonIcono(Icono.ATRAS, "Volver", alVolver)
            OutlinedTextField(
                vm.consulta, { vm.consulta = it }, Modifier.weight(1f).focusRequester(foco),
                placeholder = {
                    val donde = vm.categoria?.takeIf { it.id != Catalogo.TODOS }?.nombre
                    Text(
                        if (donde == null) "Producto, marca o código" else "Buscar en $donde",
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                },
                trailingIcon = {
                    if (vm.consulta.isNotEmpty()) BotonIcono(Icono.CERRAR, "Borrar búsqueda", { vm.consulta = "" })
                },
                singleLine = true, shape = Redondeo,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { gestorFoco.clearFocus() }),
            )
        }
        HorizontalDivider(color = Colores.Linea)
    }
}

@Composable
private fun Subcategorias(hijas: List<Categoria>, irACategoria: (String) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(hijas, key = { it.id }) { c ->
            Row(
                Modifier.clip(Redondeo).border(1.dp, Colores.Linea, Redondeo)
                    .clickable(role = Role.Button) { irACategoria(c.id) }.padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically,
            ) {
                Foto(c.foto, null, Modifier.size(40.dp))
                Column {
                    Text(c.nombre, style = MaterialTheme.typography.titleSmall, color = Colores.Marino)
                    Text(cuantos(c.productos.size), style = MaterialTheme.typography.bodySmall, color = Colores.TextoSuave)
                }
            }
        }
    }
}

private fun cuantos(n: Int) = if (n == 1) "1 producto" else "$n productos"

@Composable
private fun Herramientas(vm: ListadoViewModel, total: Int, abrirFiltros: () -> Unit) {
    var abierto by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val activos = vm.filtros.activos
            Boton(if (activos == 0) "Filtrar" else "Filtrar ($activos)", abrirFiltros, Modifier.weight(1f), EstiloBoton.BORDE)
            Box(Modifier.weight(1f)) {
                Boton(
                    if (vm.orden == Orden.RECOMENDADOS) "Ordenar" else vm.orden.texto, { abierto = true },
                    Modifier.fillMaxWidth(), EstiloBoton.BORDE,
                )
                DropdownMenu(abierto, { abierto = false }) {
                    Orden.entries.forEach { o ->
                        DropdownMenuItem({ Text(o.texto) }, { vm.orden = o; abierto = false })
                    }
                }
            }
        }
        // El lector de pantalla anuncia el número cuando cambia.
        Text(cuantos(total), Modifier.semantics { liveRegion = LiveRegionMode.Polite }, color = Colores.TextoSuave)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HojaFiltros(vm: ListadoViewModel, total: Int, cerrar: () -> Unit) {
    ModalBottomSheet(cerrar, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(horizontal = Margen),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            vm.facetas.forEach { GrupoFiltro(it, vm) }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Precio (S/)", style = MaterialTheme.typography.titleMedium, color = Colores.Marino)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CampoPrecio("Desde", vm.filtros.desde, Modifier.weight(1f)) { vm.filtros = vm.filtros.copy(desde = it) }
                    CampoPrecio("Hasta", vm.filtros.hasta, Modifier.weight(1f)) { vm.filtros = vm.filtros.copy(hasta = it) }
                }
            }
        }
        Row(Modifier.padding(Margen), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Boton("Quitar filtros", { vm.filtros = Filtros() }, Modifier.weight(1f), EstiloBoton.BORDE)
            Boton("Ver ${cuantos(total)}", cerrar, Modifier.weight(1f))
        }
    }
}

/** Soles enteros en pantalla, céntimos en el filtro. El teclado de NumberPassword no tiene punto decimal. */
@Composable
private fun CampoPrecio(etiqueta: String, valor: Int?, modifier: Modifier, alCambiar: (Int?) -> Unit) {
    OutlinedTextField(
        valor?.let { "${it / 100}" }.orEmpty(),
        // Seis cifras como máximo: un número mayor no cabría en un Int al pasarlo a céntimos.
        { t -> alCambiar(t.substringBefore('.').filter(Char::isDigit).take(6).toIntOrNull()?.times(100)) },
        modifier, label = { Text(etiqueta) }, singleLine = true, shape = Redondeo,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GrupoFiltro(faceta: Faceta, vm: ListadoViewModel) {
    val visibles = 10
    var todos by rememberSaveable(faceta.titulo) { mutableStateOf(false) }
    val elegidos = vm.filtros.elegidos(faceta.tipo)
    Column {
        Text(faceta.titulo, style = MaterialTheme.typography.titleMedium, color = Colores.Marino)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (if (todos) faceta.valores else faceta.valores.take(visibles)).forEach { (valor, n) ->
                FilterChip(
                    valor in elegidos, { vm.filtros = vm.filtros.alternar(faceta.tipo, valor) },
                    { Text("$valor ($n)") }, Modifier.heightIn(min = 40.dp),
                )
            }
        }
        if (faceta.valores.size > visibles) {
            TextButton({ todos = !todos }) { Text(if (todos) "Ver menos" else "Ver ${faceta.valores.size - visibles} más") }
        }
    }
}
