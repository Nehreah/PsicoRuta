package com.renea.psicologiauv.gui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.ui.theme.AprobadoColor
import com.renea.psicologiauv.ui.theme.TipografiaGui
import com.renea.psicologiauv.ui.theme.TokensVisuales

internal fun iconoLineaInformativa(linea: LineaInformativaPracticas): ImageVector = when (linea) {
    LineaInformativaPracticas.SOCIAL -> IconosAcademicosGui.Groups
    LineaInformativaPracticas.ORGANIZACIONAL -> IconosAcademicosGui.CorporateFare
    LineaInformativaPracticas.EDUCATIVA -> IconosAcademicosGui.School
    LineaInformativaPracticas.CLINICA_NEUROPSICOLOGIA -> IconosAcademicosGui.Psychology
}

@Composable
internal fun PresentacionPracticasIntroGui(modifier: Modifier = Modifier) {
    val colores = MaterialTheme.colorScheme
    TarjetaTematicaGui(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(TokensVisuales.rellenoTarjetaCompacta),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconoTematicoGui(IconosAcademicosGui.School, tamano = 34.dp, tamanoIcono = 20.dp)
            SeparadorVerticalIntroGui(colores.outlineVariant)
            Text(
                "Las prácticas profesionales son el espacio en el que integras los conocimientos, habilidades y competencias desarrolladas bajo la supervisión profesional.",
                modifier = Modifier.weight(1f), style = TipografiaGui.cuerpo, color = colores.onSurface
            )
        }
    }
}

/** El callback abre una pantalla informativa sin alterar la selección profesional. */
@Composable
internal fun SelectorLineasPracticasIntroGui(
    onLineaSeleccionada: ((LineaInformativaPracticas) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colores = MaterialTheme.colorScheme
    TarjetaTematicaGui(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(
                colores.primaryContainer,
                lerp(colores.primaryContainer, colores.surfaceContainerHigh, .35f)
            ))).padding(TokensVisuales.rellenoTarjetaCompacta),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(IconosAcademicosGui.Medal, null, Modifier.size(20.dp), tint = colores.onPrimaryContainer)
            Text("Explora las líneas", Modifier.weight(1f).semantics { heading() },
                style = TipografiaCompacta.tituloModulo, color = colores.onPrimaryContainer)
        }
        Column(Modifier.fillMaxWidth().padding(TokensVisuales.rellenoTarjetaCompacta),
            verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                "Antes de dar inicio a las prácticas profesionales, es necesario elegir una de las cuatro líneas de profesionalización en una de sus cinco modalidades:",
                style = TipografiaGui.cuerpo, color = colores.onSurface
            )
            LineaInformativaPracticas.entries.forEach { linea ->
                FilaLineaPracticasIntroGui(linea, onLineaSeleccionada?.let { seleccionar -> { seleccionar(linea) } })
            }
        }
    }
}

@Composable
private fun FilaLineaPracticasIntroGui(linea: LineaInformativaPracticas, onClick: (() -> Unit)?) {
    val colores = MaterialTheme.colorScheme
    val forma = TokensVisuales.formaTarjetaInterna
    Row(
        Modifier.fillMaxWidth().heightIn(min = TokensVisuales.objetivoTactilMinimo)
            .clip(forma).background(colores.surfaceContainerLow)

            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconoTematicoGui(iconoLineaInformativa(linea), tamano = 30.dp, tamanoIcono = 20.dp)
        Column(Modifier.weight(1f)) {
            Text(linea.titulo, style = TipografiaGui.tituloFila, color = colores.onSurface)
            Text(when (linea) {
                LineaInformativaPracticas.SOCIAL -> "Comunidades y participación"
                LineaInformativaPracticas.ORGANIZACIONAL -> "Personas y entornos de trabajo"
                LineaInformativaPracticas.EDUCATIVA -> "Aprendizaje y desarrollo"
                LineaInformativaPracticas.CLINICA_NEUROPSICOLOGIA -> "Dos modalidades de práctica"
            }, style = MaterialTheme.typography.bodySmall, color = colores.onSurfaceVariant)
        }
        Icon(Icons.Filled.ChevronRight, null, Modifier.size(20.dp), tint = colores.primary)
    }
}

@Composable
internal fun BotonEvaluarPracticasGui(
    requisitosCompletos: Boolean,
    onEvaluar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colores = MaterialTheme.colorScheme
    val fondo = if (requisitosCompletos) AprobadoColor else colores.primary
    val tinta = if (requisitosCompletos) contenidoSobreGui(fondo) else colores.onPrimary
    Surface(
        modifier = modifier.widthIn(min = 136.dp).heightIn(min = 48.dp)
            .clip(TokensVisuales.formaCapsula).clickable(role = Role.Button, onClick = onEvaluar),
        shape = TokensVisuales.formaCapsula,
        color = fondo, contentColor = tinta, shadowElevation = TokensVisuales.elevacionSutil
    ) {
        Row(Modifier.background(Brush.horizontalGradient(listOf(fondo,
            lerp(fondo, tinta, .04f)))).padding(horizontal = 18.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally)) {
            Icon(if (requisitosCompletos) Icons.Filled.CheckCircle else IconosAcademicosGui.Work,
                null, Modifier.size(20.dp), tint = tinta)
            Text("Ver mis requisitos", style = TipografiaCompacta.tituloModulo, color = tinta)
        }
    }
}

@Composable
internal fun EstadoPracticasIntroGui(requisitosCompletos: Boolean, modifier: Modifier = Modifier) {
    val colores = MaterialTheme.colorScheme
    val acento = if (requisitosCompletos) colores.tertiary else colores.primary
    val fondo = if (requisitosCompletos) colores.tertiaryContainer else colores.primaryContainer
    val icono = if (requisitosCompletos) Icons.Filled.CheckCircle else Icons.Filled.Info
    Surface(modifier = modifier, shape = TokensVisuales.formaTarjeta,
        color = colores.surfaceContainerLow,
        border = BorderStroke(TokensVisuales.bordeNormal, lerp(colores.outlineVariant, acento, .60f))) {
        Row(Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(
            lerp(colores.surfaceContainerLow, fondo, .35f), colores.surfaceContainerLow
        ))).height(IntrinsicSize.Min).padding(TokensVisuales.rellenoTarjetaCompacta),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.Top) {
            if (requisitosCompletos) {
                IconoGui(icono, acento, 28.dp, 18.dp, TokensVisuales.formaIcono)
            } else {
                IconoTematicoGui(icono, tamano = 30.dp, tamanoIcono = 20.dp)
            }
            SeparadorVerticalIntroGui(lerp(colores.outlineVariant, acento, .25f))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(if (requisitosCompletos) "Cumples con los requisitos" else "Aún no cumples con los requisitos",
                    style = TipografiaGui.tituloFila, color = colores.onSurface)
                Text("Selecciona «Ver mis requisitos» para consultar el detalle completo de requisitos y líneas de profesionalización.",
                    style = TipografiaGui.cuerpo, color = colores.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun SeparadorVerticalIntroGui(color: Color) {
    Spacer(Modifier.fillMaxHeight().width(1.dp).background(color))
}
