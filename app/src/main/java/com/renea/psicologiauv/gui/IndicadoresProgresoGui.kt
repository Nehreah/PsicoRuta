package com.renea.psicologiauv.gui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.diseno.PaletaClinica
import com.renea.psicologiauv.diseno.PaletaEducativa
import com.renea.psicologiauv.diseno.PaletaInstitucional
import com.renea.psicologiauv.diseno.PaletaNeuroclinica
import com.renea.psicologiauv.diseno.PaletaOrganizacional
import com.renea.psicologiauv.diseno.PaletaSocial
import com.renea.psicologiauv.ui.theme.*

internal data class ColoresProgresoGui(val inicio: Color, val fin: Color, val pista: Color)

/** Los colores claros mantienen un acento oscuro; los estados semánticos no se tiñen. */
internal fun coloresProgresoGui(tipo: TipoLinea, oscuro: Boolean, scheme: ColorScheme, color: Color = scheme.primary): ColoresProgresoGui {
    val (inicio, fin) = if (color != scheme.primary) color to color
    else if (!oscuro) lerp(color, scheme.onSurface, .12f) to color
    else when (tipo) {
        TipoLinea.ORGANIZACIONAL -> PaletaOrganizacional.progresoInicio to PaletaOrganizacional.progresoFin
        TipoLinea.CLINICA -> PaletaClinica.progresoInicio to PaletaClinica.progresoFin
        TipoLinea.SOCIAL -> PaletaSocial.progresoInicio to PaletaSocial.progresoFin
        TipoLinea.EDUCATIVA -> PaletaEducativa.progresoInicio to PaletaEducativa.progresoFin
        TipoLinea.NEUROCLINICA -> PaletaNeuroclinica.progresoInicio to PaletaNeuroclinica.progresoFin
        TipoLinea.NINGUNA -> PaletaInstitucional.progresoInicio to PaletaInstitucional.progresoFin
    }
    val pista = lerp(scheme.surfaceContainerHighest, scheme.onSurface, if (oscuro) .10f else .05f)
    // Mantener el color semántico explícito; ajustar solamente los extremos temáticos.
    if (color != scheme.primary) return ColoresProgresoGui(inicio, fin, pista)
    fun contrastado(tinta: Color): Color {
        val lPista = pista.luminance()
        for (paso in 0..10) {
            val candidato = lerp(tinta, scheme.onSurface, paso / 10f)
            val l = candidato.luminance()
            if ((maxOf(l, lPista) + .05f) / (minOf(l, lPista) + .05f) >= 3f) return candidato
        }
        return scheme.onSurface
    }
    return ColoresProgresoGui(contrastado(inicio), contrastado(fin), pista)
}

@Composable
private fun coloresActivos(color: Color): ColoresProgresoGui = coloresProgresoGui(
    LocalTemaLinea.current.tipo, LocalControlTema.current.oscuro, MaterialTheme.colorScheme, color
)

/** Barra continua o segmento independiente. Los modificadores de interacción son del llamador. */
@Composable
internal fun BarraProgresoGui(
    progreso: Float,
    modifier: Modifier = Modifier,
    grosor: Dp = TokensVisuales.grosorProgreso,
    color: Color = MaterialTheme.colorScheme.primary,
    progresoSemantico: Float = progreso
) {
    val valor = fraccionVisual(progreso)
    val colores = coloresActivos(color)
    Canvas(modifier.fillMaxWidth().height(grosor).semantics {
        progressBarRangeInfo = ProgressBarRangeInfo(fraccionVisual(progresoSemantico), 0f..1f)
    }) {
        val radio = size.height / 2f
        drawRoundRect(colores.pista, cornerRadius = CornerRadius(radio, radio))
        if (valor > 0f) {
            val ancho = size.width * valor
            val radioRelleno = minOf(radio, ancho / 2f)
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(colores.fin, colores.inicio), startY = 0f, endY = size.height),
                size = Size(ancho, size.height),
                cornerRadius = CornerRadius(radioRelleno, radioRelleno)
            )
        }
    }
}

@Composable
internal fun SegmentoProgresoGui(progreso: Float, modifier: Modifier = Modifier) {
    BarraProgresoGui(progreso, modifier, TokensVisuales.grosorProgresoDestacado)
}

/** Usa una única geometría para círculos y semicírculos; no dibuja un punto en 0 %. */
@Composable
internal fun ArcoProgresoGui(
    progreso: Float,
    modifier: Modifier = Modifier,
    grosor: Dp = TokensVisuales.grosorProgresoDestacado,
    semicirculo: Boolean = false,
    color: Color = MaterialTheme.colorScheme.primary,
    progresoSemantico: Float = progreso
) {
    val valor = fraccionVisual(progreso)
    val colores = coloresActivos(color)
    Canvas(modifier.semantics {
        progressBarRangeInfo = ProgressBarRangeInfo(fraccionVisual(progresoSemantico), 0f..1f)
    }) {
        val trazo = grosor.toPx()
        val g = geometriaArcoVisual(size.width, size.height, trazo, semicirculo) ?: return@Canvas
        val origen = Offset(g.izquierda, g.arriba)
        val dimensiones = Size(g.diametro, g.diametro)
        val inicio = if (semicirculo) 180f else -90f
        val barrido = if (semicirculo) 180f else 360f
        val estilo = Stroke(width = trazo, cap = StrokeCap.Round)
        drawArc(colores.pista, inicio, barrido, false, origen, dimensiones, style = estilo)
        if (valor > 0f) {
            drawArc(
                brush = Brush.linearGradient(listOf(colores.fin, colores.inicio), origen, origen + Offset(g.diametro, g.diametro)),
                startAngle = inicio, sweepAngle = barrido * valor, useCenter = false,
                topLeft = origen, size = dimensiones, style = estilo
            )
        }
    }
}

/** Etiqueta semántica independiente del tema profesional (texto e icono, no solo color). */
@Composable
internal fun IndicadorCumplimientoGui(cumple: Boolean, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val oscuro = scheme.surface.luminance() < .5f
    val fondo = if (cumple) {
        if (oscuro) Color(0xFF173D29) else Color(0xFFDCEFE2)
    } else scheme.errorContainer
    val tinta = if (cumple) {
        if (oscuro) Color(0xFF9DE5B4) else Color(0xFF146C36)
    } else scheme.onErrorContainer
    Surface(modifier = modifier, shape = TokensVisuales.formaCapsula, color = fondo) {
        Row(Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            Icon(if (cumple) Icons.Filled.CheckCircle else Icons.Filled.Close,
                contentDescription = null, tint = tinta, modifier = Modifier.size(13.dp))
            Text(if (cumple) "Cumple" else "No cumple", color = tinta,
                style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
        }
    }
}
