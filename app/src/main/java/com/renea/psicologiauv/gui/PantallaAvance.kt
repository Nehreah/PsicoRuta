@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.renea.psicologiauv.gui

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio12)
        ) {
            TarjetaHeroeProgreso(
                progreso = datos.avanceCarrera,
                creditosCursados = datos.creditosCursados,
                creditosCarrera = datos.creditosCarreraTotal,
                linea = programa.estudiante?.linea
            )

            TarjetaEstadisticasAcademicas(
                programa = programa,
                avances = datos.avances,
                onCambiarEstadoSemestre = { semestre, completado ->
                    viewModel.cambiarEstadoSemestre(semestre, completado)
                }
            )

            Spacer(modifier = Modifier.height(72.dp))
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
    linea: String? = null,
    consejos: List<String> = ConsejosCampus,
    intervaloMs: Long = 10_000L
) {
    val progresoAnimado by animateFloatAsState(
        targetValue = (progreso / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 900),
        label = "progresoCarrera"
    )

    val isDark = com.renea.psicologiauv.ui.theme.LocalControlTema.current.oscuro
    val controlTema = com.renea.psicologiauv.ui.theme.LocalControlTema.current
    val temaLinea = com.renea.psicologiauv.ui.theme.LocalTemaLinea.current
    val esOscuroNeutro = (isDark || controlTema.oscuro) && (controlTema.neutro || temaLinea.tipo == com.renea.psicologiauv.ui.theme.TipoLinea.NINGUNA)
    val colorAcento = MaterialTheme.colorScheme.primary
    val scheme = MaterialTheme.colorScheme
    val fondo = scheme.surface
    val colorTexto = scheme.onSurface
    val colorSubtexto = scheme.onSurfaceVariant
    val pistaProgreso = if (esOscuroNeutro) Color.White.copy(alpha = 0.22f) else if (isDark || controlTema.oscuro) colorAcento.copy(alpha = 0.22f) else colorAcento.copy(alpha = 0.14f)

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

    TarjetaGui(
        modifier = Modifier.fillMaxWidth(),
        shape = EstiloGui.radio20,
        colors = CardDefaults.cardColors(containerColor = fondo),
        elevation = EstiloGui.elevacion2(),
        border = EstiloGui.borde(scheme.outlineVariant, 0.35f)
    ) {
        Box(Modifier.fillMaxWidth().ondasGui(colorAcento)) {
            
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                AnilloProgreso(progresoAnimado, 112.dp, 9.dp, pistaProgreso, colorAcento) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${formatearPorcentajeExacto(progreso)}%", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = colorTexto)
                        Text("Avance\nde carrera", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, color = colorSubtexto)
                    }
                }
                Spacer(Modifier.width(12.dp))
                Box(Modifier.height(96.dp).width(1.dp).background(scheme.outlineVariant))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio8)) {
                    Text("Créditos de carrera", style = MaterialTheme.typography.titleSmall, color = colorTexto)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("$creditosCursados", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = colorTexto)
                        Spacer(Modifier.width(5.dp))
                        Text("/ $creditosCarrera cr.", style = MaterialTheme.typography.bodySmall, color = colorSubtexto)
                    }
                    BarraAvance(progresoAnimado, colorAcento, pistaProgreso)
                }
            }
        }
    }
    TarjetaGui(Modifier.fillMaxWidth(), shape = EstiloGui.radio16, colors = CardDefaults.cardColors(containerColor = fondo), elevation = EstiloGui.elevacion1()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconoAvance(IconosAcademicosGui.Psychology, colorAcento)
            Spacer(Modifier.width(9.dp))
            Crossfade(targetState = ordenConsejos.getOrElse(indiceConsejo) { consejos.firstOrNull().orEmpty() }, label = "consejoRotativoHero", modifier = Modifier.weight(1f)) { consejo ->
                Text(buildAnnotatedString { withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("Consejo: ") }; append(consejo) }, style = MaterialTheme.typography.bodySmall, color = colorTexto)
            }
        }
    }
}

@Composable
private fun IconoAvance(icono: ImageVector, color: Color = MaterialTheme.colorScheme.primary) {
    IconoGui(icono, color, 34.dp, 20.dp)
}

@Composable
private fun BarraAvance(progreso: Float, color: Color, pista: Color) {
    Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)).background(pista)) {
        Box(Modifier.fillMaxWidth(progreso.coerceIn(0f, 1f)).fillMaxHeight().background(color, RoundedCornerShape(50)))
    }
}

