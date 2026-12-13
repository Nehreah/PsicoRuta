package com.renea.psicologiauv.gui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renea.psicologiauv.model.AsignaturaHorario
import com.renea.psicologiauv.ui.theme.TipografiaGui
import com.renea.psicologiauv.ui.theme.TokensVisuales

/** Un bloque por día. El desplazamiento vertical lo proporciona la pantalla de Inicio. */
@Composable
internal fun HorarioSemanalGui(
    horario: List<AsignaturaHorario>,
    diaHoy: String,
    onClaseClick: (AsignaturaHorario) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(TokensVisuales.separacionModulosCompacta)) {
        agruparHorarioGui(horario).forEach { dia ->
            BloqueDiaHorarioGui(dia, dia.codigo == diaHoy, onClaseClick)
        }
    }
}

@Composable
private fun BloqueDiaHorarioGui(
    dia: DiaHorarioGui,
    hoy: Boolean,
    onClaseClick: (AsignaturaHorario) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val forma = TokensVisuales.formaTarjetaInterna
    val anchoDia = 66.dp * LocalDensity.current.fontScale.coerceIn(1f, 1.4f)
    val inicioDia = lerp(scheme.surfaceContainerHigh, scheme.primaryContainer, if (hoy) .80f else .48f)
    val finDia = lerp(scheme.surfaceContainerHigh, scheme.primaryContainer, if (hoy) .60f else .28f)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = forma,
        color = scheme.surfaceContainerLow,
        contentColor = scheme.onSurface,
        border = BorderStroke(TokensVisuales.bordeSutil, if (hoy) scheme.primary else scheme.outlineVariant)
    ) {
        Box(Modifier.fillMaxWidth().padding(TokensVisuales.bordeSutil)) {
            // Se mide después del contenido: el fondo ocupa exactamente la altura del día,
            // aunque alguna sesión necesite varias líneas. No se usa altura fija ni intrínsecos.
            Box(Modifier.matchParentSize()) {
                Box(Modifier.width(anchoDia).fillMaxHeight().clip(forma)
                    .background(Brush.verticalGradient(listOf(inicioDia, finDia))))
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(
                    modifier = Modifier.width(anchoDia).padding(horizontal = 4.dp, vertical = 8.dp)
                        .semantics(mergeDescendants = true) { contentDescription = dia.nombreCompleto },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(dia.nombreCorto, fontSize = 18.sp, fontWeight = FontWeight.Bold,
                        color = scheme.onSurface, textAlign = TextAlign.Center)
                    Text(dia.etiquetaSesiones, style = TipografiaGui.secundario,
                        color = scheme.onSurface, textAlign = TextAlign.Center)
                    if (hoy) Text("Hoy", style = TipografiaGui.etiqueta,
                        color = scheme.onSurface, textAlign = TextAlign.Center)
                }
                Column(Modifier.weight(1f)) {
                    dia.sesiones.forEachIndexed { indice, sesion ->
                        if (indice > 0) HorizontalDivider(
                            Modifier.padding(horizontal = 9.dp),
                            thickness = TokensVisuales.bordeSutil,
                            color = scheme.outlineVariant
                        )
                        FilaSesionHorarioGui(sesion) { onClaseClick(sesion) }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilaSesionHorarioGui(sesion: AsignaturaHorario, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val acento = scheme.primary
    Box(Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable(
        role = Role.Button, onClickLabel = "Ver detalles de clase", onClick = onClick
    ).padding(horizontal = 8.dp, vertical = 9.dp)) {
        Column(
            Modifier.fillMaxWidth().drawBehind {
                val ancho = 4.dp.toPx().coerceAtMost(size.width)
                if (ancho > 0f && size.height > 0f) drawRoundRect(
                    brush = Brush.verticalGradient(listOf(acento, lerp(acento, scheme.onSurface, .18f))),
                    size = Size(ancho, size.height),
                    cornerRadius = CornerRadius(ancho / 2f, ancho / 2f)
                )
            }.padding(start = 13.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(sesion.nombreAsignatura, style = TipografiaGui.tituloFila, color = scheme.onSurface)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)) {
                MetadatoHorarioGui(Icons.Default.Schedule,
                    "${horaHorarioGui(sesion.horaInicio)} – ${horaHorarioGui(sesion.horaFin)}")
                MetadatoHorarioGui(Icons.Default.Place, sesion.espacio.ifBlank { "Sin espacio" })
            }
        }
    }
}

@Composable
private fun MetadatoHorarioGui(icono: ImageVector, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icono, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp))
        Text(texto, style = TipografiaGui.secundario, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
