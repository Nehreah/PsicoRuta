package com.renea.psicologiauv.gui

import com.renea.psicologiauv.ui.theme.EscalaTipografica
import com.renea.psicologiauv.ui.theme.EscalaVisual
import com.renea.psicologiauv.ui.theme.TokensVisuales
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
import androidx.compose.ui.graphics.Shape

/** API histórica: las medidas físicas proceden de la escala visual común. */
internal object EstiloGui {
    val texto15 = EscalaTipografica.sp15
    val texto16 = EscalaTipografica.sp16
    val texto10 = EscalaTipografica.sp10
    val texto11 = EscalaTipografica.sp11
    val texto12 = EscalaTipografica.sp12
    val texto14 = EscalaTipografica.sp14
    val texto20 = EscalaTipografica.sp20
    val texto21 = EscalaTipografica.sp21
    val texto24 = EscalaTipografica.sp24
    val espacio0 = EscalaVisual.dp0
    val espacio1 = EscalaVisual.dp1
    val espacio2 = EscalaVisual.dp2
    val espacio3 = EscalaVisual.dp3
    val espacio4 = EscalaVisual.dp4
    val espacio5 = EscalaVisual.dp5
    val espacio6 = EscalaVisual.dp6
    val espacio7 = EscalaVisual.dp7
    val espacio8 = EscalaVisual.dp8
    val espacio9 = EscalaVisual.dp9
    val espacio10 = EscalaVisual.dp10
    val espacio12 = EscalaVisual.dp12
    val espacio13 = EscalaVisual.dp13
    val espacio14 = EscalaVisual.dp14
    val espacio16 = EscalaVisual.dp16
    val radio10 = RoundedCornerShape(EscalaVisual.dp10)
    val radio12 = RoundedCornerShape(EscalaVisual.dp12)
    val radio14 = RoundedCornerShape(EscalaVisual.dp14)
    val radio15 = RoundedCornerShape(EscalaVisual.dp15)
    val radio16 = RoundedCornerShape(EscalaVisual.dp16)
    val radio18 = RoundedCornerShape(EscalaVisual.dp18)
    val radio20 = RoundedCornerShape(EscalaVisual.dp20)
    val radio22 = RoundedCornerShape(EscalaVisual.dp22)
    val radio24 = RoundedCornerShape(EscalaVisual.dp24)
    val radio25 = RoundedCornerShape(EscalaVisual.dp25)
    val radio26 = RoundedCornerShape(EscalaVisual.dp26)
    val radio28 = RoundedCornerShape(EscalaVisual.dp28)
    @Composable fun elevacion0() = CardDefaults.cardElevation(defaultElevation = EscalaVisual.dp0)
    @Composable fun elevacion1() = CardDefaults.cardElevation(defaultElevation = EscalaVisual.dp1)
    @Composable fun elevacion2() = CardDefaults.cardElevation(defaultElevation = EscalaVisual.dp2)
    @Composable fun elevacion3() = CardDefaults.cardElevation(defaultElevation = EscalaVisual.dp3)
    @Composable fun elevacion4() = CardDefaults.cardElevation(defaultElevation = EscalaVisual.dp4)
    fun borde(color: Color, alpha: Float) = BorderStroke(TokensVisuales.bordeNormal, color.copy(alpha = alpha))
}

@Composable
internal fun IconoGui(icono: ImageVector, color: Color, tamano: Dp, tamanoIcono: Dp, forma: Shape = RoundedCornerShape(50)) {
    Surface(shape = forma, color = color.copy(alpha = .12f), modifier = Modifier.size(tamano)) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icono, contentDescription = null, tint = color, modifier = Modifier.size(tamanoIcono))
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
