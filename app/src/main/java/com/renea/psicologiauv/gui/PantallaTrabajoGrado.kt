package com.renea.psicologiauv.gui

import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Timeline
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.model.ProgramaM
import com.renea.psicologiauv.ui.common.colorEstado
import com.renea.psicologiauv.ui.theme.TipografiaGui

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

private data class Hito(
    val periodo: String,
    val titulo: String,
    val descripcion: String,
    val detalles: List<Pair<String, String>>
)

@Composable
fun PantallaTrabajoGrado(
    modifier: Modifier = Modifier,
    programa: ProgramaM,
    onVerReglamento: () -> Unit = {},
    onVerGuia: () -> Unit = {}
) {
    val tinta = colorTinta()
    var mostrarDirector by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio10)
    ) {

        // ================================================================
        // ENCABEZADO: título + botón de director y línea
        // ================================================================
        val accent = MaterialTheme.colorScheme.primary
        val scheme = MaterialTheme.colorScheme
        EncabezadoGui("Trabajo de grado", "Planeación y requisitos", IconosAcademicosGui.Description)
        TarjetaTematicaGui(Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = { mostrarDirector = true })
                .heightIn(min = 48.dp).padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio10)) {
                IconoTematicoGui(IconosAcademicosGui.Groups, tamano = 28.dp, tamanoIcono = 18.dp)
                Text("Elegir director de TG y línea de investigación", Modifier.weight(1f),
                    style = TipografiaGui.cuerpo, color = tinta)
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
                style = TipografiaCompacta.tituloModulo,
                color = tinta
            )
        }

        val hitos = listOf(
            Hito(
                periodo = "Semestre VII",
                titulo = "Seminario de Trabajo de Grado I",
                descripcion = "Etapa de preparación: defines qué investigar, por qué es pertinente y cómo podrías abordarlo.",
                detalles = listOf(
                    "Antes de iniciar" to "Debes aprobar las cinco asignaturas prerrequisito indicadas arriba. Se recomienda trabajar en equipos de dos o tres estudiantes; para hacerlo individualmente, el estudiante y el Director tramitan el aval del Coordinador del Área Académica y lo entregan a la Dirección del Programa.",
                    "Durante el semestre" to "Vincúlate a una línea de investigación del Instituto, dialoga con los docentes, delimita el tema y revisa literatura especializada para construir los antecedentes, el marco conceptual y la pregunta de investigación. Define la modalidad con tu Director.",
                    "Entregable" to "Anteproyecto de Trabajo de Grado: planteamiento del problema y justificación conceptual y metodológica, sustentados en la revisión de literatura. Debe contar con el aval del Director.",
                    "Evaluación" to "El Director valora los avances y registra su concepto de Cumplió o No cumplió mediante el acta que se entrega a la Dirección del Programa.",
                    "Referencia" to "Resolución 60-2019, artículos 5, 6 y 9 (pp. 3–6)."
                )
            ),
            Hito(
                periodo = "Semestre VIII",
                titulo = "Seminario de Trabajo de Grado II",
                descripcion = "Transformas el anteproyecto en una propuesta de investigación completa y la sometes a evaluación antes de comenzar su ejecución.",
                detalles = listOf(
                    "Requisitos" to "Haber aprobado Seminario I y presentar el anteproyecto avalado por un docente del Instituto que acepte dirigir el proyecto.",
                    "Durante el semestre" to "Desarrolla el problema, la fundamentación conceptual y el diseño metodológico de acuerdo con la modalidad elegida, con el acompañamiento del Director.",
                    "Entregable y sustentación" to "Proyecto de Trabajo de Grado, entregado a la Dirección del Programa y sustentado públicamente ante dos jurados lectores. La presentación dura de 20 a 25 minutos; después de las observaciones de los jurados se destinan 10 minutos a preguntas y comentarios del público.",
                    "Evaluación" to "Aprobado, aprobado con recomendaciones, aplazado para nueva sustentación o rechazado. El acta firmada se entrega a la Dirección para registrar Cumplió o No cumplió.",
                    "Plazos" to "Las recomendaciones deben cumplirse en máximo un mes calendario. Si se aplaza, la nueva sustentación debe realizarse dentro de un mes calendario no prorrogable. El incumplimiento puede generar No cumplió.",
                    "Referencia" to "Resolución 60-2019, artículos 6, 10 y 13 (pp. 4, 6–9)."
                )
            ),
            Hito(
                periodo = "Semestre IX",
                titulo = "Trabajo de Grado I",
                descripcion = "Comienza formalmente el ciclo de Trabajo de Grado: ejecutas el proyecto aprobado y avanzas hacia sus resultados.",
                detalles = listOf(
                    "Requisitos" to "Proyecto sustentado y aprobado al finalizar Seminario II, y matrícula de Trabajo de Grado I.",
                    "Durante el semestre" to "Implementa el proyecto con la asesoría del Director. Según la modalidad, desarrolla la recolección, sistematización y análisis preliminar de información, atendiendo los compromisos y las exigencias éticas aplicables.",
                    "Entregable" to "Documento de Avances del Trabajo de Grado, que permita valorar el progreso respecto al plan de trabajo.",
                    "Evaluación" to "El Director emite un concepto de cumplimiento o incumplimiento del plan de trabajo dentro del calendario institucional.",
                    "Duración del ciclo" to "El plazo ordinario es de dos semestres, contados desde la primera matrícula de Trabajo de Grado I hasta finalizar Trabajo de Grado II.",
                    "Referencia" to "Resolución 60-2019, artículos 6, 7, 11 y 20 (pp. 4, 7 y 14)."
                )
            ),
            Hito(
                periodo = "Semestre X",
                titulo = "Trabajo de Grado II",
                descripcion = "Finalizas la investigación, consolidas el informe y sustentas el trabajo realizado ante los jurados.",
                detalles = listOf(
                    "Requisitos" to "Haber aprobado los niveles anteriores, incluido Trabajo de Grado I.",
                    "Entregable" to "Informe final de Trabajo de Grado, elaborado con la tutoría y el aval del Director, remitido a los dos jurados lectores para su evaluación y sustentación.",
                    "Sustentación" to "Sesión pública con los autores, el Director y los jurados. Dispones de 20 a 25 minutos de exposición; tras las observaciones de los jurados se abren 10 minutos de participación del público.",
                    "Evaluación" to "Aprobado, aprobado con recomendaciones o aplazado para nueva sustentación. Las recomendaciones tienen un mes calendario de plazo y una nueva sustentación debe realizarse en un mes no prorrogable. El acta se entrega a la Dirección para registrar Cumplió o No cumplió.",
                    "Si necesitas más tiempo" to "El Comité de Programa puede autorizar hasta dos semestres adicionales de Continuación de Trabajo de Grado en casos excepcionales justificados. Solicita la prórroga con anticipación, indicando sus causas, un plan para terminar y un acta de compromiso avalada por el Director. Consulta las consecuencias del vencimiento de los plazos en el artículo 8.",
                    "Referencia" to "Resolución 60-2019, artículos 6–8, 12 y 13 (pp. 4–5, 7–9)."
                )
            )
        )
        Column {
            hitos.forEachIndexed { indice, hito ->
                HitoTrabajoGradoGui(hito.periodo, hito.titulo, hito.descripcion,
                    esPrimero = indice == 0, esUltimo = indice == hitos.lastIndex,
                    detalles = hito.detalles)
            }
        }

        // ================================================================
        // ACCESO AL REGLAMENTO COMPLETO
        // ================================================================
        OutlinedButton(
            onClick = onVerReglamento,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .heightIn(min = 48.dp),
            shape = CircleShape,
            border = BorderStroke(1.dp, accent),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = scheme.onSurface)
        ) {
            Icon(
                imageVector = IconosAcademicosGui.Gavel,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Ver reglamento completo",
                modifier = Modifier.weight(1f, fill = false),
                style = TipografiaGui.accion,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        }
        OutlinedButton(
            onClick = onVerGuia,
            modifier = Modifier.fillMaxWidth()
                .padding(horizontal = 20.dp).heightIn(min = 48.dp),
            shape = CircleShape,
            border = BorderStroke(1.dp, accent),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = scheme.onSurface)
        ) {
            Icon(IconosAcademicosGui.BookOpen, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Cómo hacer tu trabajo de grado", Modifier.weight(1f, fill = false),
                style = TipografiaGui.accion, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(18.dp))
        }
    }

    // ====================================================================
    // DIÁLOGO: cómo elegir director y línea (resumen del reglamento)
    // ====================================================================
    if (mostrarDirector) {
        DialogoTematicoGui(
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
    val borde = if (cumple) { if (oscuro) Color(0xFF4D9164) else Color(0xFF398052) } else scheme.error

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = EstiloGui.radio16,
        color = if (cumple) { if (oscuro) Color(0xFF203C2B) else Color(0xFFE4F3E8) } else scheme.errorContainer,
        contentColor = tinta,
        border = BorderStroke(1.dp, borde),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio4)
        ) {
            if (cumple) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio8)
                ) {
                    Box(Modifier.size(34.dp).clip(EstiloGui.radio10)
                        .background(borde.copy(alpha = .22f)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Check, contentDescription = null,
                            tint = tinta, modifier = Modifier.size(23.dp))
                    }
                    Text(
                        text = "Cumples con todas las asignaturas básicas para iniciar el ciclo de Trabajo de Grado",
                        modifier = Modifier.weight(1f),
                        style = TipografiaGui.tituloFila,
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
// COMPONENTES
// ========================================================================

/** Tarjeta desplegable: título con ícono y contenido que se abre al tocar. */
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
                Column(modifier = Modifier.padding(horizontal = 7.dp, vertical = 8.dp)) {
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
