package com.renea.psicologiauv.gui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.model.Asignatura
import com.renea.psicologiauv.model.LineaProfesional
import com.renea.psicologiauv.ui.theme.TipografiaGui

private fun iconoSelectorPracticas(linea: LineaProfesional): ImageVector = when (linea) {
    LineaProfesional.EDUCATIVA -> IconosAcademicosGui.School
    LineaProfesional.SOCIAL -> IconosAcademicosGui.Groups
    LineaProfesional.ORGANIZACIONAL -> IconosAcademicosGui.CorporateFare
    LineaProfesional.CLINICA -> IconosAcademicosGui.Favorite
    LineaProfesional.NEUROCLINICA -> IconosAcademicosGui.Psychology
    LineaProfesional.NINGUNA -> IconosAcademicosGui.School
}

private fun abreviaturaPracticas(linea: LineaProfesional): String = when (linea) {
    LineaProfesional.EDUCATIVA -> "Educ"
    LineaProfesional.SOCIAL -> "Soci"
    LineaProfesional.ORGANIZACIONAL -> "Orga"
    LineaProfesional.CLINICA -> "Clini"
    LineaProfesional.NEUROCLINICA -> "Neur"
    LineaProfesional.NINGUNA -> "—"
}

/** Selección local para consultar requisitos. No escribe en el perfil ni en el tema. */
@Composable
internal fun SelectorLineasPracticasGui(
    lineaSeleccionada: String?,
    materias: List<Asignatura>,
    onSeleccionarLinea: (String) -> Unit,
    onInfo: () -> Unit,
    onMateriaClick: (Asignatura) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val niveles = remember(materias) { nivelesPracticasPorNombre(materias) { it.nombre } }
    val opciones = LineaProfesional.opciones
    TarjetaTematicaGui(modifier.fillMaxWidth(), VarianteTarjetaGui.DESTACADA) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                IconoTematicoGui(IconosAcademicosGui.School, tamano = 34.dp, tamanoIcono = 21.dp)
                Text("Líneas de prácticas", Modifier.weight(1f), style = TipografiaGui.tituloFila,
                    color = scheme.onSurface)
                IconButton(onClick = onInfo, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Filled.Info, contentDescription = "Información sobre líneas de prácticas",
                        tint = scheme.onSurface, modifier = Modifier.size(21.dp))
                }
            }
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val escala = LocalDensity.current.fontScale
                val porFila = when {
                    maxWidth >= 320.dp && escala <= 1.1f -> 5
                    maxWidth >= 240.dp && escala <= 1.5f -> 3
                    else -> 2
                }
                Column(Modifier.fillMaxWidth().selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    opciones.chunked(porFila).forEach { fila ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            fila.forEach { linea ->
                                CapsulaLineaPracticas(linea, lineaSeleccionada == linea.nombre,
                                    { onSeleccionarLinea(linea.nombre) }, Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = scheme.outlineVariant)
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val porFila = if (maxWidth >= 240.dp && LocalDensity.current.fontScale <= 1.5f) 3 else 1
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    etiquetasNivelesPracticas.indices.toList().chunked(porFila).forEach { fila ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            fila.forEach { indice ->
                                val materia = niveles[indice]
                                CapsulaNivelPracticas(etiquetasNivelesPracticas[indice], materia,
                                    onMateriaClick, Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
            if (lineaSeleccionada == null || lineaSeleccionada == "No") {
                Text("Aún no has seleccionado una línea.", style = TipografiaGui.secundario,
                    color = scheme.onSurfaceVariant, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            } else if (niveles.all { it == null }) {
                Text("No hay niveles identificados para esta línea.", style = TipografiaGui.secundario,
                    color = scheme.onSurfaceVariant, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            } else if (niveles.any { it == null }) {
                Text("Los niveles sin asignatura identificada no se pueden consultar.", style = TipografiaGui.secundario,
                    color = scheme.onSurfaceVariant, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            }
            Text("Selecciona una línea de prácticas para consultar sus requisitos.",
                modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp), style = TipografiaGui.secundario,
                color = scheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun CapsulaLineaPracticas(linea: LineaProfesional, seleccionada: Boolean,
    onClick: () -> Unit, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val forma = RoundedCornerShape(50)
    Box(modifier.heightIn(min = 48.dp)
        .selectable(selected = seleccionada, onClick = onClick, role = Role.RadioButton)
        .semantics { contentDescription = linea.etiqueta }, contentAlignment = Alignment.Center) {
        Surface(modifier = Modifier.fillMaxWidth(), shape = forma,
            color = if (seleccionada) scheme.secondaryContainer else scheme.surfaceContainerLow,
            contentColor = if (seleccionada) scheme.onSecondaryContainer else scheme.onSurface,
            border = BorderStroke(1.dp, if (seleccionada) scheme.primary else scheme.outlineVariant)) {
            Row(Modifier.heightIn(min = 34.dp).padding(horizontal = 3.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally)) {
                Icon(iconoSelectorPracticas(linea), contentDescription = null, modifier = Modifier.size(13.dp))
                Text(abreviaturaPracticas(linea), style = TipografiaGui.etiqueta,
                    textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun CapsulaNivelPracticas(nivel: String, materia: Asignatura?,
    onClick: (Asignatura) -> Unit, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val aprobada = materia?.aprobo() == true
    val estado = when { materia == null -> "Sin asignatura identificada"; aprobada -> "Aprobado"; else -> "Pendiente de aprobación" }
    val fondo = when { materia == null -> scheme.surfaceContainerLow; aprobada -> scheme.tertiaryContainer; else -> scheme.secondaryContainer }
    val texto = when { materia == null -> scheme.onSurfaceVariant; aprobada -> scheme.onTertiaryContainer; else -> scheme.onSecondaryContainer }
    Box(modifier.heightIn(min = 48.dp)
        .clickable(enabled = materia != null, role = Role.Button) { materia?.let(onClick) }
        .semantics { stateDescription = estado }, contentAlignment = Alignment.Center) {
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(50), color = fondo, contentColor = texto,
            border = BorderStroke(1.dp, if (aprobada) scheme.tertiary else scheme.outlineVariant)) {
            Row(Modifier.heightIn(min = 38.dp).padding(horizontal = 4.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)) {
                if (aprobada) Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(14.dp))
                Text(nivel, style = TipografiaGui.secundario, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
            }
        }
    }
}
