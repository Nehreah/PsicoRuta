package com.renea.psicologiauv.gui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.ui.theme.TipografiaGui
import com.renea.psicologiauv.ui.theme.TokensVisuales

/** Acordeón del reglamento: el contenido normativo pertenece a su pantalla. */
@Composable
internal fun SeccionTrabajoGrado(
    titulo: String,
    icono: ImageVector,
    inicialmenteAbierta: Boolean = false,
    contenido: @Composable () -> Unit
) {
    var abierta by rememberSaveable(titulo, inicialmenteAbierta) { mutableStateOf(inicialmenteAbierta) }
    val scheme = MaterialTheme.colorScheme
    val inicio = if (abierta) lerp(scheme.surfaceContainerHigh, scheme.primaryContainer, .32f)
        else scheme.surfaceContainerLow
    val fin = if (abierta) lerp(scheme.surfaceContainerLow, scheme.primaryContainer, .16f)
        else scheme.surfaceContainerLow
    TarjetaTematicaGui(
        modifier = Modifier.fillMaxWidth(),
        variante = if (abierta) VarianteTarjetaGui.DESTACADA else VarianteTarjetaGui.PRINCIPAL
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 48.dp)
                .background(Brush.verticalGradient(listOf(inicio, fin)))
                .encabezadoDesplegableGui(abierta) { abierta = !abierta }
                .padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconoTematicoGui(icono, tamano = 28.dp, tamanoIcono = 18.dp)
            Text(titulo, Modifier.weight(1f), style = TipografiaCompacta.tituloModulo, color = scheme.onSurface)
            Icon(if (abierta) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                contentDescription = null, tint = scheme.onSurface, modifier = Modifier.size(18.dp))
        }
        ContenidoDesplegableGui(abierta) {
            HorizontalDivider(color = scheme.outlineVariant)
            Column(Modifier.fillMaxWidth().padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)) {
                contenido()
            }
        }
    }
}

/** Mantiene la acción local de ampliar/contraer sin abrir un destino nuevo. */
@Composable
internal fun BotonAmpliarReglamentoGui(ampliado: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    OutlinedButton(onClick = onClick, shape = TokensVisuales.formaCapsula,
        modifier = Modifier.heightIn(min = 48.dp),
        border = BorderStroke(1.dp, scheme.primary),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = scheme.primaryContainer, contentColor = scheme.onPrimaryContainer)) {
        Text(if (ampliado) "Ver menos" else "Ver más", style = TipografiaGui.accion,
            modifier = Modifier.weight(1f, fill = false))
        Spacer(Modifier.width(8.dp))
        Icon(if (ampliado) Icons.Filled.KeyboardArrowUp else Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null, modifier = Modifier.size(20.dp))
    }
}
