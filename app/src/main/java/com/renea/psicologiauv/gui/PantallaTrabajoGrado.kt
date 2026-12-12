package com.renea.psicologiauv.gui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renea.psicologiauv.model.ProgramaM
import com.renea.psicologiauv.ui.common.colorEstado

// ========================================================================
// TRABAJO DE GRADO
// ========================================================================
// Contenido basado en la Resolución 60-2019 del Consejo del Instituto de
// Psicología (Reglamentación de Trabajo de Grado del Programa de Psicología,
// Universidad del Valle). Es un resumen informativo: el texto oficial es el
// que prevalece.
//
// Esta pantalla muestra solo lo esencial (requisito inicial y ruta por
// semestres). El detalle vive en PantallaReglamentoTrabajoGrado.

// ------------------------------------------------------------------------
// Estilo compartido por esta pantalla y la del reglamento
// ------------------------------------------------------------------------

/** Texto en negro para tema claro; en tema oscuro conserva el color del tema. */
@Composable
internal fun colorTinta(): Color =
    MaterialTheme.colorScheme.onSurface

/** Tamaños compactos de texto. */
internal val TextoCuerpo = TextStyle(fontSize = EstiloGui.texto12, lineHeight = EstiloGui.texto16)
internal val TextoChico = TextStyle(fontSize = EstiloGui.texto11, lineHeight = EstiloGui.texto14)
internal val TextoEtiqueta = TextStyle(fontSize = EstiloGui.texto12, lineHeight = EstiloGui.texto15, fontWeight = FontWeight.Bold)

private data class Hito(val periodo: String, val titulo: String, val descripcion: String)

@Composable
fun PantallaTrabajoGrado(
    modifier: Modifier = Modifier,
    programa: ProgramaM,
    onVerReglamento: () -> Unit = {}
) {
    val tinta = colorTinta()
    var mostrarDirector by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio12)
    ) {

        // ================================================================
        // ENCABEZADO: título + botón de director y línea
        // ================================================================
        val accent = MaterialTheme.colorScheme.primary
        val scheme = MaterialTheme.colorScheme
        EncabezadoGui("Trabajo de grado", "Planeación y requisitos", IconosAcademicosGui.Description, accent, tinta, tinta, MaterialTheme.typography.bodyLarge.copy(fontSize = EstiloGui.texto20), TextoCuerpo, 48.dp, 28.dp, EstiloGui.radio14, 8.dp, 18.dp, 12.dp)
        Surface(onClick = { mostrarDirector = true }, modifier = Modifier.fillMaxWidth(),
            shape = EstiloGui.radio16, color = scheme.surface,
            border = EstiloGui.borde(scheme.outlineVariant, .5f), shadowElevation = 2.dp) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio10)) {
                Icon(IconosAcademicosGui.Groups, null, tint = accent, modifier = Modifier.size(22.dp))
                Text("Elegir director de TG y línea de investigación", Modifier.weight(1f), style = TextoCuerpo, color = tinta)
                Icon(Icons.Default.KeyboardArrowRight, null, tint = accent)
            }
        }

        // ================================================================
        // REQUISITO INICIAL
        // ================================================================
        RequisitoInicial(
            pendientes = programa.requisitosInicioTrabajoGrado()
                .filter { !it.second }
                .map { it.first }
        )

        // ================================================================
        // RUTA POR SEMESTRES
        // ================================================================
        Row(
            modifier = Modifier.padding(start = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio6)
        ) {
            Icon(
                imageVector = Icons.Default.Timeline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "Ruta por semestres",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = tinta
            )
        }

        val hitos = listOf(
            Hito(
                periodo = "Semestre VII",
                titulo = "Seminario de Trabajo de Grado I",
                descripcion = "Exploras temas y enfoques según las líneas del Instituto. Cierras con el Anteproyecto, avalado por tu Director."
            ),
            Hito(
                periodo = "Semestre VIII",
                titulo = "Seminario de Trabajo de Grado II",
                descripcion = "Elaboras el Proyecto con tu Director, lo entregas a la Dirección del Programa y lo sustentas ante dos jurados."
            ),
            Hito(
                periodo = "Semestre IX",
                titulo = "Trabajo de Grado I",
                descripcion = "Ejecutas el proyecto y entregas “Avances del Trabajo de Grado”; el Director conceptúa Aprobado o Desaprobado."
            ),
            Hito(
                periodo = "Semestre X",
                titulo = "Trabajo de Grado II",
                descripcion = "Entregas el “Informe final” a los dos jurados para su sustentación."
            )
        )
        Column {
            hitos.forEachIndexed { indice, hito ->
                HitoCompacto(hito = hito, esUltimo = indice == hitos.lastIndex)
            }
        }

        // ================================================================
        // ACCESO AL REGLAMENTO COMPLETO
        // ================================================================
        OutlinedButton(
            onClick = onVerReglamento,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 36.dp, vertical = 12.dp)
                .height(44.dp),
            shape = EstiloGui.radio18
        ) {
            Icon(
                imageVector = IconosAcademicosGui.Gavel,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Ver reglamento completo",
                style = TextoCuerpo,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        }
    }

    // ====================================================================
    // DIÁLOGO: cómo elegir director y línea (resumen del reglamento)
    // ====================================================================
    if (mostrarDirector) {
        AlertDialog(
            onDismissRequest = { mostrarDirector = false },
            confirmButton = {
                TextButton(onClick = { mostrarDirector = false }) {
                    Text("Entendido", fontWeight = FontWeight.Bold)
                }
            },
            title = {
                Text(
                    text = "Director y línea de investigación",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = tinta
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio6)) {
                    Punto("1. Línea", "Elige un tema afín a las líneas de investigación y prácticas del Instituto.")
                    Punto("2. Director", "Acuerda con un docente del Instituto o de la Universidad que acepte dirigirte.")
                    Punto("3. Oficialización", "Las áreas relacionadas avalan y la Dirección del Programa lo oficializa. Si es externo, lo autoriza el Comité de Programa.")
                }
            }
        )
    }
}