// ========================================================================
// ANILLO DE PROGRESO REUTILIZABLE
// ========================================================================

@Composable
private fun AnilloProgreso(
    progreso: Float,
    diametro: androidx.compose.ui.unit.Dp,
    grosor: androidx.compose.ui.unit.Dp,
    colorFondo: Color,
    colorProgreso: Color,
    contenido: @Composable () -> Unit
) {
    Box(
        modifier = Modifier.size(diametro),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val grosorPx = grosor.toPx()
            val diametroDibujo = size.minDimension - grosorPx
            val izquierda = (size.width - diametroDibujo) / 2f
            val arriba = (size.height - diametroDibujo) / 2f

            dibujarArcoProgreso(
                topLeft = Offset(izquierda, arriba),
                size = Size(diametroDibujo, diametroDibujo),
                grosor = grosorPx,
                anguloInicio = -90f,
                anguloBarridoTotal = 360f,
                progreso = progreso,
                colorFondo = colorFondo,
                colorProgreso = colorProgreso
            )
        }

        contenido()
    }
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
    val semestresCompletados = (1..10).count { programa.semestreCompletado(it) }
    val rojo = Color(0xFFC62828)
    val verde = Color(0xFF2E7D32)
    var semestreSeleccionado by remember { mutableStateOf<Int?>(null) }

    TarjetaGui(
        modifier = Modifier.fillMaxWidth(),
        shape = EstiloGui.radio20,
        colors = CardDefaults.cardColors(containerColor = scheme.surface),
        elevation = EstiloGui.elevacion2(),
        border = EstiloGui.borde(scheme.outlineVariant, 0.45f)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio8)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoGui(Icons.Filled.BarChart, scheme.primary, 26.dp, 16.dp)
                Spacer(Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Estadísticas académicas", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("Tu recorrido, resumen y desempeño", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = scheme.onSurfaceVariant)
                }
            }

            Text("Semestres", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                (1..10).forEach { semestre ->
                    val completo = programa.semestreCompletado(semestre)
                    val seleccionado = semestreSeleccionado == semestre
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 30.dp)
                            .semantics { stateDescription = when { completo -> "Completado"; semestre == programa.semestreEnCurso() -> "En curso"; else -> "Pendiente" } + if (seleccionado) ", seleccionado" else "" }
                            .clip(RoundedCornerShape(7.dp))
                            .clickable(role = Role.Button) {
                                semestreSeleccionado = if (seleccionado) null else semestre
                            },
                        shape = RoundedCornerShape(7.dp),
                        color = if (completo) verde else if (semestre == programa.semestreEnCurso()) scheme.primary else rojo,
                        contentColor = if (!completo && semestre == programa.semestreEnCurso()) scheme.onPrimary else contenidoSobreGui(if (completo) verde else rojo),
                        border = if (seleccionado || (!completo && semestre == programa.semestreEnCurso())) BorderStroke(2.dp, scheme.onSurface) else null
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = semestre.toString(),
                                modifier = Modifier.padding(vertical = 5.dp),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
            semestreSeleccionado?.let { semestre ->
                PanelSemestre(
                    programa = programa,
                    semestre = semestre,
                    verde = verde,
                    rojo = rojo,
                    onCambiarEstado = { onCambiarEstadoSemestre(semestre, it) }
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    Surface(Modifier.size(6.dp), shape = RoundedCornerShape(50), color = verde) {}
                    Text("Completado", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = scheme.onSurfaceVariant)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    Surface(Modifier.size(6.dp), shape = RoundedCornerShape(50), color = scheme.primary) {}
                    Text("En curso", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = scheme.onSurfaceVariant)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    Surface(Modifier.size(6.dp), shape = RoundedCornerShape(50), color = rojo) {}
                    Text("Pendiente", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = scheme.onSurfaceVariant)
                }
                Spacer(Modifier.weight(1f))
                Text("$semestresCompletados/10", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }

            HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.65f))

            Row(horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio8)) {
                EstadisticaMini(
                    titulo = "Promedio general",
                    valor = if (programa.promedioGeneral() > 0f) "%.2f".format(programa.promedioGeneral()) else "—",
                    modifier = Modifier.weight(1f),
                    destacado = true
                )
                EstadisticaMini(
                    titulo = "Nota más alta",
                    valor = notaMasAlta?.let { "%.1f".format(it) } ?: "—",
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio8)) {
                EstadisticaMini(
                    titulo = "Nota más baja",
                    valor = notaMasBaja?.let { "%.1f".format(it) } ?: "—",
                    modifier = Modifier.weight(1f)
                )
                EstadisticaMini(
                    titulo = "Asignaturas aprobadas",
                    valor = aprobadas.toString(),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio8)) {
                EstadisticaMini(
                    titulo = "Créditos aprobados",
                    valor = creditosAprobados.toString(),
                    modifier = Modifier.weight(1f)
                )
                EstadisticaMini(
                    titulo = "Avance de carrera",
                    valor = "${formatearPorcentajeExacto(programa.avanceCarrera())}%",
                    modifier = Modifier.weight(1f),
                    destacado = true
                )
            }

        }
    }
    TarjetaGui(Modifier.fillMaxWidth(), shape = EstiloGui.radio20, colors = CardDefaults.cardColors(containerColor = scheme.surface), elevation = EstiloGui.elevacion2(), border = EstiloGui.borde(scheme.outlineVariant, 0.35f)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio14)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoAvance(Icons.Filled.Layers)
                Spacer(Modifier.width(9.dp))
                Text("Avance por área", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            avances.forEach { (area, porcentaje) ->
                Column(verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio5)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(area, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        Spacer(Modifier.width(8.dp))
                        Text("${porcentaje.toInt().coerceIn(0, 100)}%", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                    BarraAvance(porcentaje / 100f, if (porcentaje >= 100f) verde else scheme.primary, scheme.primary.copy(alpha = 0.14f))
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
            modifier = Modifier.fillMaxWidth().padding(12.dp),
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
                    color = if (completo) verde else rojo,
                    contentColor = contenidoSobreGui(if (completo) verde else rojo)
                ) {
                    Text(
                        text = if (completo) "Completado" else "Pendiente",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio8)) {
                EstadisticaMini(
                    titulo = "Promedio del semestre",
                    valor = if (promedio > 0f) "%.2f".format(promedio) else "—",
                    modifier = Modifier.weight(1f),
                    destacado = true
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
    modifier: Modifier = Modifier,
    destacado: Boolean = false
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(13.dp),
        color = scheme.primary.copy(alpha = 0.045f),
        border = EstiloGui.borde(scheme.outlineVariant, 0.35f)
    ) {
        Row(Modifier.fillMaxWidth().padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
            IconoGui(when (titulo) {
                "Promedio general" -> IconosAcademicosGui.School
                "Nota más alta" -> IconosAcademicosGui.Star
                "Nota más baja" -> Icons.Filled.KeyboardArrowDown
                "Asignaturas aprobadas" -> Icons.Filled.Layers
                "Créditos aprobados" -> IconosAcademicosGui.EmojiEvents
                else -> Icons.Filled.TrackChanges
            }, scheme.primary, 25.dp, 15.dp)
            Spacer(Modifier.width(5.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio2)) {
                Text(titulo, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 12.sp), color = scheme.onSurfaceVariant, minLines = 1)
                Text(valor, style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, lineHeight = 21.sp), fontWeight = FontWeight.ExtraBold, color = if (destacado) scheme.primary else scheme.onSurface)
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
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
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
                            modifier = Modifier.padding(10.dp),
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
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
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
        mutableStateOf(materia.semestre.toString())
    }

    var notaTexto by remember(materia.nota) {
        mutableStateOf(
            if (materia.nota > 0) materia.nota.toString() else ""
        )
    }

    var notaEspecialSeleccionada by remember(materia.notaEspecial) {
        mutableStateOf(materia.notaEspecial)
    }

    AlertDialog(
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
                        val upper = input.trim().uppercase()

                        if (upper in listOf("C.U", "CU", "E.X", "EX", "A.P", "AP")) {
                            val mapeada = when (upper) {
                                "CU", "C.U" -> "C.U"
                                "EX", "E.X" -> "E.X"
                                "AP", "A.P" -> "A.P"
                                else -> upper
                            }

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
                    val nuevoSemestre = semestreTexto.toIntOrNull()
                    val nuevaNota = notaTexto.toFloatOrNull()
                    val codigoValido = codigoTexto.isNotBlank()

                    if (nuevoSemestre != null && codigoValido) {
                        val nota = nuevaNota
                            ?: if (notaTexto.isBlank() && materia.notaEspecial != null) 0f else materia.nota
                        viewModel.editarMateria(
                            materia = materia,
                            semestre = nuevoSemestre,
                            nota = nota,
                            marca = notaEspecialSeleccionada,
                            codigo = codigoTexto,
                            onGuardado = onDismiss
                        )
                    }
                }
            ) {
                Text("Guardar")
            }
        }
    )
}
