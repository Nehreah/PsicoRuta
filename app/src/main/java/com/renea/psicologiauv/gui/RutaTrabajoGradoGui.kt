package com.renea.psicologiauv.gui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.ui.theme.TipografiaGui

/** Un hito con contenido independiente y una línea continua entre sus vecinos. */
@Composable
internal fun HitoTrabajoGradoGui(
    periodo: String,
    titulo: String,
    descripcion: String,
    esPrimero: Boolean,
    esUltimo: Boolean,
    modifier: Modifier = Modifier,
    detalles: List<Pair<String, String>> = emptyList(),
    actual: Boolean = false
) {
    val scheme = MaterialTheme.colorScheme
    var abierto by rememberSaveable(periodo) { mutableStateOf(false) }
    // Dibujar sobre la altura real evita cortes en la conexión al animar o ampliar texto.
    Box(
        modifier.fillMaxWidth().drawBehind {
            val x = if (layoutDirection == LayoutDirection.Ltr) 11.dp.toPx() else size.width - 11.dp.toPx()
            val y = 24.dp.toPx().coerceAtMost(size.height / 2f)
            val nodo = Offset(x, y)
            val colorLinea = lerp(scheme.outlineVariant, scheme.primary, .65f)
            if (!esPrimero) drawLine(colorLinea, Offset(x, 0f), nodo, 2.dp.toPx())
            if (!esUltimo) drawLine(colorLinea, nodo, Offset(x, size.height), 2.dp.toPx())
            drawCircle(scheme.primary.copy(alpha = .15f), 9.dp.toPx(), nodo)
            drawCircle(scheme.primary.copy(alpha = .85f), 6.5.dp.toPx(), nodo)
            drawCircle(lerp(scheme.primary, scheme.onSurface, .85f), 4.dp.toPx(), nodo)
        }.padding(start = 26.dp, bottom = if (esUltimo) 0.dp else 6.dp)
    ) {
        TarjetaTematicaGui(Modifier.fillMaxWidth(), if (actual) VarianteTarjetaGui.DESTACADA else VarianteTarjetaGui.PRINCIPAL) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val enLinea = !actual && maxWidth >= 460.dp && LocalDensity.current.fontScale <= 1.2f
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        .encabezadoDesplegableGui(abierto) { abierto = !abierto }
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (enLinea) {
                        InsigniaSemestreTG(if (actual) "$periodo · Actual" else periodo)
                        Text(titulo, Modifier.weight(1f), style = TipografiaGui.tituloFila, color = scheme.onSurface)
                    } else {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            InsigniaSemestreTG(if (actual) "$periodo · Actual" else periodo)
                            Text(titulo, style = TipografiaGui.tituloFila, color = scheme.onSurface)
                        }
                    }
                    Icon(if (abierto) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = null, tint = scheme.primary, modifier = Modifier.size(18.dp))
                }
            }
            ContenidoDesplegableGui(abierto) {
                Column(
                    Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(descripcion, style = TipografiaGui.cuerpo, color = scheme.onSurface)
                    detalles.sortedBy { !it.first.startsWith("Entregable") }.forEach { (etiqueta, contenido) ->
                        when {
                            etiqueta.startsWith("Entregable") -> Surface(
                                shape = EstiloGui.radio12, color = scheme.tertiaryContainer,
                                contentColor = scheme.onTertiaryContainer
                            ) {
                                Column(Modifier.fillMaxWidth().padding(12.dp)) {
                                    Text(etiqueta, style = TipografiaGui.tituloFila)
                                    Text(contenido, style = TipografiaGui.cuerpo)
                                }
                            }
                            etiqueta == "Evaluación" || etiqueta == "Referencia" ->
                                SeccionTrabajoGrado(etiqueta, IconosAcademicosGui.Description) {
                                    Text(contenido, style = TipografiaGui.cuerpo)
                                }
                            else -> Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(etiqueta, style = TipografiaGui.tituloFila, color = scheme.primary)
                                Text(contenido, style = TipografiaGui.cuerpo, color = scheme.onSurface)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InsigniaSemestreTG(periodo: String) {
    val scheme = MaterialTheme.colorScheme
    Surface(shape = CircleShape, color = scheme.primaryContainer,
        contentColor = scheme.onPrimaryContainer,
        border = BorderStroke(0.8.dp, scheme.outlineVariant)) {
        Text(periodo.replace("Semestre", "Sem."), Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            style = TipografiaGui.estado)
    }
}
