package com.topepp.app.ui.tema

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.topepp.app.data.Producto
import com.topepp.app.logica.textoPrecio
import kotlinx.coroutines.delay

val Redondeo = RoundedCornerShape(8.dp)
val Margen = 16.dp

/** Hueco neutro mientras carga la foto, o si no hay internet. */
private val hueco = ColorPainter(Colores.FondoSuave)

/** Coil ajusta la imagen al tamaño en que se muestra: no llena la memoria con fotos enteras. */
@Composable
fun Foto(url: String, descripcion: String?, modifier: Modifier = Modifier) {
    var intento by remember(url) { mutableIntStateOf(0) }
    var fallo by remember(url) { mutableStateOf(false) }
    // Coil no reintenta solo al volver internet. Espera cada vez más, y se detiene al salir de pantalla.
    if (fallo) {
        LaunchedEffect(intento) {
            delay(5_000L * (intento + 1))
            fallo = false
            intento++
        }
    }
    key(intento) {
        AsyncImage(
            url, descripcion, modifier, placeholder = hueco, error = hueco,
            onError = { fallo = url.isNotEmpty() }, contentScale = ContentScale.Fit,
        )
    }
}

enum class EstiloBoton(val fondo: Color, val texto: Color, val borde: Color) {
    AZUL(Colores.Azul, Colores.Blanco, Colores.Azul),
    BORDE(Colores.Blanco, Colores.Azul, Colores.Azul),
    /** Sobre fondo azul. */
    CLARO(Colores.Blanco, Colores.Azul, Colores.Blanco),
    BORDE_CLARO(Colores.Azul, Colores.Blanco, Colores.Blanco),
}

@Composable
fun Boton(
    texto: String,
    alPulsar: () -> Unit,
    modifier: Modifier = Modifier,
    estilo: EstiloBoton = EstiloBoton.AZUL,
    activo: Boolean = true,
) {
    Button(
        alPulsar,
        modifier.heightIn(min = 48.dp),
        enabled = activo,
        shape = Redondeo,
        colors = ButtonDefaults.buttonColors(containerColor = estilo.fondo, contentColor = estilo.texto),
        border = BorderStroke(2.dp, if (activo) estilo.borde else Colores.Linea),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    ) { Text(texto, textAlign = TextAlign.Center) }
}

@Composable
fun BotonIcono(icono: Icono, descripcion: String, alPulsar: () -> Unit, modifier: Modifier = Modifier, activo: Boolean = true) {
    IconButton(alPulsar, modifier.semantics { contentDescription = descripcion }, enabled = activo) { IconoTrazo(icono) }
}

/** Cabecera de las pantallas con «volver». */
@Composable
fun BarraSuperior(titulo: String, alVolver: (() -> Unit)?) {
    Column(Modifier.background(Colores.Blanco).statusBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (alVolver != null) BotonIcono(Icono.ATRAS, "Volver", alVolver)
            Text(
                titulo,
                Modifier.weight(1f).padding(horizontal = if (alVolver == null) 12.dp else 4.dp).semantics { heading() },
                style = MaterialTheme.typography.titleLarge, color = Colores.Marino,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
        HorizontalDivider(color = Colores.Linea)
    }
}

@Composable
fun Titulo(texto: String, modifier: Modifier = Modifier) {
    Text(
        texto, modifier.semantics { heading() },
        style = MaterialTheme.typography.headlineMedium, color = Colores.Marino,
    )
}

/** Parece el buscador, pero al tocarlo abre el listado, que es donde se escribe. */
@Composable
fun BuscadorFalso(alPulsar: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().clip(Redondeo).border(2.dp, Colores.Azul, Redondeo)
            .clickable(role = Role.Button, onClickLabel = "Buscar productos", onClick = alPulsar)
            .heightIn(min = 50.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("Producto, marca o código", Modifier.weight(1f).padding(horizontal = 16.dp), color = Colores.TextoSuave)
        Box(Modifier.background(Colores.Azul).padding(horizontal = 18.dp, vertical = 13.dp)) {
            IconoTrazo(Icono.BUSCAR, color = Colores.Blanco)
        }
    }
}

@Composable
fun TarjetaProducto(p: Producto, grupo: String, alPulsar: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.clip(Redondeo).background(Colores.Blanco).border(1.dp, Colores.Linea, Redondeo)
            .clickable(role = Role.Button, onClick = alPulsar).padding(10.dp),
    ) {
        Box {
            Foto(p.foto, null, Modifier.fillMaxWidth().aspectRatio(1f))
            if (p.destacado) {
                Text(
                    "Destacado",
                    Modifier.clip(RoundedCornerShape(4.dp)).background(Colores.Naranja).padding(horizontal = 8.dp, vertical = 3.dp),
                    color = Colores.Marino, style = MaterialTheme.typography.labelMedium,
                )
            }
        }
        Text(
            grupo, Modifier.padding(top = 10.dp), color = Colores.NaranjaTexto,
            style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
        // Altura fija de líneas: así las dos tarjetas de una fila quedan iguales.
        Text(
            p.nombre, Modifier.padding(top = 2.dp), color = Colores.Marino, minLines = 2, maxLines = 2,
            overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleSmall,
        )
        Text(
            p.tipo, color = Colores.TextoSuave, minLines = 2, maxLines = 2,
            overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall,
        )
        Text(
            textoPrecio(p), Modifier.padding(top = 8.dp), color = Colores.Marino, minLines = 2,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

@Composable
fun Cargando(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(Modifier.semantics { contentDescription = "Cargando" }, color = Colores.Azul)
    }
}

/** Mensaje centrado con una salida: carrito vacío, sin resultados, pago hecho... */
@Composable
fun Mensaje(titulo: String, texto: String, boton: String, alPulsar: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        // paneTitle: el lector de pantalla anuncia el mensaje al aparecer.
        modifier.fillMaxWidth().semantics { paneTitle = titulo }.padding(horizontal = 32.dp, vertical = 48.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            titulo, Modifier.semantics { heading() }, textAlign = TextAlign.Center, color = Colores.Marino,
            style = MaterialTheme.typography.titleLarge,
        )
        Text(texto, textAlign = TextAlign.Center, color = Colores.TextoSuave)
        Boton(boton, alPulsar)
    }
}

/** Abre WhatsApp, el teléfono, el correo o un PDF con la app que tenga el cliente. */
fun Context.abrir(enlace: String) {
    val accion = when (enlace.substringBefore(':')) {
        "tel" -> Intent.ACTION_DIAL // solo marca: el cliente decide si llama
        "mailto" -> Intent.ACTION_SENDTO
        else -> Intent.ACTION_VIEW
    }
    try {
        startActivity(Intent(accion, Uri.parse(enlace)))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(this, "No hay ninguna app para abrir este enlace.", Toast.LENGTH_LONG).show()
    }
}
