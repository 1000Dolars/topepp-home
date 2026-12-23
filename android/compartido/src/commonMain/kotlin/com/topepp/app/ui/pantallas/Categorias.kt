package com.topepp.app.ui.pantallas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.topepp.app.data.Catalogo
import com.topepp.app.ui.tema.BarraSuperior
import com.topepp.app.ui.tema.BuscadorFalso
import com.topepp.app.ui.tema.Cargando
import com.topepp.app.ui.tema.Colores
import com.topepp.app.ui.tema.Foto
import com.topepp.app.ui.tema.Margen
import com.topepp.app.ui.tema.Titulo

@Composable
fun PantallaCategorias(catalogo: Catalogo?, irABuscar: () -> Unit, irACategoria: (String) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        BarraSuperior("Categorías", null)
        if (catalogo == null) return@Column Cargando()
        LazyColumn(Modifier.fillMaxSize()) {
            item { BuscadorFalso(irABuscar, Modifier.padding(Margen)) }
            item { Fila("Todos los productos", "", catalogo.productos.size) { irACategoria(Catalogo.TODOS) } }
            // «Ojos y rostro» son varias categorías sueltas: en ese caso se muestra cada una.
            seccion(catalogo, "Protección personal", catalogo.epp.flatMap { it.categorias }, irACategoria)
            seccion(catalogo, "Seguridad en planta y vía pública", catalogo.industrial, irACategoria)
            seccion(catalogo, "Otros suministros", catalogo.otros, irACategoria)
        }
    }
}

private fun LazyListScope.seccion(catalogo: Catalogo, titulo: String, ids: List<String>, irACategoria: (String) -> Unit) {
    item { Titulo(titulo, Modifier.padding(start = Margen, end = Margen, top = 28.dp, bottom = 8.dp)) }
    items(ids.mapNotNull(catalogo.categorias::get), key = { it.id }) { c ->
        Fila(c.nombre, c.foto, c.productos.size) { irACategoria(c.id) }
    }
}

@Composable
private fun Fila(nombre: String, foto: String, cantidad: Int, alPulsar: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = alPulsar).heightIn(min = 64.dp)
            .padding(horizontal = Margen, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (foto.isNotEmpty()) Foto(foto, null, Modifier.padding(end = 14.dp).size(48.dp))
        Text(nombre, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, color = Colores.Marino)
        Text("$cantidad", color = Colores.TextoSuave)
    }
    HorizontalDivider(Modifier.padding(horizontal = Margen), color = Colores.Linea)
}
