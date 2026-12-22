package com.topepp.app.ui.tema

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Íconos de trazo de la web (cuadrícula 24×24), dibujados a mano para no añadir una librería. */
enum class Icono { INICIO, CATEGORIAS, CARRITO, CONTACTO, BUSCAR, ATRAS, CERRAR, MAS, MENOS, LISTO }

/** Decorativo: la descripción va en el botón que lo contiene. */
@Composable
fun IconoTrazo(icono: Icono, modifier: Modifier = Modifier, tamano: Dp = 24.dp, color: Color = LocalContentColor.current) {
    Canvas(modifier.size(tamano)) {
        val u = size.width / 24f
        val trazo = Stroke(width = 2 * u, cap = StrokeCap.Round)
        fun p(x: Float, y: Float) = Offset(x * u, y * u)
        fun lineas(vararg puntos: Pair<Float, Float>) = puntos.toList().zipWithNext { (x1, y1), (x2, y2) ->
            drawLine(color, p(x1, y1), p(x2, y2), 2 * u, StrokeCap.Round)
        }
        fun circulo(cx: Float, cy: Float, r: Float) = drawCircle(color, r * u, p(cx, cy), style = trazo)
        when (icono) {
            Icono.INICIO -> {
                lineas(3f to 11f, 12f to 4f, 21f to 11f)
                lineas(5.5f to 10f, 5.5f to 20f, 18.5f to 20f, 18.5f to 10f)
            }
            Icono.CATEGORIAS -> for ((x, y) in listOf(4f to 4f, 14f to 4f, 4f to 14f, 14f to 14f)) {
                drawRoundRect(color, p(x, y), Size(6 * u, 6 * u), CornerRadius(u), style = trazo)
            }
            Icono.CARRITO -> {
                lineas(2f to 3f, 5f to 3f, 7.5f to 15f, 18.5f to 15f, 21f to 7f, 6f to 7f)
                circulo(9f, 20f, 1.5f); circulo(17f, 20f, 1.5f)
            }
            Icono.CONTACTO -> {
                drawRoundRect(color, p(3f, 4f), Size(18 * u, 13 * u), CornerRadius(3 * u), style = trazo)
                lineas(8f to 17f, 8f to 21f, 13f to 17f)
                lineas(8f to 9f, 16f to 9f); lineas(8f to 12.5f, 13f to 12.5f)
            }
            Icono.BUSCAR -> { circulo(11f, 11f, 7f); lineas(16.5f to 16.5f, 21.5f to 21.5f) }
            Icono.ATRAS -> { lineas(20f to 12f, 4f to 12f); lineas(11f to 5f, 4f to 12f, 11f to 19f) }
            Icono.CERRAR -> { lineas(6f to 6f, 18f to 18f); lineas(18f to 6f, 6f to 18f) }
            Icono.MAS -> { lineas(12f to 5f, 12f to 19f); lineas(5f to 12f, 19f to 12f) }
            Icono.MENOS -> lineas(5f to 12f, 19f to 12f)
            Icono.LISTO -> lineas(4f to 12.5f, 9.5f to 18f, 20f to 6.5f)
        }
    }
}
