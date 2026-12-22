@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.renea.psicologiauv.gui

import androidx.compose.ui.semantics.heading
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.luminance
import com.renea.psicologiauv.ui.theme.TipografiaGui
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.*
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.*
import kotlin.time.Duration.Companion.milliseconds
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renea.psicologiauv.model.Asignatura
import com.renea.psicologiauv.model.DatosIdiomas
import com.renea.psicologiauv.model.ProgramaM
import com.renea.psicologiauv.ui.theme.AprobadoColor
import kotlinx.coroutines.delay

// ========================================================================
// 3. AVANCE - reporte de progreso
// ========================================================================

@Composable
fun PantallaAvance(
    modifier: Modifier = Modifier,
    programa: ProgramaM,
    viewModel: ControlV
) {
    val datos = remember(programa) { calcularDatosAvance(programa) }

    var materiaIdiomaSeleccionada by remember {
        mutableStateOf<Asignatura?>(null)
    }

    // El contenedor raíz deja visible el fondo decorativo de la aplicación.
    // Las tarjetas internas conservan sus fondos sólidos para mantener la lectura.
    Surface(
        modifier = modifier.fillMaxSize(),
        color = Color.Transparent
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio6)
        ) {
            Column(Modifier.fillMaxWidth().ondasGui(MaterialTheme.colorScheme.primary)
                .padding(horizontal = 7.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Mi avance académico", style = TipografiaCompacta.tituloPantalla,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.semantics { heading() })
                Text("Resumen de tu trayectoria en la carrera", style = TipografiaCompacta.subtituloPantalla,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TarjetaHeroeProgreso(
                progreso = datos.avanceCarrera,
                creditosCursados = datos.creditosCursados,
                creditosCarrera = datos.creditosCarreraTotal
            )

            TarjetaEstadisticasAcademicas(
                programa = programa,
                avances = datos.avances,
                onCambiarEstadoSemestre = { semestre, completado ->
                    viewModel.cambiarEstadoSemestre(semestre, completado)
                }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    materiaIdiomaSeleccionada?.let { materia ->
        DialogoInformacionIdioma(
            materia = materia,
            viewModel = viewModel,
            onDismiss = { materiaIdiomaSeleccionada = null }
        )
    }
}



// ========================================================================
// DATOS DERIVADOS DE AVANCE
// ========================================================================

/**
 * Agrega los campos de progreso general a los datos de idioma que ya
 * provee el modelo, para usarlos como snapshot inmutable en la UI.
 */
private fun formatearPorcentajeExacto(valor: Float): String =
    valor.coerceIn(0f, 100f).toInt().toString()

private data class DatosAvance(
    val avanceCarrera: Float,
    val avances: Map<String, Float>,
    val creditosCursados: Int,
    val creditosCarreraTotal: Int,
    val idiomas: DatosIdiomas
)

private fun calcularDatosAvance(programa: ProgramaM): DatosAvance = DatosAvance(
    avanceCarrera = programa.avanceCarrera(),
    avances = programa.avanceAreas(),
    creditosCursados = programa.creditosQueSirvenParaCarrera(),
    creditosCarreraTotal = programa.creditosCarrera,
    idiomas = programa.datosIdiomas()
)

// ========================================================================
// TARJETA HÉROE: PROGRESO DE CARRERA (incluye el consejo rotativo)
// ========================================================================

private val ConsejosCampus = listOf(
    "Habito el campus y limpio los espacios que uso.",
    "No soy cochinx, no dejo restos tirados en ningún espacio de mi universidad.",
    "Respeto a mis compañerxs y espero que también me respeten a mí.",
    "Cuido las zonas verdes, porque son zonas de vida.",
    "El piso NO es basurero. Uso los botes de basura porque amo mi universidad.",
    "Bajo el volumen en espacios de estudio compartidos.",
    "Respeto a mis compañerxs en su diversidad.",
    "Si lo ensucio, lo limpio.",
    "Si ofendo a un compañerx, me disculpo.",
    "No dejo basura «para después»: el después siempre se convierte en nunca.",
    "Mi libertad termina donde empieza la libertad de lxs demás.",
    "Cuido a los animales que habitan el campus y no los molesto ni alimento irresponsablemente.",
    "No normalizo el acoso, la discriminación ni las burlas. Apoyo a quien lo necesita.",
    "Todo lo hago desde el respeto y los buenos deseos.",
    "La digna rabia y la protesta social son consignas justas.",
    "Después de sexto semestre parece que la universidad y la vida pesan más; apóyate en tus compañerxs."
)

@Composable
private fun TarjetaHeroeProgreso(
    progreso: Float,
    creditosCursados: Int,
    creditosCarrera: Int,
    consejos: List<String> = ConsejosCampus,
    intervaloMs: Long = 10_000L
) {
    val progresoAnimado by animateFloatAsState(
        targetValue = (progreso / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 900),
        label = "progresoCarrera"
    )

    val scheme = MaterialTheme.colorScheme
    val colorTexto = scheme.onSurface

    // Orden aleatorio de consejos:
    // cada vez que se crea esta pantalla se baraja la lista, por lo que
    // el primer consejo ya no es siempre el mismo. Además, se recorren
    // todos los consejos antes de volver a repetirlos.
    var ordenConsejos by remember(consejos) {
        mutableStateOf(consejos.shuffled())
    }
    var indiceConsejo by remember(consejos) { mutableIntStateOf(0) }

    LaunchedEffect(consejos) {
        while (true) {
            delay(intervaloMs.milliseconds)

            if (ordenConsejos.isEmpty()) continue

            if (indiceConsejo < ordenConsejos.lastIndex) {
                indiceConsejo++
            } else {
                // Ya se mostraron todos. Se vuelve a barajar para comenzar
                // otro ciclo aleatorio, evitando repetir inmediatamente
                // el último consejo mostrado.
                val ultimoConsejo = ordenConsejos[indiceConsejo]
                var nuevoOrden = consejos.shuffled()

                if (nuevoOrden.size > 1 && nuevoOrden.first() == ultimoConsejo) {
                    nuevoOrden = nuevoOrden.drop(1) + nuevoOrden.first()
                }

                ordenConsejos = nuevoOrden
                indiceConsejo = 0
            }
        }
    }

    ResumenAvanceGui(progreso, progresoAnimado, creditosCursados, creditosCarrera)
    TarjetaTematicaGui(Modifier.fillMaxWidth(), VarianteTarjetaGui.INTERNA) {
        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconoAvance(IconosAcademicosGui.Psychology)
            Spacer(Modifier.width(6.dp))
            Crossfade(targetState = ordenConsejos.getOrElse(indiceConsejo) { consejos.firstOrNull().orEmpty() },
                label = "consejoRotativoHero", modifier = Modifier.weight(1f)) { consejo ->
                Text(buildAnnotatedString { withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("Consejo: ") }; append(consejo) },
                    style = TipografiaGui.cuerpo, color = colorTexto)
            }
        }
    }
}

@Composable
private fun IconoAvance(icono: ImageVector) {
    IconoTematicoGui(icono, tamano = 26.dp, tamanoIcono = 17.dp)
}

@Composable
private fun TarjetaEstadisticasAcademicas(
    programa: ProgramaM,
    avances: Map<String, Float>,
    onCambiarEstadoSemestre: (Int, Boolean?) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val asignaturas = programa.estudiante?.asignaturas.orEmpty()
    val notasNumericas = asignaturas.filter { it.nota > 0f && it.notaEspecial == null }
    val notaMasAlta = notasNumericas.maxOfOrNull { it.nota }
    val notaMasBaja = notasNumericas.minOfOrNull { it.nota }
    val aprobadas = asignaturas.count { it.aprobo() }
    // Misma fuente que la tarjeta héroe: créditos que cuentan para la carrera (con topes por área).
    val creditosAprobados = programa.creditosQueSirvenParaCarrera()
    val semestres = programa.semestresDelPlan()
    val semestresCompletados = semestres.count { programa.semestreCompletado(it) }
    val rojo = Color(0xFFC62828)
    val verde = Color(0xFF2E7D32)
    val enCurso = if (scheme.surface.luminance() < .5f) Color(0xFFF4F2F6) else Color(0xFF4C4C56)
    val semestreActual = programa.semestreEnCurso()
    var semestreSeleccionado by remember { mutableStateOf<Int?>(null) }

    TarjetaTematicaGui(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio8)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoAvance(Icons.Filled.BarChart)
                Spacer(Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Estadísticas académicas", style = TipografiaCompacta.tituloModulo, modifier = Modifier.semantics { heading() })
                    Text("Tu recorrido, resumen y desempeño", style = TipografiaGui.secundario, color = scheme.onSurfaceVariant)
                }
            }

            Text("Semestres", style = TipografiaGui.tituloFila)
            SemestresAvanceGui(
                semestres = semestres,
                completados = semestres.filter { programa.semestreCompletado(it) }.toSet(),
                semestreActual = semestreActual,
                seleccionado = semestreSeleccionado,
                verde = verde, rojo = rojo, enCurso = enCurso,
                onSeleccion = { semestreSeleccionado = if (semestreSeleccionado == it) null else it }
            )
            semestreSeleccionado?.let { semestre ->
                PanelSemestre(
                    programa = programa,
                    semestre = semestre,
                    verde = verde,
                    rojo = rojo,
                    onCambiarEstado = { onCambiarEstadoSemestre(semestre, it) }
                )
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LeyendaAvanceGui("Completado", verde)
                LeyendaAvanceGui("En curso", enCurso)
                LeyendaAvanceGui("Pendiente", rojo)
                Text("$semestresCompletados/${semestres.size}", style = TipografiaGui.estado, fontWeight = FontWeight.Bold)
            }

            val estadisticas = listOf(
                "Promedio general" to (programa.promedioGeneral().takeIf { it > 0f }?.let { "%.2f".format(it) } ?: "—"),
                "Nota más alta" to (notaMasAlta?.let { "%.1f".format(it) } ?: "—"),
                "Nota más baja" to (notaMasBaja?.let { "%.1f".format(it) } ?: "—"),
                "Asignaturas aprobadas" to aprobadas.toString(),
                "Créditos aprobados" to creditosAprobados.toString(),
                "Avance de carrera" to "${formatearPorcentajeExacto(programa.avanceCarrera())}%"
            )
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val columnas = if (maxWidth < 260.dp || LocalDensity.current.fontScale > 1.35f) 1 else 2
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    estadisticas.chunked(columnas).forEach { fila ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            fila.forEach { (titulo, valor) ->
                                EstadisticaMini(titulo, valor, Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

        }
    }
    TarjetaTematicaGui(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio8)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoAvance(Icons.Filled.Layers)
                Spacer(Modifier.width(9.dp))
                Text("Avance por área", style = TipografiaCompacta.tituloModulo, modifier = Modifier.semantics { heading() })
            }
            avances.forEach { (area, porcentaje) ->
                Column(verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio5)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(area, style = TipografiaGui.cuerpo, modifier = Modifier.weight(1f))
                        Spacer(Modifier.width(8.dp))
                        Text("${porcentaje.toInt().coerceIn(0, 100)}%", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                    BarraProgresoGui(porcentaje / 100f, grosor = 9.dp)
                }
            }
        }
    }
}

