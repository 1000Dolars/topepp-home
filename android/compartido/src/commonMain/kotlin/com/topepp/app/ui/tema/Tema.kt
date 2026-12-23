package com.topepp.app.ui.tema

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.topepp.app.recursos.Res
import com.topepp.app.recursos.lato_black
import com.topepp.app.recursos.lato_bold
import com.topepp.app.recursos.lato_regular
import org.jetbrains.compose.resources.Font

/** Paleta de scripts/v2/tp.css. Sobre naranja el texto va en azul marino (5,09:1); en blanco daría 3,12:1. */
object Colores {
    val Naranja = Color(0xFFFF5A21)
    val NaranjaTexto = Color(0xFFC2410C)
    val NaranjaSuave = Color(0xFFFFF1EB)
    val Azul = Color(0xFF00399B)
    val Marino = Color(0xFF001F54)
    val Texto = Color(0xFF1F2937)
    val TextoSuave = Color(0xFF4B5563)
    val Linea = Color(0xFFD5DBE5)
    val FondoSuave = Color(0xFFF4F7FC)
    val Blanco = Color.White
}

@Composable
fun TemaTopEpp(contenido: @Composable () -> Unit) {
    val lato = FontFamily(
        Font(Res.font.lato_regular, FontWeight.Normal),
        Font(Res.font.lato_bold, FontWeight.Bold),
        Font(Res.font.lato_black, FontWeight.Black),
    )
    fun estilo(tamano: Int, alto: Int, peso: FontWeight = FontWeight.Normal) =
        TextStyle(fontFamily = lato, fontWeight = peso, fontSize = tamano.sp, lineHeight = alto.sp)

    MaterialTheme(
        // Claro fijo: el rediseño no tiene versión oscura.
        colorScheme = lightColorScheme(
            primary = Colores.Azul,
            onPrimary = Colores.Blanco,
            primaryContainer = Colores.Azul,
            onPrimaryContainer = Colores.Blanco,
            secondary = Colores.Marino,
            // Opciones y filtros elegidos: azul sólido, como en la web.
            secondaryContainer = Colores.Azul,
            onSecondaryContainer = Colores.Blanco,
            background = Colores.Blanco,
            onBackground = Colores.Texto,
            surface = Colores.Blanco,
            onSurface = Colores.Texto,
            onSurfaceVariant = Colores.TextoSuave,
            surfaceContainer = Colores.Blanco,
            surfaceContainerLow = Colores.Blanco,
            surfaceContainerHigh = Colores.Blanco,
            outline = Colores.TextoSuave,
            outlineVariant = Colores.Linea,
        ),
        typography = Typography(
            headlineLarge = estilo(32, 36, FontWeight.Black),
            headlineMedium = estilo(26, 31, FontWeight.Black),
            titleLarge = estilo(21, 26, FontWeight.Black),
            titleMedium = estilo(17, 22, FontWeight.Bold),
            titleSmall = estilo(15, 20, FontWeight.Bold),
            bodyLarge = estilo(16, 24),
            bodyMedium = estilo(15, 21),
            bodySmall = estilo(14, 19),
            labelLarge = estilo(16, 20, FontWeight.Bold),
            labelMedium = estilo(13, 17, FontWeight.Bold),
            labelSmall = estilo(12, 16, FontWeight.Bold),
        ),
        content = contenido,
    )
}