// ========================================================================
// REQUISITO INICIAL
// ========================================================================

/**
 * Comprobador del requisito inicial. Si no falta ninguna asignatura básica
 * muestra el mensaje de cumplimiento; si falta alguna, la nombra.
 */
@Composable
private fun RequisitoInicial(pendientes: List<String>) {
    val scheme = MaterialTheme.colorScheme
    val oscuro = scheme.surface.luminance() < 0.5f
    val cumple = pendientes.isEmpty()
    val tinta = if (cumple) { if (oscuro) Color(0xFFB9EAC7) else Color(0xFF205C35) } else scheme.onErrorContainer

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = EstiloGui.radio16,
        color = if (cumple) { if (oscuro) Color(0xFF203C2B) else Color(0xFFE4F3E8) } else scheme.errorContainer,
        contentColor = tinta,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio4)
        ) {
            if (cumple) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio8)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Cumples",
                        tint = tinta,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Cumples con todas las asignaturas básicas para iniciar el ciclo de Trabajo de Grado",
                        modifier = Modifier.weight(1f),
                        style = TextoCuerpo,
                        fontWeight = FontWeight.Medium,
                        color = tinta
                    )
                }
            } else {
                Text(
                    text = if (pendientes.size == 1) "Te falta aprobar:" else "Te faltan por aprobar:",
                    style = TextoCuerpo,
                    fontWeight = FontWeight.Medium,
                    color = tinta
                )
                pendientes.forEach { nombre ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Pendiente", tint = tinta, modifier = Modifier.size(16.dp))
                        Text(nombre, modifier = Modifier.weight(1f), style = TextoCuerpo, color = tinta)
                    }
                }
            }
        }
    }
}

// ========================================================================
// HITO COMPACTO
// ========================================================================

/**
 * Hito compacto de la línea de tiempo (menos relleno y
 * texto más pequeño) para que la ruta por semestres quepa en la pantalla.
 */
