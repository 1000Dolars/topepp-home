package com.topepp.app.ui.pantallas

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.topepp.app.R
import com.topepp.app.data.Catalogo
import com.topepp.app.data.Zona
import com.topepp.app.logica.enlaceWhatsapp
import com.topepp.app.ui.tema.Boton
import com.topepp.app.ui.tema.BuscadorFalso
import com.topepp.app.ui.tema.Colores
import com.topepp.app.ui.tema.EstiloBoton
import com.topepp.app.ui.tema.Foto
import com.topepp.app.ui.tema.Margen
import com.topepp.app.ui.tema.Redondeo
import com.topepp.app.ui.tema.TarjetaProducto
import com.topepp.app.ui.tema.Titulo
import com.topepp.app.ui.tema.abrir

/** [catalogo] es null un instante al abrir: la parte de arriba se dibuja sin esperarlo. */
@Composable
fun PantallaInicio(
    catalogo: Catalogo?,
    irABuscar: () -> Unit,
    irACategoria: (String) -> Unit,
    irAFicha: (String) -> Unit,
    irACotizar: () -> Unit,
) {
    val contexto = LocalContext.current
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Column(Modifier.padding(horizontal = Margen, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Image(painterResource(R.drawable.logo), "TopEpp", Modifier.height(40.dp))
            BuscadorFalso(irABuscar)
        }
        HorizontalDivider(color = Colores.Linea)
        // La lista se crea ya completa: con un solo elemento perdería la posición al girar el teléfono.
        if (catalogo == null) return@Column Portada({ irACategoria(Catalogo.TODOS) }, irACotizar)
        LazyColumn(Modifier.fillMaxSize()) {
            item { Portada({ irACategoria(Catalogo.TODOS) }, irACotizar) }
            item {
                Titulo("¿Qué necesitas proteger?", Modifier.padding(start = Margen, end = Margen, top = 28.dp, bottom = 14.dp))
            }
            items(catalogo.epp.chunked(2)) { fila ->
                Row(
                    Modifier.padding(horizontal = Margen).padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    fila.forEach { z ->
                        TarjetaZona(z, catalogo.categorias[z.categorias.first()]?.foto.orEmpty(), Modifier.weight(1f)) {
                            irACategoria(z.categorias.first())
                        }
                    }
                }
            }
            item { Confianza() }
            item { Titulo("Productos destacados", Modifier.padding(start = Margen, end = Margen, top = 28.dp, bottom = 14.dp)) }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = Margen),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(catalogo.portada, key = { it.sku }) { p ->
                        TarjetaProducto(p, catalogo.categorias[p.grupo]?.nombre.orEmpty(), { irAFicha(p.sku) }, Modifier.width(170.dp))
                    }
                }
            }
            item {
                Boton(
                    "Ver los ${catalogo.productos.size} productos", { irACategoria(Catalogo.TODOS) },
                    Modifier.fillMaxWidth().padding(Margen), EstiloBoton.BORDE,
                )
            }
            item {
                Empresas(irACotizar) {
                    contexto.abrir(
                        enlaceWhatsapp(catalogo.empresa.whatsapp, "Hola, quiero cotizar equipos de protección para mi empresa."),
                    )
                }
            }
        }
    }
}

@Composable
private fun Portada(irAProductos: () -> Unit, irACotizar: () -> Unit) {
    Column(Modifier.background(Colores.Naranja)) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 28.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                "Equipos de protección personal para tu trabajo y tu empresa", Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineLarge, color = Colores.Marino,
            )
            Text(
                "Cascos, guantes, calzado, arneses y ropa de trabajo de marcas reconocidas, con envíos a Lima y provincias.",
                color = Colores.Marino,
            )
            Boton("Comprar productos", irAProductos, Modifier.fillMaxWidth())
            Boton("Solicitar cotización", irACotizar, Modifier.fillMaxWidth(), EstiloBoton.BORDE)
        }
        AsyncImage(
            R.drawable.portada, null, Modifier.fillMaxWidth().height(200.dp),
            contentScale = ContentScale.Crop, alignment = BiasAlignment(-0.4f, 0f),
        )
    }
}

@Composable
private fun TarjetaZona(zona: Zona, foto: String, modifier: Modifier, alPulsar: () -> Unit) {
    Column(
        modifier.clip(Redondeo).border(1.dp, Colores.Linea, Redondeo).clickable(role = Role.Button, onClick = alPulsar),
    ) {
        Foto(foto, null, Modifier.fillMaxWidth().height(120.dp).padding(6.dp))
        HorizontalDivider(thickness = 3.dp, color = Colores.Naranja)
        Text(
            zona.nombre, Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            style = MaterialTheme.typography.titleMedium, color = Colores.Marino,
        )
    }
}

@Composable
private fun Confianza() {
    val puntos = listOf(
        "Envío gratis" to "En compras mayores a S/ 1000",
        "Lima y provincias" to "Enviamos tu pedido a todo el Perú",
        "Ficha técnica en PDF" to "Disponible en casi todos los productos",
    )
    Column(
        Modifier.padding(top = 16.dp).fillMaxWidth().background(Colores.Naranja).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        puntos.forEach { (titulo, texto) ->
            Column {
                Text(titulo, style = MaterialTheme.typography.titleMedium, color = Colores.Marino)
                Text(texto, style = MaterialTheme.typography.bodyMedium, color = Colores.Marino)
            }
        }
    }
}

@Composable
private fun Empresas(irACotizar: () -> Unit, abrirWhatsapp: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().background(Colores.Azul).padding(horizontal = 20.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            "¿Compras para una empresa?", Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineMedium, color = Colores.Blanco,
        )
        Text("Envíanos tu lista con cantidades y tallas. Un asesor te responde con precios por volumen.", color = Colores.Blanco)
        Boton("Pedir cotización", irACotizar, Modifier.fillMaxWidth(), EstiloBoton.CLARO)
        Boton("Escribir por WhatsApp", abrirWhatsapp, Modifier.fillMaxWidth(), EstiloBoton.BORDE_CLARO)
    }
}
