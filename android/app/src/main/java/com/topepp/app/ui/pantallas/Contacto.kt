package com.topepp.app.ui.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.topepp.app.data.Empresa
import com.topepp.app.logica.Partida
import com.topepp.app.logica.enlaceWhatsapp
import com.topepp.app.logica.mensajeCotizacion
import com.topepp.app.logica.rucValido
import com.topepp.app.ui.CotizacionViewModel
import com.topepp.app.ui.tema.BarraSuperior
import com.topepp.app.ui.tema.Boton
import com.topepp.app.ui.tema.Cargando
import com.topepp.app.ui.tema.Colores
import com.topepp.app.ui.tema.EstiloBoton
import com.topepp.app.ui.tema.Margen
import com.topepp.app.ui.tema.Redondeo
import com.topepp.app.ui.tema.abrir

private const val SITIO = "https://www.topepp.com"

@Composable
fun PantallaContacto(empresa: Empresa?, irACotizar: () -> Unit) {
    val contexto = LocalContext.current
    Column(Modifier.fillMaxSize()) {
        BarraSuperior("Contacto", null)
        if (empresa == null) return@Column Cargando()
        Column(Modifier.verticalScroll(rememberScrollState()).padding(Margen), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Boton("Solicitar cotización", irACotizar, Modifier.fillMaxWidth())
            Boton(
                "Escribir por WhatsApp",
                { contexto.abrir(enlaceWhatsapp(empresa.whatsapp, "Hola, estoy interesado en sus productos.")) },
                Modifier.fillMaxWidth(), EstiloBoton.BORDE,
            )
            empresa.telefonos.forEach { t -> Dato("Teléfono", t) { contexto.abrir("tel:" + t.replace(" ", "")) } }
            Dato("Correo", empresa.correo) { contexto.abrir("mailto:${empresa.correo}") }
            Dato("Dirección", empresa.direccion, null)
            Dato("Tus derechos", "Libro de Reclamaciones") { contexto.abrir("$SITIO/libro-de-reclamaciones/") }
            Dato("Tus derechos", "Reembolso y garantía") { contexto.abrir("$SITIO/politica-de-reembolso/") }
            Dato("Legal", "Privacidad") { contexto.abrir("$SITIO/politica-de-privacidad/") }
            Dato("Legal", "Términos y condiciones") { contexto.abrir("$SITIO/terminos-y-condiciones-de-uso/") }
        }
    }
}

@Composable
private fun Dato(titulo: String, valor: String, alPulsar: (() -> Unit)?) {
    Column(Modifier.fillMaxWidth().then(if (alPulsar == null) Modifier else Modifier.clickable(onClick = alPulsar)).padding(vertical = 8.dp)) {
        Text(titulo, style = MaterialTheme.typography.bodySmall, color = Colores.TextoSuave)
        Text(valor, style = MaterialTheme.typography.titleMedium, color = if (alPulsar == null) Colores.Texto else Colores.Azul)
    }
    HorizontalDivider(color = Colores.Linea)
}

/** DELICADO (datos personales): nombre y RUC no se guardan (ver CotizacionViewModel); solo van en el mensaje que el cliente envía. */
@Composable
fun PantallaCotizacion(vm: CotizacionViewModel, partidas: List<Partida>, whatsapp: String, alVolver: () -> Unit) {
    val contexto = LocalContext.current
    val faltaNombre = vm.nombre.isBlank()
    val faltaNota = partidas.isEmpty() && vm.nota.isBlank()

    Column(Modifier.fillMaxSize().navigationBarsPadding().imePadding()) {
        BarraSuperior("Solicitar cotización", alVolver)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(Margen),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (partidas.isNotEmpty()) {
                Column(
                    Modifier.fillMaxWidth().clip(Redondeo).background(Colores.FondoSuave).padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    partidas.forEach { p ->
                        Text("${p.cantidad} × ${p.nombre}", style = MaterialTheme.typography.titleSmall, color = Colores.Marino)
                        val datos = p.opciones.map { "${it.key}: ${it.value}" } + listOf(p.venta).filter { it.isNotEmpty() }
                        if (datos.isNotEmpty()) {
                            Text(
                                datos.joinToString(", "),
                                style = MaterialTheme.typography.bodySmall, color = Colores.TextoSuave,
                            )
                        }
                    }
                }
            }
            Campo(
                "Nombre y apellido", vm.nombre, { vm.nombre = it }, if (vm.intentado && faltaNombre) "Escribe tu nombre" else null,
                KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
            )
            Campo(
                "RUC (opcional, 11 dígitos)", vm.ruc, { vm.ruc = it.filter(Char::isDigit).take(11) },
                if (vm.intentado && !rucValido(vm.ruc)) "El RUC tiene 11 dígitos" else null,
                KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
            )
            Campo(
                if (partidas.isEmpty()) "¿Qué necesitas?" else "Comentario (opcional)", vm.nota, { vm.nota = it.take(1000) },
                if (vm.intentado && faltaNota) "Cuéntanos qué necesitas" else null,
                KeyboardOptions(capitalization = KeyboardCapitalization.Sentences), lineas = 4,
            )
            Text(
                "Se abrirá WhatsApp con el mensaje escrito. Podrás revisarlo antes de enviarlo.",
                style = MaterialTheme.typography.bodySmall, color = Colores.TextoSuave,
            )
            Boton(
                "Continuar en WhatsApp",
                {
                    vm.intentado = true
                    if (!faltaNombre && !faltaNota && rucValido(vm.ruc)) {
                        contexto.abrir(enlaceWhatsapp(whatsapp, mensajeCotizacion(vm.nombre.trim(), vm.ruc, vm.nota.trim(), partidas)))
                    }
                },
                Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun Campo(
    etiqueta: String, valor: String, alCambiar: (String) -> Unit, error: String?, teclado: KeyboardOptions, lineas: Int = 1,
) {
    OutlinedTextField(
        valor, alCambiar, Modifier.fillMaxWidth(), label = { Text(etiqueta) }, isError = error != null,
        supportingText = error?.let { { Text(it) } }, keyboardOptions = teclado,
        singleLine = lineas == 1, minLines = lineas, shape = Redondeo,
    )
}