@Composable
private fun PanelSemestre(
    programa: ProgramaM,
    semestre: Int,
    verde: Color,
    rojo: Color,
    onCambiarEstado: (Boolean?) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val completo = programa.semestreCompletado(semestre)
    val esManual = programa.estadoSemestreManual(semestre) != null
    val enCurso = !completo && semestre == programa.semestreEnCurso()
    val colorEstado = if (completo) verde else if (enCurso) {
        if (scheme.surface.luminance() < .5f) Color(0xFFF4F2F6) else Color(0xFF4C4C56)
    } else rojo
    val promedio = programa.promedioSemestre(semestre)
    val cursadas = programa.asignaturasCursadasSemestre(semestre)
    val totalAsignaturas = programa.totalAsignaturasSemestre(semestre)
    val creditosAprobados = programa.creditosAprobadosSemestre(semestre)
    val creditosTotales = programa.creditosTotalesSemestre(semestre)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = EstiloGui.radio14,
        color = scheme.surfaceVariant.copy(alpha = 0.35f),
        border = EstiloGui.borde(scheme.outlineVariant, 0.5f)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio10)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Semestre $semestre",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = colorEstado,
                    contentColor = contenidoSobreGui(colorEstado)
                ) {
                    Text(
                        text = if (completo) "Completado" else if (enCurso) "En curso" else "Pendiente",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio8)) {
                EstadisticaMini(
                    titulo = "Promedio del semestre",
                    valor = if (promedio > 0f) "%.2f".format(promedio) else "—",
                    modifier = Modifier.weight(1f)
                )
                EstadisticaMini(
                    titulo = "Asignaturas cursadas",
                    valor = "$cursadas/$totalAsignaturas",
                    modifier = Modifier.weight(1f)
                )
                EstadisticaMini(
                    titulo = "Créditos aprobados",
                    valor = "$creditosAprobados/$creditosTotales",
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.65f))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Semestre completado",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (esManual) "Ajustado manualmente por ti"
                        else "Calculado según tus notas",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant
                    )
                }
                Switch(checked = completo, onCheckedChange = { onCambiarEstado(it) })
            }

            if (esManual) {
                TextButton(
                    onClick = { onCambiarEstado(null) },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Volver al cálculo automático")
                }
            }
        }
    }
}

