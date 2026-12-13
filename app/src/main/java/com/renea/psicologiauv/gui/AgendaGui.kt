package com.renea.psicologiauv.gui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.model.AsignaturaHorario
import com.renea.psicologiauv.model.Tarea
import com.renea.psicologiauv.ui.theme.TipografiaGui
import com.renea.psicologiauv.ui.theme.TokensVisuales

/** Agenda vertical: el scroll pertenece a Inicio, igual que en el horario. */
@Composable
internal fun AgendaCronologicaGui(
    grupos: List<GrupoAgendaGui<Pair<AsignaturaHorario, Tarea>>>,
    hoy: String,
    onTarea: (AsignaturaHorario, Tarea) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        grupos.forEach { grupo ->
            val vencida = grupo.fecha?.let { it < hoy } == true
            val acento = if (vencida) scheme.error else scheme.primary
            val fecha = grupo.fecha ?: "Sin fecha válida"
            Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.CalendarToday, null, tint = acento, modifier = Modifier.size(16.dp))
                Text(if (grupo.fecha == hoy) "Hoy · $fecha" else fecha,
                    style = TipografiaGui.estado, color = acento, modifier = Modifier.weight(1f))
                if (vencida) Text("Vencidas", style = TipografiaGui.etiqueta, color = acento)
            }
            TarjetaTematicaGui(Modifier.fillMaxWidth(), VarianteTarjetaGui.INTERNA) {
                grupo.elementos.forEachIndexed { indice, (materia, tarea) ->
                    if (indice > 0) HorizontalDivider(Modifier.padding(horizontal = 10.dp),
                        thickness = TokensVisuales.bordeSutil, color = scheme.outlineVariant)
                    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(
                        role = Role.Button, onClickLabel = "Ver detalle de tarea"
                    ) { onTarea(materia, tarea) }.padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        Box(Modifier.width(4.dp).height(34.dp).clip(EstiloGui.radio12).background(acento))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(tarea.nombre, style = TipografiaGui.tituloFila, color = scheme.onSurface)
                            Text(materia.nombreAsignatura, style = TipografiaGui.secundario, color = scheme.onSurfaceVariant)
                            if (tarea.companero.isNotBlank()) Row(verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Default.Person, null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                                Text("Con ${tarea.companero}", style = TipografiaGui.etiqueta, color = scheme.onSurfaceVariant)
                            }
                            if (tarea.pdfUri.isNotBlank()) Row(verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Default.AttachFile, null, tint = scheme.primary, modifier = Modifier.size(14.dp))
                                Text("PDF adjunto", style = TipografiaGui.etiqueta, color = scheme.primary)
                            }
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = scheme.primary, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}
