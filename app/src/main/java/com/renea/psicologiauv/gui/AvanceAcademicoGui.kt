@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.renea.psicologiauv.gui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renea.psicologiauv.ui.theme.TipografiaGui

/** Comparte los datos reales y la geometría de los indicadores de Inicio. */
@Composable
internal fun ResumenAvanceGui(progreso: Float, animado: Float, creditos: Int, total: Int) {
    val scheme = MaterialTheme.colorScheme
    val fraccion = fraccionVisual(progreso / 100f)
    TarjetaTematicaGui(Modifier.fillMaxWidth(), VarianteTarjetaGui.DESTACADA) {
        BoxWithConstraints(Modifier.fillMaxWidth().padding(8.dp)) {
            val apilado = maxWidth < 280.dp || LocalDensity.current.fontScale > 1.3f
            val anillo: @Composable (Modifier) -> Unit = { m ->
                Box(m.aspectRatio(1f), contentAlignment = Alignment.Center) {
                    ArcoProgresoGui(animado, Modifier.fillMaxSize(), grosor = 8.dp, progresoSemantico = fraccion)
                    Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${progreso.toInt().coerceIn(0, 100)}%", style = TipografiaCompacta.cifraHero,
                            color = scheme.onSurface)
                        Text("Avance de carrera", style = TipografiaGui.secundario,
                            color = scheme.onSurfaceVariant, textAlign = TextAlign.Center)
                    }
                }
            }
            val resumen: @Composable (Modifier) -> Unit = { m ->
                Column(m, verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconoTematicoGui(IconosAcademicosGui.Layers, tamano = 26.dp, tamanoIcono = 16.dp)
                        Text("Créditos de carrera", Modifier.weight(1f), style = TipografiaGui.tituloFila)
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("$creditos", style = TipografiaCompacta.cifraHero, color = scheme.onSurface)
                        Text("/ $total cr.", style = TipografiaGui.tituloFila, color = scheme.primary,
                            modifier = Modifier.padding(top = 8.dp))
                    }
                    Text("${(total - creditos).coerceAtLeast(0)} créditos restantes", style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
                }
            }
            if (apilado) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    anillo(Modifier.widthIn(max = if (LocalDensity.current.fontScale > 1.3f) 180.dp else 120.dp).fillMaxWidth())
                    HorizontalDivider(color = scheme.outlineVariant)
                    resumen(Modifier.fillMaxWidth())
                }
            } else {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.weight(.85f), contentAlignment = Alignment.Center) {
                        anillo(Modifier.widthIn(max = 116.dp).fillMaxWidth())
                    }
                    Box(Modifier.width(1.dp).height(72.dp).background(scheme.outlineVariant))
                    resumen(Modifier.weight(1.4f))
                }
            }
        }
    }
}

@Composable
internal fun SemestresAvanceGui(completados: Set<Int>, semestreActual: Int,
    seleccionado: Int?, verde: Color, rojo: Color, enCurso: Color,
    semestres: List<Int> = (1..10).toList(), onSeleccion: (Int) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    // La referencia exige diez indicadores en una sola fila, también en teléfonos.
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
    semestres.chunked(10).forEach { bloque ->
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        bloque.forEach { semestre ->
            val estado = when {
                semestre in completados -> "Completado"
                semestre == semestreActual -> "En curso"
                else -> "Pendiente"
            }
            val fondo = when (estado) {
                "Completado" -> verde
                "En curso" -> enCurso
                else -> rojo
            }
            val activo = semestre == seleccionado
            val forma = RoundedCornerShape(7.dp)
            Surface(
                modifier = Modifier.weight(1f).heightIn(min = 36.dp)
                    .semantics { stateDescription = estado + if (activo) ", seleccionado" else "" }
                    .clip(forma)
                    .clickable(role = Role.Button, onClickLabel = "Ver semestre $semestre") {
                        onSeleccion(semestre)
                    },
                shape = forma,
                color = fondo,
                contentColor = contenidoSobreGui(fondo),
                border = if (activo) BorderStroke(2.dp, scheme.primary) else null
            ) {
                BoxWithConstraints(contentAlignment = Alignment.Center) {
                    // Ajustar únicamente los números si el ancho y la escala de texto lo exigen.
                    val escala = LocalDensity.current.fontScale.coerceAtLeast(1f)
                    val tamano = minOf(12f, maxWidth.value / (1.35f * escala))
                    Text(
                        semestre.toString(),
                        style = TipografiaGui.estado.copy(fontSize = tamano.sp, lineHeight = (tamano * 1.33f).sp),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }
        repeat(10 - bloque.size) { Spacer(Modifier.weight(1f)) }
    }
    }
    }
}

@Composable
internal fun LeyendaAvanceGui(etiqueta: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        Box(Modifier.size(7.dp).background(color, RoundedCornerShape(50)))
        Text(etiqueta, style = TipografiaGui.etiqueta, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