@Composable
private fun EstadisticaMini(
    titulo: String,
    valor: String,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    TarjetaTematicaGui(modifier = modifier, variante = VarianteTarjetaGui.INTERNA) {
        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            val icono = when (titulo) {
                "Promedio general" -> IconosAcademicosGui.School
                "Nota más alta" -> IconosAcademicosGui.Star
                "Nota más baja" -> Icons.Filled.KeyboardArrowDown
                "Asignaturas aprobadas" -> Icons.Filled.Layers
                "Créditos aprobados" -> IconosAcademicosGui.EmojiEvents
                "Avance de carrera" -> Icons.Filled.TrackChanges
                else -> null
            }
            if (icono != null) {
                IconoTematicoGui(icono, tamano = 26.dp, tamanoIcono = 16.dp)
                Spacer(Modifier.width(5.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio2)) {
                Text(titulo, style = TipografiaGui.etiqueta, color = scheme.onSurfaceVariant, minLines = 1)
                Text(valor, style = TipografiaGui.cifraEstadistica.copy(fontSize = EstiloGui.texto16), fontWeight = FontWeight.Bold, color = scheme.onSurface)
            }
        }
    }
}



// ========================================================================
// MÓDULO DE INFORMACIÓN DE IDIOMAS
// ========================================================================

