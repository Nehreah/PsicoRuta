package com.renea.psicologiauv.gui

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.*
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.R

internal enum class ArteRuta { PRACTICAS, GRADO, CALENDARIO, GUIA, APOYO, MAPA }

@Composable
internal fun IlustracionRuta(arte: ArteRuta, modifier: Modifier = Modifier) {
    val atlas = ImageBitmap.imageResource(R.drawable.ruta_ilustraciones)
    Canvas(modifier) {
        val w = atlas.width / 3
        val h = atlas.height / 2
        val lado = size.minDimension.toInt()
        drawImage(atlas, srcOffset = IntOffset(arte.ordinal % 3 * w, arte.ordinal / 3 * h),
            srcSize = IntSize(w, h), dstSize = IntSize(lado, lado))
    }
}

@Composable
internal fun TituloRuta(titulo: String, descripcion: String? = null) {
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(titulo, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        descripcion?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

@Composable
internal fun tintaRuta(indice: Int): Color {
    return if (MaterialTheme.colorScheme.surface.luminance() < .45f)
        listOf(Color(0xFF79ECC0),Color(0xFFD3B1FF),Color(0xFFFFCB72),Color(0xFF91CBFF))[indice % 4]
    else listOf(Color(0xFF00684C),Color(0xFF67349B),Color(0xFF884900),Color(0xFF165694))[indice % 4]
}

@Composable
internal fun SelloRuta(icono: ImageVector, color: Color) {
    Box(Modifier.size(40.dp).background(color.copy(alpha = .14f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center) { Icon(icono, null, tint = color, modifier = Modifier.size(24.dp)) }
}

@Composable
internal fun FondoRuta(apoyo: Boolean = false, contenido: @Composable ColumnScope.() -> Unit) {
    val s = MaterialTheme.colorScheme
    val base = if (apoyo) lerp(s.primary, tintaRuta(0), .7f) else s.primary
    val profundo = lerp(s.surface, s.primaryContainer, .55f)
    val inicio = lerp(profundo, base, if (s.surface.luminance() < .45f) .16f else .09f)
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = s.surface, contentColor = s.onSurface) {
        Column(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(inicio, profundo, s.surfaceContainerLow)))
            .drawWithCache {
                val curvas = List(14) { paso ->
                    val x = size.width * (.61f + .036f * paso)
                    val h = size.height
                    Path().apply {
                        moveTo(x + h*.24f, -h*.1f)
                        cubicTo(x-h*.21f,h*.28f,x+h*.39f,h*.49f,x,h*.75f)
                        cubicTo(x-h*.12f,h*.84f,x-h*.22f,h*.86f,x-h*.14f,h*1.1f)
                    }
                }
                onDrawBehind { curvas.forEach { drawPath(it,base.copy(alpha=.15f),style=Stroke(.75.dp.toPx())) } }
            }, content = contenido)
    }
}

@Composable
internal fun ResumenRuta(arte: ArteRuta, titulo: String, texto: String, etiqueta: String? = null,
    accion: (@Composable () -> Unit)? = null) {
    val s = MaterialTheme.colorScheme
    FondoRuta(arte == ArteRuta.APOYO) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    etiqueta?.let { Text(it, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold,
                        color = tintaRuta(if (it == "COMPLETO") 0 else 2), letterSpacing = 1.sp) }
                    Text(titulo, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                        color = if (arte == ArteRuta.APOYO) tintaRuta(0) else s.onSurface)
                    Text(texto, style = MaterialTheme.typography.bodyMedium)
                }
                IlustracionRuta(arte, Modifier.fillMaxWidth(.31f).aspectRatio(1f))
            }
            accion?.invoke()
        }
    }
}
