package com.renea.psicologiauv.gui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardElevation
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.ui.graphics.luminance
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Shape
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight

internal object EstiloGui {
    val texto15 = 15.sp
    val texto16 = 16.sp
    val texto10 = 10.sp
    val texto11 = 11.sp
    val texto12 = 12.sp
    val texto14 = 14.sp
    val texto20 = 20.sp
    val texto21 = 21.sp
    val texto24 = 24.sp
    val espacio0 = 0.dp
    val espacio1 = 1.dp
    val espacio2 = 2.dp
    val espacio3 = 3.dp
    val espacio4 = 4.dp
    val espacio5 = 5.dp
    val espacio6 = 6.dp
    val espacio7 = 7.dp
    val espacio8 = 8.dp
    val espacio9 = 9.dp
    val espacio10 = 10.dp
    val espacio12 = 12.dp
    val espacio13 = 13.dp
    val espacio14 = 14.dp
    val espacio16 = 16.dp
    val radio10 = RoundedCornerShape(10.dp)
    val radio12 = RoundedCornerShape(12.dp)
    val radio14 = RoundedCornerShape(14.dp)
    val radio15 = RoundedCornerShape(15.dp)
    val radio16 = RoundedCornerShape(16.dp)
    val radio18 = RoundedCornerShape(18.dp)
    val radio20 = RoundedCornerShape(20.dp)
    val radio22 = RoundedCornerShape(22.dp)
    val radio24 = RoundedCornerShape(24.dp)
    val radio25 = RoundedCornerShape(25.dp)
    val radio26 = RoundedCornerShape(26.dp)
    val radio28 = RoundedCornerShape(28.dp)
    @Composable fun elevacion0() = CardDefaults.cardElevation(defaultElevation = 0.dp)
    @Composable fun elevacion1() = CardDefaults.cardElevation(defaultElevation = 1.dp)
    @Composable fun elevacion2() = CardDefaults.cardElevation(defaultElevation = 2.dp)
    @Composable fun elevacion3() = CardDefaults.cardElevation(defaultElevation = 3.dp)
    @Composable fun elevacion4() = CardDefaults.cardElevation(defaultElevation = 4.dp)
    fun borde(color: Color, alpha: Float) = BorderStroke(1.dp, color.copy(alpha = alpha))
}

@Composable
internal fun IconoGui(icono: ImageVector, color: Color, tamano: Dp, tamanoIcono: Dp, forma: Shape = RoundedCornerShape(50)) {
    Surface(shape = forma, color = color.copy(alpha = .12f), modifier = Modifier.size(tamano)) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icono, contentDescription = null, tint = color, modifier = Modifier.size(tamanoIcono))
        }
    }
}

@Composable
internal fun EncabezadoGui(
    titulo: String, subtitulo: String, icono: ImageVector,
    color: Color, colorTitulo: Color, colorSubtitulo: Color,
    estiloTitulo: TextStyle, estiloSubtitulo: TextStyle,
    tamano: Dp, tamanoIcono: Dp, forma: Shape,
    horizontal: Dp, vertical: Dp, separacion: Dp
) {
    Box(Modifier.fillMaxWidth().ondasGui(color)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = horizontal, vertical = vertical),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(separacion)) {
            IconoGui(icono, color, tamano, tamanoIcono, forma)
            Column(Modifier.weight(1f)) {
                Text(titulo, style = estiloTitulo, fontWeight = FontWeight.Bold, color = colorTitulo)
                Text(subtitulo, style = estiloSubtitulo, color = colorSubtitulo)
            }
        }
    }
}

/** Conserva los parámetros de cada tarjeta y su contenido interactivo. */
@Composable
internal fun TarjetaGui(
    modifier: Modifier = Modifier,
    shape: Shape = CardDefaults.shape,
    colors: CardColors = CardDefaults.cardColors(),
    elevation: CardElevation = CardDefaults.cardElevation(),
    border: BorderStroke? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(modifier = modifier, shape = shape, colors = colors,
        elevation = elevation, border = border, content = content)
}

/** Elige el mayor contraste WCAG para fondos opacos. */
internal fun contenidoSobreGui(fondo: Color): Color {
    val l = fondo.luminance()
    return if ((l + .05f) / .05f >= 1.05f / (l + .05f)) Color.Black else Color.White
}