@Composable
private fun DialogoInformacionIdioma(
    materia: Asignatura,
    viewModel: ControlV,
    onDismiss: () -> Unit
) {
    var modoEdicion by remember { mutableStateOf(false) }

    if (!modoEdicion) {
        val scheme = MaterialTheme.colorScheme
        val aprobada = materia.aprobo()
        val colorEstado = if (aprobada) AprobadoColor else scheme.primary

        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.90f)
                    .wrapContentHeight(),
                shape = EstiloGui.radio28,
                color = scheme.surface,
                tonalElevation = 6.dp,
                shadowElevation = 16.dp,
                border = BorderStroke(1.dp, colorEstado.copy(alpha = 0.20f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // HERO HEADER: Icon Badge
                    Surface(
                        modifier = Modifier.size(56.dp),
                        shape = EstiloGui.radio18,
                        color = colorEstado.copy(alpha = 0.12f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Translate,
                                contentDescription = null,
                                tint = colorEstado,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // TITULO DE LA MATERIA (Nombre visible sólo aquí)
                    Text(
                        text = materia.nombre,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // CHIP DE ESTADO Y NOTA
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colorEstado.copy(alpha = 0.12f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio6)
                        ) {
                            Icon(
                                imageVector = if (aprobada) Icons.Filled.CheckCircle else IconosAcademicosGui.Description,
                                contentDescription = null,
                                tint = colorEstado,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (aprobada) "Aprobada · Nota ${materia.textoNota()}" else "Pendiente",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (aprobada) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.40f))
                    Spacer(modifier = Modifier.height(20.dp))

                    // GRILLA DE DETALLES (Sin repetir el nombre)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio10)
                    ) {
                        FichaInformacionTile(
                            etiqueta = "Código",
                            valor = materia.codigo,
                            modifier = Modifier.weight(1f)
                        )
                        FichaInformacionTile(
                            etiqueta = "Créditos",
                            valor = "${materia.creditos} CR",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio10)
                    ) {
                        FichaInformacionTile(
                            etiqueta = "Calificación",
                            valor = if (materia.nota > 0) materia.nota.toString() else (materia.notaEspecial ?: "Sin nota"),
                            modifier = Modifier.weight(1f)
                        )
                        FichaInformacionTile(
                            etiqueta = "Estado",
                            valor = if (aprobada) "Aprobado" else "En curso",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // BOTONES DE ACCIÓN
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio10),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, scheme.outlineVariant)
                        ) {
                            Text(
                                text = "Cerrar",
                                color = scheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Button(
                            onClick = { modoEdicion = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = colorEstado)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Editar",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // NOTA INFORMATIVA DE IDIOMAS
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = EstiloGui.radio14,
                        color = scheme.surfaceVariant.copy(alpha = 0.45f)
                    ) {
                        Row(
                            modifier = Modifier.padding(7.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio8)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = null,
                                tint = scheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Esta sección se denomina «Idiomas» (y no solo «Inglés»), ya que el requisito de grado consiste en cursar dos niveles de un idioma extranjero. Aunque habitualmente se cursa inglés, asignaturas como francés, alemán, portugués o italiano también son plenamente válidas.",
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSurfaceVariant,
                                lineHeight = MaterialTheme.typography.labelSmall.lineHeight
                            )
                        }
                    }
                }
            }
        }
    } else {
        DialogoEditarIdioma(
            materia = materia,
            viewModel = viewModel,
            onDismiss = onDismiss
        )
    }
}

