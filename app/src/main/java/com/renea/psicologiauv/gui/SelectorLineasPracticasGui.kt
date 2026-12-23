package com.renea.psicologiauv.gui

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Check
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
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
    val desplegado = rememberSaveable { mutableStateOf(false) }
    TarjetaTematicaGui(modifier.fillMaxWidth(), VarianteTarjetaGui.DESTACADA) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 7.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth().encabezadoDesplegableGui(desplegado.value) {
                desplegado.value = !desplegado.value
            }, verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                IconoTematicoGui(IconosAcademicosGui.School, tamano = 28.dp, tamanoIcono = 17.dp)
                Text("Líneas de prácticas", Modifier.weight(1f), style = TipografiaGui.tituloFila,
                    color = scheme.onSurface)
                IconButton(onClick = onInfo, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Filled.Info, contentDescription = "Información sobre líneas de prácticas",
                        tint = scheme.onSurface, modifier = Modifier.size(18.dp))
                }
                Icon(if (desplegado.value) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = null, modifier = Modifier.size(18.dp))
            }
            ContenidoDesplegableGui(desplegado.value) {
                val abierto = remember { androidx.compose.runtime.mutableStateOf(false) }
                val elegida = opciones.firstOrNull { it.nombre == lineaSeleccionada }
                OutlinedButton(onClick = { abierto.value = !abierto.value }, modifier = Modifier.fillMaxWidth()) {
                    elegida?.let { Icon(iconoSelectorPracticas(it), null) }
                    Text(elegida?.etiqueta ?: "Elegir línea", Modifier.weight(1f).padding(horizontal = 10.dp))
                    Text(if (abierto.value) "Cerrar" else "Cambiar")
                }
                ContenidoDesplegableGui(abierto.value) {
                    Column(Modifier.fillMaxWidth().selectableGroup()) {
                        opciones.forEach { linea ->
                            CapsulaLineaPracticas(linea, lineaSeleccionada == linea.nombre, {
                                onSeleccionarLinea(linea.nombre)
                                abierto.value = false
                            }, Modifier.fillMaxWidth())
                        }
                    }
                }
                val marcado = tintaRuta(0)
                Row(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
                    etiquetasNivelesPracticas.forEachIndexed { i, nivel ->
                        val materia = niveles[i]
                        val listo = materia?.aprobo() == true
                        val estado = when {
                            materia == null -> "Sin asignatura identificada"
                            listo -> "Aprobado"
                            else -> "Pendiente de aprobación"
                        }
                        val previo = niveles.getOrNull(i - 1)?.aprobo() == true
                        val siguiente = niveles.getOrNull(i + 1)?.aprobo() == true
                        Column(Modifier.weight(1f).heightIn(min = 64.dp)
                            .clickable(enabled = materia != null, role = Role.Button) { materia?.let(onMateriaClick) }
                            .semantics { stateDescription = estado },
                            horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(Modifier.fillMaxWidth().height(38.dp).drawBehind {
                                val radio = 14.dp.toPx()
                                val grosor = 2.5.dp.toPx()
                                if (i > 0) drawLine(if (previo && listo) marcado else scheme.outline,
                                    Offset(0f,center.y), Offset(center.x - radio,center.y), grosor)
                                if (i < etiquetasNivelesPracticas.lastIndex) drawLine(if (listo && siguiente) marcado else scheme.outline,
                                    Offset(center.x + radio,center.y), Offset(size.width,center.y), grosor)
                            }, contentAlignment = Alignment.Center) {
                                Surface(Modifier.size(28.dp), shape = CircleShape,
                                    color = if (listo) marcado else scheme.surfaceContainer,
                                    border = BorderStroke(2.5.dp, if (listo) marcado else scheme.outline)) {
                                    if (listo) Icon(Icons.Filled.Check, null, Modifier.padding(4.dp), tint = contenidoSobreGui(marcado))
                                }
                            }
                            Text(nivel, style = TipografiaGui.secundario, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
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
            }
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
                Text(linea.etiqueta, style = TipografiaGui.etiqueta,
                    textAlign = TextAlign.Center)
            }
        }
    }
}
