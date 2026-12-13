package com.renea.psicologiauv.gui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.ui.theme.TipografiaGui

/** El encabezado no calcula requisitos: recibe el resultado del modelo académico. */
@Composable
internal fun ModuloEvaluacionPracticasGui(
    titulo: String,
    icono: ImageVector,
    cumple: Boolean,
    abierto: Boolean,
    onToggle: () -> Unit,
    onInfo: () -> Unit,
    modifier: Modifier = Modifier,
    subtitulo: String? = null,
    contenido: @Composable ColumnScope.() -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    TarjetaTematicaGui(modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp)) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                // En anchuras reducidas o con texto ampliado, la cápsula baja a otra fila.
                val estadoEnLinea = maxWidth >= 320.dp && LocalDensity.current.fontScale <= 1.1f
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        .encabezadoDesplegableGui(abierto, onToggle),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconoTematicoGui(icono, tamano = 34.dp, tamanoIcono = 21.dp)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(titulo, style = TipografiaGui.tituloFila, color = scheme.onSurface)
                        subtitulo?.let { Text(it, style = TipografiaGui.secundario, color = scheme.onSurfaceVariant) }
                        if (!abierto && !estadoEnLinea) IndicadorCumplimientoGui(cumple)
                    }
                    if (!abierto && estadoEnLinea) IndicadorCumplimientoGui(cumple)
                    IconButton(onClick = onInfo, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Filled.Info, contentDescription = "Información sobre $titulo", tint = scheme.onSurface, modifier = Modifier.size(21.dp))
                    }
                    Icon(if (abierto) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = null, tint = scheme.onSurface, modifier = Modifier.size(21.dp))
                }
            }
            ContenidoDesplegableGui(abierto, 8.dp) {
                Spacer(Modifier.height(2.dp))
                contenido()
                Spacer(Modifier.height(2.dp))
            }
        }
    }
}