@Composable
private fun HitoCompacto(hito: Hito, esUltimo: Boolean) {
    val scheme = MaterialTheme.colorScheme
    val tinta = colorTinta()
    var abierto by rememberSaveable(hito.periodo) { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 18.dp)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(scheme.primary)
            )
            if (!esUltimo) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .width(2.dp)
                        .background(scheme.primary.copy(alpha = .45f))
                )
            }
        }

        Spacer(Modifier.width(8.dp))

        Surface(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (esUltimo) 0.dp else 6.dp),
            shape = EstiloGui.radio16,
            color = scheme.surface,
            shadowElevation = 2.dp,
            border = EstiloGui.borde(scheme.outlineVariant, .35f)
        ) {
            Column {
                Row(Modifier.fillMaxWidth().clickable { abierto = !abierto }.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio8)) {
                    Surface(shape = EstiloGui.radio12, color = scheme.primary.copy(alpha = .12f)) {
                        Text(hito.periodo.replace("Semestre", "Sem."), Modifier.padding(horizontal = 8.dp, vertical = 5.dp), style = TextoEtiqueta, color = scheme.primary)
                    }
                    Text(hito.titulo, Modifier.weight(1f), style = TextoEtiqueta, color = tinta)
                    Icon(if (abierto) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowRight, if (abierto) "Contraer" else "Expandir", tint = scheme.primary, modifier = Modifier.size(20.dp))
                }
                AnimatedVisibility(abierto) {
                    Text(hito.descripcion, Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp), style = TextoCuerpo, color = tinta)
                }
            }
        }
    }
}

// ========================================================================
// COMPONENTES
// ========================================================================

/** Tarjeta desplegable: título con ícono y contenido que se abre al tocar. */
@Composable
internal fun SeccionTrabajoGrado(
    titulo: String,
    icono: ImageVector,
    inicialmenteAbierta: Boolean = false,
    contenido: @Composable () -> Unit
) {
    var abierta by rememberSaveable(titulo) { mutableStateOf(inicialmenteAbierta) }
    val scheme = MaterialTheme.colorScheme
    val tinta = colorTinta()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = EstiloGui.radio16,
        color = scheme.surface,
        border = EstiloGui.borde(scheme.outlineVariant, 0.45f),
        shadowElevation = 2.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { abierta = !abierta }
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio8)
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = scheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = titulo,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = tinta
                )
                Icon(
                    imageVector = if (abierta) {
                        Icons.Default.KeyboardArrowUp
                    } else {
                        Icons.Default.KeyboardArrowDown
                    },
                    contentDescription = if (abierta) "Contraer" else "Expandir",
                    tint = scheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }

            AnimatedVisibility(visible = abierta) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio6)
                ) {
                    HorizontalDivider(color = scheme.outlineVariant.copy(alpha = .5f))
                    contenido()
                }
            }
        }
    }
}

@Composable
internal fun Texto(texto: String, negrita: Boolean = false) {
    Text(
        text = texto,
        style = TextoCuerpo,
        fontWeight = if (negrita) FontWeight.Bold else FontWeight.Normal,
        color = colorTinta()
    )
}

/** Párrafo con un título corto en negrilla al inicio. */
@Composable
internal fun Punto(titulo: String, texto: String) {
    val acento = MaterialTheme.colorScheme.primary
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = acento)) {
                append(titulo)
                append(". ")
            }
            append(texto)
        },
        style = TextoCuerpo,
        color = colorTinta()
    )
}

/** Lista de opciones con nombre en negrilla y explicación debajo. */
@Composable
internal fun Opciones(vararg opciones: Pair<String, String>) {
    val scheme = MaterialTheme.colorScheme
    val tinta = colorTinta()
    Column(verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio6)) {
        opciones.forEach { (nombre, descripcion) ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = EstiloGui.radio10,
                color = scheme.surfaceVariant
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                    Text(
                        text = nombre,
                        style = TextoEtiqueta,
                        color = tinta
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = descripcion,
                        style = TextoChico,
                        color = tinta
                    )
                }
            }
        }
    }
}

/** Fila de requisito: verde con check si está aprobada, rojo con X si no. */
@Composable
private fun FilaRequisito(nombre: String, aprobada: Boolean) {
    val color = colorEstado(aprobada)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (aprobada) Icons.Default.Check else Icons.Default.Close,
            contentDescription = if (aprobada) "Aprobada" else "Pendiente",
            tint = color,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = nombre,
            modifier = Modifier.weight(1f),
            style = TextoCuerpo,
            fontWeight = FontWeight.Medium,
            color = colorTinta()
        )
    }
}
