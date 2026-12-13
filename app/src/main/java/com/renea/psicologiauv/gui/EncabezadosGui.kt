package com.renea.psicologiauv.gui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.ui.theme.LocalTemaLinea
import com.renea.psicologiauv.ui.theme.TipografiaGui
import com.renea.psicologiauv.ui.theme.TokensVisuales

/** Insignia decorativa. No usar para comunicar aprobación, errores ni acciones táctiles. */
@Composable
internal fun IconoTematicoGui(
    icono: ImageVector,
    modifier: Modifier = Modifier,
    tamano: Dp = TokensVisuales.iconoEncabezado,
    tamanoIcono: Dp = TokensVisuales.iconoPrincipal
) {
    val colores = coloresIconoActual()
    Box(
        modifier = modifier.size(tamano).clip(TokensVisuales.formaIcono)
            .background(Brush.linearGradient(listOf(colores.inicio, colores.fin))),
        contentAlignment = Alignment.Center
    ) {
        Icon(icono, contentDescription = null, tint = colores.contenido,
            modifier = Modifier.size(tamanoIcono))
    }
}

@Composable
private fun coloresIconoActual() =
    com.renea.psicologiauv.ui.theme.coloresIconoTematico(LocalTemaLinea.current.tipo)

/** Encabezado común: deja que el texto se ajuste al ancho y a la escala del sistema. */
@Composable
internal fun EncabezadoGui(
    titulo: String,
    subtitulo: String,
    icono: ImageVector,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Box(modifier.fillMaxWidth().ondasGui(scheme.primary)) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconoTematicoGui(icono, tamano = 34.dp, tamanoIcono = 20.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(TokensVisuales.separacionMinima)) {
                Text(titulo, style = TipografiaCompacta.tituloPantalla, color = scheme.onBackground,
                    modifier = Modifier.semantics { heading() })
                if (subtitulo.isNotBlank()) {
                    Text(subtitulo, style = TipografiaCompacta.subtituloPantalla, color = scheme.onSurfaceVariant)
                }
            }
        }
    }
}
