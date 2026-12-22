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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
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
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val estiloDia = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    val estiloHoy = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    val descripcionDia = "${dia.nombreCompleto}${if (hoy) ", hoy" else ""}, ${dia.etiquetaSesiones}"

    val anchoRequerido = with(density) {
        val anchoDiaPx = textMeasurer.measure(dia.nombreCorto, estiloDia).size.width
        val anchoHoyPx = if (hoy) {
            textMeasurer.measure("Hoy", estiloHoy).size.width + 10.dp.roundToPx()
        } else {
            0
        }
        maxOf(anchoDiaPx, anchoHoyPx).toDp() + 6.dp
    }
    val usarCabeceraSuperior = anchoRequerido > 44.dp
    val anchoColumna = anchoRequerido.coerceIn(36.dp, 44.dp)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = forma,
        color = scheme.surface,
        contentColor = scheme.onSurface,
        border = BorderStroke(TokensVisuales.bordeSutil, if (hoy) scheme.primary else scheme.outline)
    ) {
        if (usarCabeceraSuperior) {
            Column(Modifier.fillMaxWidth().padding(TokensVisuales.bordeSutil)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .semantics(mergeDescendants = true) { contentDescription = descripcionDia },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EtiquetaDiaHorarioGui(dia.nombreCorto, hoy, estiloDia, estiloHoy)
                }
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 9.dp),
                    thickness = TokensVisuales.bordeSutil,
                    color = scheme.outline
                )
                ListaSesionesDiaGui(dia, onClaseClick, Modifier.fillMaxWidth())
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().padding(TokensVisuales.bordeSutil),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .width(anchoColumna)
                        .padding(horizontal = 3.dp, vertical = 6.dp)
                        .semantics(mergeDescendants = true) { contentDescription = descripcionDia },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    EtiquetaDiaHorarioGui(dia.nombreCorto, hoy, estiloDia, estiloHoy)
                }
                ListaSesionesDiaGui(dia, onClaseClick, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun EtiquetaDiaHorarioGui(
    nombreCorto: String,
    hoy: Boolean,
    estiloDia: TextStyle,
    estiloHoy: TextStyle
) {
    val scheme = MaterialTheme.colorScheme
    Text(
        text = nombreCorto,
        style = estiloDia,
        color = if (hoy) scheme.primary else scheme.onSurface,
        textAlign = TextAlign.Center,
        maxLines = 1,
        softWrap = false
    )
    if (hoy) {
        Box(
            modifier = Modifier
                .clip(TokensVisuales.formaCapsula)
                .background(scheme.primary)
                .padding(horizontal = 5.dp, vertical = 1.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Hoy",
                style = estiloHoy,
                color = scheme.onPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun ListaSesionesDiaGui(
    dia: DiaHorarioGui,
    onClaseClick: (AsignaturaHorario) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier) {
        dia.sesiones.forEachIndexed { indice, sesion ->
            if (indice > 0) HorizontalDivider(
                Modifier.padding(horizontal = 9.dp),
                thickness = TokensVisuales.bordeSutil,
                color = scheme.outline
            )
            FilaSesionHorarioGui(sesion) { onClaseClick(sesion) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilaSesionHorarioGui(sesion: AsignaturaHorario, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val acento = scheme.primary
    Box(Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(
        role = Role.Button, onClickLabel = "Ver detalles de clase", onClick = onClick
    ).padding(horizontal = 8.dp, vertical = 6.dp)) {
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
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp),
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
        Icon(icono, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(16.dp))
        Text(texto, style = TipografiaGui.secundario, color = MaterialTheme.colorScheme.onSurface)
    }
}