@Composable
private fun FichaInformacionTile(
    etiqueta: String,
    valor: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = EstiloGui.radio16,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = EstiloGui.borde(MaterialTheme.colorScheme.outlineVariant, 0.35f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio3)
        ) {
            Text(
                text = etiqueta.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = valor,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ========================================================================
// MÓDULO DE EDICIÓN DE IDIOMAS
// ========================================================================

@Composable
private fun DialogoEditarIdioma(
    materia: Asignatura,
    viewModel: ControlV,
    onDismiss: () -> Unit
) {
    var codigoTexto by remember(materia.codigo) {
        mutableStateOf(materia.codigo)
    }

    var semestreTexto by remember(materia.semestre) {
        mutableStateOf(materia.textoSemestre())
    }

    var notaTexto by remember(materia.nota) {
        mutableStateOf(
            if (materia.nota > 0) materia.nota.toString() else ""
        )
    }
    var errorNota by remember(materia.codigo) { mutableStateOf<String?>(null) }

    var notaEspecialSeleccionada by remember(materia.notaEspecial) {
        mutableStateOf(materia.notaEspecial)
    }

    DialogoTematicoGui(
        onDismissRequest = onDismiss,
        shape = EstiloGui.radio24,

        title = {
            Text(
                text = "Editar asignatura",
                fontWeight = FontWeight.Bold
            )
        },

        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = materia.nombre,
                    onValueChange = {},
                    label = { Text("Nombre") },
                    enabled = false,
                    shape = EstiloGui.radio14,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = codigoTexto,
                    onValueChange = { codigoTexto = it },
                    label = { Text("Código") },
                    shape = EstiloGui.radio14,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = semestreTexto,
                    onValueChange = { semestreTexto = it },
                    label = { Text("Semestre") },
                    shape = EstiloGui.radio14,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = notaTexto,
                    onValueChange = { input ->
                        notaTexto = input
                        errorNota = null
                        val mapeada = com.renea.psicologiauv.academico.interpretarMarcaEspecial(input)
                        if (mapeada != null) {
                            notaEspecialSeleccionada = mapeada
                            notaTexto = ""
                        } else if (input.isNotBlank()) {
                            notaEspecialSeleccionada = null
                        }
                    },
                    label = { Text("Nota") },
                    placeholder = {
                        Text(
                            notaEspecialSeleccionada
                                ?: materia.notaEspecial
                                ?: "-"
                        )
                    },
                    isError = errorNota != null,
                    supportingText = errorNota?.let { msg -> { Text(msg) } },
                    shape = EstiloGui.radio14,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Nota especial:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio8)
                ) {
                    listOf("C.U", "E.X", "A.P").forEach { marca ->
                        val seleccionada =
                            notaEspecialSeleccionada == marca

                        FilterChip(
                            selected = seleccionada,
                            onClick = {
                                if (seleccionada) {
                                    notaEspecialSeleccionada = null
                                } else {
                                    notaEspecialSeleccionada = marca
                                    notaTexto = ""
                                }
                            },
                            label = {
                                Text(
                                    text = marca,
                                    fontWeight =
                                        if (seleccionada)
                                            FontWeight.Bold
                                        else
                                            FontWeight.Normal
                                )
                            },
                            leadingIcon = if (seleccionada) {
                                @Composable {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else null
                        )
                    }
                }

                if (notaEspecialSeleccionada != null) {
                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = "Marcada como $notaEspecialSeleccionada (cuenta para créditos, no para promedio)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(Modifier.height(8.dp))

                OutlinedButton(
                    onClick = {
                        viewModel.editarMateria(materia, nota = 0f, marca = null, onGuardado = onDismiss)
                    },
                    shape = EstiloGui.radio14,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Reiniciar nota")
                }

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = materia.creditos.toString(),
                    onValueChange = {},
                    label = { Text("Créditos") },
                    enabled = false,
                    shape = EstiloGui.radio14,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },

        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        },

        confirmButton = {
            Button(
                shape = RoundedCornerShape(50),
                onClick = {
                    val nuevoSemestre = if (semestreTexto.trim() == "-") materia.semestre.takeIf { it <= 0 } ?: -1 else semestreTexto.toIntOrNull()
                    val codigoValido = codigoTexto.isNotBlank()
                    val resultadoNota = com.renea.psicologiauv.academico.interpretarEntradaNota(notaTexto, notaEspecialSeleccionada)

                    when {
                        resultadoNota is com.renea.psicologiauv.academico.ResultadoNotaEntrada.Invalida -> {
                            errorNota = resultadoNota.mensaje
                        }
                        nuevoSemestre != null && codigoValido -> {
                            val (notaFinal, marcaFinal) = when (resultadoNota) {
                                is com.renea.psicologiauv.academico.ResultadoNotaEntrada.Valida -> when (val c = resultadoNota.calificacion) {
                                    is com.renea.psicologiauv.model.NotaImportada.Numerica -> c.valor to null
                                    is com.renea.psicologiauv.model.NotaImportada.Especial -> 0f to c.marca
                                }
                                com.renea.psicologiauv.academico.ResultadoNotaEntrada.Vacia ->
                                    (if (materia.notaEspecial != null) 0f else materia.nota) to null
                                is com.renea.psicologiauv.academico.ResultadoNotaEntrada.Invalida -> return@Button
                            }
                            viewModel.editarMateria(
                                materia = materia,
                                semestre = nuevoSemestre,
                                nota = notaFinal,
                                marca = marcaFinal,
                                codigo = codigoTexto,
                                onGuardado = onDismiss
                            )
                        }
                    }
                }
            ) {
                Text("Guardar")
            }
        }
    )
}
