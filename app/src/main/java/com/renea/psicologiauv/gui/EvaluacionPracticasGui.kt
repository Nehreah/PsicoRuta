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
    detalle: String? = null,
    mostrarEstadoAbierto: Boolean = false,
    contenido: @Composable ColumnScope.() -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    TarjetaTematicaGui(modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 7.dp, vertical = 3.dp)) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                // En anchuras reducidas o con texto ampliado, la cápsula baja a otra fila.
                val estadoEnLinea = maxWidth >= 320.dp && LocalDensity.current.fontScale <= 1.1f
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        .encabezadoDesplegableGui(abierto, onToggle),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (abierto) Icon(icono, null, Modifier.size(18.dp), tint = scheme.primary)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(titulo, style = TipografiaGui.tituloFila, color = scheme.onSurface)
                        subtitulo?.let { Text(it, style = TipografiaGui.secundario, color = scheme.onSurfaceVariant) }
                        if (!estadoEnLinea) EstadoGrupoRuta(cumple, abierto, detalle, mostrarEstadoAbierto)
                    }
                    if (estadoEnLinea) EstadoGrupoRuta(cumple, abierto, detalle, mostrarEstadoAbierto)
                    IconButton(onClick = onInfo, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Filled.Info, contentDescription = "Información sobre $titulo", tint = scheme.onSurface, modifier = Modifier.size(18.dp))
                    }
                    Icon(if (abierto) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = null, tint = scheme.onSurface, modifier = Modifier.size(18.dp))
                }
            }
            ContenidoDesplegableGui(abierto, 2.dp) {
                Spacer(Modifier.height(2.dp))
                contenido()
                Spacer(Modifier.height(2.dp))
            }
        }
    }
}

@Composable
private fun EstadoGrupoRuta(cumple: Boolean, abierto: Boolean, detalle: String?, mostrarEstadoAbierto: Boolean) {
    if (detalle != null) Text(detalle, style = MaterialTheme.typography.labelMedium,
        color = tintaRuta(if (cumple) 0 else 2))
    else if (!abierto || mostrarEstadoAbierto) IndicadorCumplimientoGui(cumple)
}
