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
import com.renea.psicologiauv.ui.theme.TipografiaGui

/** Comparte los datos reales y la geometría de los indicadores de Inicio. */
@Composable
internal fun ResumenAvanceGui(progreso: Float, animado: Float, creditos: Int, total: Int) {
    val scheme = MaterialTheme.colorScheme
    val fraccion = fraccionVisual(progreso / 100f)
    TarjetaTematicaGui(Modifier.fillMaxWidth()) {
        BoxWithConstraints(Modifier.fillMaxWidth().padding(12.dp)) {
            val apilado = maxWidth < 280.dp || LocalDensity.current.fontScale > 1.3f
            val anillo: @Composable (Modifier) -> Unit = { m ->
                Box(m.aspectRatio(1f), contentAlignment = Alignment.Center) {
                    ArcoProgresoGui(animado, Modifier.fillMaxSize(), grosor = 10.dp, progresoSemantico = fraccion)
                    Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${progreso.toInt().coerceIn(0, 100)}%", style = TipografiaGui.cifraDestacada,
                            color = scheme.onSurface)
                        Text("Avance de carrera", style = TipografiaGui.secundario,
                            color = scheme.onSurfaceVariant, textAlign = TextAlign.Center)
                    }
                }
            }
            val resumen: @Composable (Modifier) -> Unit = { m ->
                Column(m, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconoTematicoGui(IconosAcademicosGui.Layers, tamano = 30.dp, tamanoIcono = 19.dp)
                        Text("Créditos de carrera", Modifier.weight(1f), style = TipografiaGui.tituloFila)
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("$creditos", style = TipografiaGui.cifraDestacada, color = scheme.onSurface)
                        Text("/ $total cr.", style = TipografiaGui.tituloFila, color = scheme.primary,
                            modifier = Modifier.padding(top = 8.dp))
                    }
                    BarraProgresoGui(animado, grosor = 10.dp, progresoSemantico = fraccion)
                }
            }
            if (apilado) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    anillo(Modifier.widthIn(max = 180.dp).fillMaxWidth())
                    HorizontalDivider(color = scheme.outlineVariant)
                    resumen(Modifier.fillMaxWidth())
                }
            } else {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    anillo(Modifier.weight(.85f))
                    Box(Modifier.width(1.dp).height(100.dp).background(scheme.outlineVariant))
                    resumen(Modifier.weight(1.4f))
                }
            }
        }
    }
}

@Composable
internal fun SemestresAvanceGui(completados: Set<Int>, semestreActual: Int,
    seleccionado: Int?, verde: Color, rojo: Color, enCurso: Color, onSeleccion: (Int) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        // Diez columnas solo cuando cada destino dispone de al menos 48 dp.
        val escala = LocalDensity.current.fontScale
        val porFila = when {
            maxWidth >= 516.dp && escala <= 1.2f -> 10
            maxWidth >= 256.dp && escala <= 1.5f -> 5
            maxWidth >= 100.dp -> 2
            else -> 1
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            (1..10).chunked(porFila).forEach { fila ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    fila.forEach { semestre ->
                        val estado = when { semestre in completados -> "Completado"; semestre == semestreActual -> "En curso"; else -> "Pendiente" }
                        val fondo = when (estado) { "Completado" -> verde; "En curso" -> enCurso; else -> rojo }
                        val activo = semestre == seleccionado
                        val forma = RoundedCornerShape(7.dp)
                        Surface(Modifier.weight(1f).heightIn(min = 48.dp)
                            .semantics { stateDescription = estado + if (activo) ", seleccionado" else "" }
                            .clip(forma).clickable(role = Role.Button, onClickLabel = "Ver semestre $semestre") { onSeleccion(semestre) },
                            shape = forma, color = fondo, contentColor = contenidoSobreGui(fondo),
                            border = if (activo) BorderStroke(2.dp, scheme.primary) else null) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(semestre.toString(), style = TipografiaGui.estado,
                                    fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 4.dp))
                            }
                        }
                    }
                }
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
