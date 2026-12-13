package com.renea.psicologiauv.gui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.model.Asignatura
import com.renea.psicologiauv.ui.theme.TipografiaGui

/** Agrupa los requisitos de Inicio; se inicia plegado cada vez que entra en composición. */
@Composable
internal fun ModuloRequisitosPlanGui(contenido: @Composable ColumnScope.() -> Unit) {
    var expandido by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        TarjetaTematicaGui(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    .encabezadoDesplegableGui(expandido) { expandido = !expandido }
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconoTematicoGui(IconosAcademicosGui.Medal, tamano = 28.dp, tamanoIcono = 18.dp)
                Text("Requisitos del plan", Modifier.weight(1f).semantics { heading() },
                    style = TipografiaGui.tituloModulo)
                Icon(
                    if (expandido) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        ContenidoDesplegableGui(expandido, separacion = 6.dp, contenido = contenido)
    }
}

@Composable
private fun TarjetaRequisitoPensum(
    titulo: String,
    descripcion: String,
    icono: ImageVector,
    accion: @Composable () -> Unit,
    contenido: @Composable ColumnScope.() -> Unit
) {
    TarjetaTematicaGui(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconoTematicoGui(icono, tamano = 28.dp, tamanoIcono = 18.dp)
                Column(Modifier.weight(1f)) {
                    Text(titulo, style = TipografiaGui.tituloFila)
                    Text(descripcion, style = TipografiaGui.secundario,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                accion()
            }
            contenido()
        }
    }
}

@Composable
private fun InfoRequisito(descripcion: String, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(40.dp)) {
        Icon(Icons.Filled.Info, descripcion, tint = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
internal fun BarraProgresoComplementariosPensum(
    creditosAprobados: Int,
    creditosTotales: Int,
    onInfoClick: () -> Unit,
    onCreditoClick: (Int) -> Unit
) {
    val total = creditosTotales.coerceAtLeast(0)
    val progreso = creditosAprobados.coerceIn(0, total)
    val scheme = MaterialTheme.colorScheme
    TarjetaRequisitoPensum("Créditos complementarios", "Cursos o actividades extracurriculares.",
        Icons.Filled.Layers, accion = {
            Box(Modifier.heightIn(min = 34.dp).clickable(role = Role.Button, onClick = onInfoClick)
                .semantics { contentDescription = "Información sobre créditos complementarios" },
                contentAlignment = Alignment.Center) {
                Surface(shape = androidx.compose.foundation.shape.CircleShape, color = scheme.primaryContainer) {
                    Text("$progreso / $total", Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        style = TipografiaGui.estado, color = scheme.onPrimaryContainer)
                }
            }
        }) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(total) { indice ->
                val aprobado = indice < progreso
                Box(Modifier.weight(1f).heightIn(min = 34.dp)
                    .clickable(role = Role.Button) { onCreditoClick(indice) }
                    .semantics {
                        contentDescription = "Crédito complementario ${indice + 1}"
                        stateDescription = if (aprobado) "Completado" else "Pendiente"
                    }, contentAlignment = Alignment.Center) {
                    SegmentoProgresoGui(if (aprobado) 1f else 0f)
                }
            }
        }
    }
}

@Composable
internal fun BarrasElectivasPensum(
    estadosComplementarias: List<Boolean>,
    estadosProfesionales: List<Boolean>,
    onInfoClick: () -> Unit,
    onMateriaClick: (String) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val etiquetas = listOf("Comp. I", "Comp. II", "Prof. I", "Prof. II", "Prof. III", "Prof. IV")
    val codigos = listOf("1", "2", "402197M", "3", "4", "5")
    // Posiciones estables incluso cuando faltan datos de una de las dos categorías.
    val estados = List(2) { estadosComplementarias.getOrNull(it) == true } +
        List(4) { estadosProfesionales.getOrNull(it) == true }
    TarjetaRequisitoPensum("Electivas", "Asignaturas de elección según tu interés.",
        IconosAcademicosGui.Star, accion = { InfoRequisito("Información sobre electivas", onInfoClick) }) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val escala = androidx.compose.ui.platform.LocalDensity.current.fontScale
            val porFila = when {
                maxWidth >= 264.dp && escala <= 1.3f -> 6
                maxWidth >= 156.dp && escala <= 1.5f -> 3
                maxWidth >= 102.dp -> 2
                else -> 1
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                etiquetas.indices.chunked(porFila).forEach { indices ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        indices.forEach { indice ->
                            val aprobado = estados[indice]
                            Column(Modifier.weight(1f).heightIn(min = 34.dp)
                                .clickable(role = Role.Button) { onMateriaClick(codigos[indice]) }
                                .semantics { stateDescription = if (aprobado) "Completado" else "Pendiente" },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center) {
                                SegmentoProgresoGui(if (aprobado) 1f else 0f)
                                Spacer(Modifier.height(2.dp))
                                Text(etiquetas[indice], style = TipografiaGui.etiqueta,
                                    color = if (aprobado) scheme.onSurface else scheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun BarrasIdiomasPensum(
    materiaIdiomaI: Asignatura?,
    materiaIdiomaII: Asignatura?,
    onInfoClick: () -> Unit,
    onMateriaClick: (Asignatura) -> Unit
) {
    val idiomas = listOf("Idiomas I" to materiaIdiomaI, "Idiomas II" to materiaIdiomaII)
    TarjetaRequisitoPensum("Idiomas", "Nivel de competencia en segunda lengua.",
        Icons.Filled.Language, accion = { InfoRequisito("Información sobre idiomas", onInfoClick) }) {
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            idiomas.forEachIndexed { indice, (nombre, materia) ->
                if (indice > 0) VerticalDivider(Modifier.fillMaxHeight(), color = MaterialTheme.colorScheme.outlineVariant)
                NivelIdiomaPensum(nombre, materia, onMateriaClick, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun NivelIdiomaPensum(nombre: String, materia: Asignatura?, onMateriaClick: (Asignatura) -> Unit, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    val estado = estadoIdiomaPensum(materia?.aprobo() == true, materia?.sinNota() == true, materia?.grupo.orEmpty())
    Column(modifier.then(if (materia != null) Modifier.clickable(role = Role.Button) { onMateriaClick(materia) } else Modifier)
        .heightIn(min = 34.dp).padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(nombre, style = TipografiaGui.tituloFila)
        if (materia != null && materia.codigo.isNotBlank()) {
            if (materia.nombre != nombre) Text(materia.nombre, style = TipografiaGui.etiqueta)
            Text("${materia.codigo} · ${materia.creditos} cr.", style = TipografiaGui.etiqueta)
        }
        // El avance aprobado es binario; la matrícula no mide un porcentaje de aprendizaje.
        SegmentoProgresoGui(if (estado == EstadoIdiomaPensum.COMPLETADO) 1f else 0f)
        val oscuro = scheme.surface.luminance() < .5f
        val (fondo, tinta) = when (estado) {
            EstadoIdiomaPensum.COMPLETADO -> if (oscuro) Color(0xFF173D29) to Color(0xFF9DE5B4) else Color(0xFFDCEFE2) to Color(0xFF146C36)
            EstadoIdiomaPensum.EN_CURSO -> scheme.primaryContainer to scheme.onPrimaryContainer
            EstadoIdiomaPensum.PENDIENTE -> scheme.surfaceContainerHighest to scheme.onSurfaceVariant
        }
        Surface(shape = androidx.compose.foundation.shape.CircleShape, color = fondo,
            modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Row(Modifier.padding(horizontal = 7.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(when (estado) {
                    EstadoIdiomaPensum.COMPLETADO -> Icons.Filled.CheckCircle
                    EstadoIdiomaPensum.EN_CURSO -> Icons.Filled.Schedule
                    EstadoIdiomaPensum.PENDIENTE -> Icons.Filled.RadioButtonUnchecked
                }, null, Modifier.size(13.dp), tint = tinta)
                Text(estado.etiqueta, style = TipografiaGui.etiqueta, color = tinta, textAlign = TextAlign.Center)
            }
        }
    }
}
