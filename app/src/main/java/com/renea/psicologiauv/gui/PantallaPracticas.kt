package com.renea.psicologiauv.gui

import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Check
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CorporateFare
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

import com.renea.psicologiauv.model.Asignatura
import com.renea.psicologiauv.model.AvanceLineaProfesional
import com.renea.psicologiauv.model.ProgramaM
import com.renea.psicologiauv.ui.theme.AprobadoColor

// ========================================================================
// 7. PRÁCTICAS - requisitos y líneas de profundización profesional
// ========================================================================
//
// REDISEÑO VISUAL
// ----------------
// - Los indicadores de créditos (semicírculos) ahora animan su avance y
//   llevan un ícono, en vez de aparecer estáticos.
// - Los 4 requisitos de asignatura (Ética, Diagnóstico, Fundamentación
//   I/II) pasan de cajas sólidas de color a tarjetas con ícono, en la
//   misma línea visual que los cajones de Idiomas de PantallaAvance.
// - Los 4 cajones de línea profesional (Social, Organizacional,
//   Educativa, Clínica/NeuroClínica) llevan ahora un ícono por línea.
// - Las tarjetas de nivel (I/II/III) de la línea seleccionada se
//   redondearon y llevan un ícono de estado en vez de solo color de
//   texto para la nota.
//
// OPTIMIZACIÓN
// ------------
// Los créditos de la línea seleccionada, los créditos de
// profesionalización, las líneas faltantes, el avance de las 4 líneas
// y las materias de la línea seleccionada se recalculaban en CADA
// recomposición (incluyendo las producidas por las animaciones de los
// semicírculos). Ahora viven en un solo `remember(programa,
// otraLineaSeleccionada) { ... }` (ver [DatosPracticas]), así que solo
// se recalculan cuando el programa o la línea seleccionada realmente
// cambian.

@Composable
fun PantallaPracticas(
    modifier: Modifier = Modifier,
    programa: ProgramaM,
    viewModel: ControlV? = null
) {
    // ================================================================
    // ESTADO ORIGINAL: se conserva
    // ================================================================
    // Vista previa local: siempre parte de la línea principal del perfil y
    // se reinicia al volver a entrar; cambiarla aquí no altera el perfil.
    var otraLineaSeleccionada by remember(programa.estudiante?.linea) {
        mutableStateOf(programa.estudiante?.linea?.takeIf { it != "No" })
    }

    // ================================================================
    // DATOS ORIGINALES: se conserva
    // ================================================================
    var expandidoRequisitos by remember { mutableStateOf(false) }
    var materiaSeleccionada by remember { mutableStateOf<Asignatura?>(null) }
    var indicadorExpandido by remember { mutableStateOf<String?>(null) }
    var moduloInformacion by remember { mutableStateOf<String?>(null) }

    val datos = remember(programa, otraLineaSeleccionada) {
        calcularDatosPracticas(programa, otraLineaSeleccionada)
    }

    val asignaturasEstudiante = programa.estudiante?.asignaturas.orEmpty()
    val materiasElectivas = materiasElectivasPracticas(programa)

    val scheme = MaterialTheme.colorScheme
    val primary = scheme.primary
    val text = scheme.onSurface
    val outline = scheme.outlineVariant

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio6)
        ) {
            TituloRuta("Estado y requisitos")
            val basicas = listOf(programa.requisitosPracticasEtica(), programa.requisitosPracticasDiagnostico(),
                programa.requisitosPracticasFundamentacionI(), programa.requisitosPracticasFundamentacionII()).count { it }
            val grupos = listOf(basicas == 4, programa.creditosDeProfesionalizacion() >= programa.creditosProfesionales,
                programa.contarRequisitosAprobadosPracticas() - basicas == 4,
                programa.estadosElectivasPensum().count { it } >= 4).count { it }
            val cumpleTodo = programa.requisitosInicioPracticasCompletos(otraLineaSeleccionada)
            ResumenEvaluacionPracticasGui(
                grupos = grupos,
                texto = resumenPracticasRuta(programa, otraLineaSeleccionada),
                completo = cumpleTodo,
                materias = datos.materiasLinea,
                onMateriaClick = { materiaSeleccionada = it }
            )
            Text("Requisitos generales", style = MaterialTheme.typography.titleLarge)

            // ================================================================
            // ASIGNATURAS NECESARIAS — lista compacta y editable
            // ================================================================
            var expandidoBasicas by rememberSaveable { mutableStateOf(false) }
            ModuloEvaluacionPracticasGui(
                titulo = "Asignaturas básicas",
                icono = IconosAcademicosGui.School,
                cumple = programa.requisitosPracticasEtica() && programa.requisitosPracticasDiagnostico() && programa.requisitosPracticasFundamentacionI() && programa.requisitosPracticasFundamentacionII(),
                detalle = "$basicas de 4", abierto = expandidoBasicas,
                onToggle = { expandidoBasicas = !expandidoBasicas },
                onInfo = { moduloInformacion = "Asignaturas básicas" }
            ) {
                val requisitos = listOf(
                    Triple("Ética del ejercicio profesional", programa.requisitosPracticasEtica(), asignaturasEstudiante.find { it.codigo == "402203M" }),
                    Triple("Eval. y Diagnóstico Psicológico", programa.requisitosPracticasDiagnostico(), asignaturasEstudiante.find { it.codigo == "402204M" }),
                    Triple("Práctica de fund. profesional I", programa.requisitosPracticasFundamentacionI(), asignaturasEstudiante.find { it.codigo == "402212M" }),
                    Triple("Práctica de fund. profesional II", programa.requisitosPracticasFundamentacionII(), asignaturasEstudiante.find { it.codigo == "402221M" })
                )

                requisitos.forEach { (nombre, cumple, materia) ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (materia != null) Modifier.clickable { materiaSeleccionada = materia } else Modifier),
                        color = scheme.surfaceContainerLow,
                        shape = EstiloGui.radio10
                    ) {
                        Row(
                            modifier = Modifier.heightIn(min = 48.dp).padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (cumple) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                contentDescription = if (cumple) "Cumple" else "No cumple",
                                tint = if (cumple) tintaRuta(0) else tintaRuta(2),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = nombre,
                                style = MaterialTheme.typography.bodySmall,
                                color = text,
                                modifier = Modifier.weight(1f)
                            )
                            if (materia != null) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "Editar asignatura",
                                    tint = primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // ================================================================
            // RESUMEN DE PROFESIONALIZACIÓN
            // ================================================================
            CirculosProfesionalizacionPracticas(
                titulo = "Asignaturas de profesionalización",
                creditos = datos.creditosProfesionales,
                creditosTotales = programa.creditosProfesionales,
                unidades = 9,
                onBarClick = { indicadorExpandido = "PROFESIONALES" },
                onInfoClick = { moduloInformacion = "Asignaturas de profesionalización" }
            )

            IndicadoresLineasProfesionalesPracticas(
                avanceLineas = datos.avanceLineas,
                materiasPorLinea = mapOf(
                    "Social" to programa.asignaturasDeLinea("Social").firstOrNull(),
                    "Organizacional" to programa.asignaturasDeLinea("Organizacional").firstOrNull(),
                    "Educativa" to programa.asignaturasDeLinea("Educativa").firstOrNull(),
                    "Clínica" to programa.asignaturasDeLinea("Clínica").firstOrNull()
                ),
                onMateriaClick = { materia -> materiaSeleccionada = materia },
                onInfoClick = { moduloInformacion = "Líneas profesionales" }
            )

            CirculosElectivasPracticas(
                estadosComplementarias = programa.estadosElectivasComplementarias(),
                estadosProfesionales = programa.estadosElectivasPensum().drop(2).take(4),
                materias = materiasElectivas,
                onMateriaClick = { materia -> materiaSeleccionada = materia },
                onInfoClick = { moduloInformacion = "Asignaturas electivas" }
            )


            SelectorLineasPracticasGui(
                lineaSeleccionada = otraLineaSeleccionada,
                materias = datos.materiasLinea,
                onSeleccionarLinea = { otraLineaSeleccionada = it },
                onInfo = { moduloInformacion = "Líneas de prácticas" },
                onMateriaClick = { materiaSeleccionada = it }
            )

            Spacer(modifier = Modifier.height(16.dp))
        } // end Column
    } // end Box

    moduloInformacion?.let { modulo ->
        val descripcion = when (modulo) {
            "Asignaturas básicas", "Asignaturas necesarias" -> "Asignaturas del ciclo básico indispensables para iniciar las prácticas profesionales supervisadas."
            "Asignaturas de profesionalización", "Profesionalización" -> "Las asignaturas de profesionalización son aquellas que pertenecen a las cuatro líneas profesionales: Educativa, Social, Organizacional o Clínica/Neuropsicología. El número total acumulado de créditos aprobados en estas asignaturas debe ser de al menos 27 créditos académicos."
            "Líneas profesionales" -> "Además del requisito de aprobar 27 créditos de profesionalización, es necesario aprobar al menos un nivel de cada línea profesional. Recordatorio: Clínica y Neuropsicología cuentan como una sola línea para este requisito general, por lo que cursar al menos un nivel de cualquiera de las dos se considera válido para cumplirlo."
            "Asignaturas electivas", "Electivas" -> "Asignaturas electivas complementarias y profesionales. Para la candidatura a prácticas se consideran como electivas profesionales: «Problemas actuales del individuo en la sociedad» y tres electivas adicionales a elección del estudiante. Las electivas complementarias abarcan actividades y asignaturas formativas que no pertenecen necesariamente al plan de estudios propio de Psicología (por ejemplo: baile, teatro, cine, etc.)."
            "Líneas de prácticas" -> "Para optar a la candidatura debes aprobar los niveles I, II y III de la línea específica que elegiste para tus prácticas. En este requisito, Clínica y Neuropsicología son independientes (únicamente cuentan como una sola frente al requisito general de líneas profesionales): completar una no homologa ni reemplaza los niveles de la otra."
            else -> "Información del módulo $modulo."
        }
        Dialog(
            onDismissRequest = { moduloInformacion = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(0.92f).wrapContentHeight(),
                shape = EstiloGui.radio24,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                shadowElevation = 20.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio12)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(modulo, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        IconButton(onClick = { moduloInformacion = null }) {
                            Icon(Icons.Filled.Close, contentDescription = "Cerrar información")
                        }
                    }
                    Text(descripcion, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Button(onClick = { moduloInformacion = null }, modifier = Modifier.fillMaxWidth()) {
                        Text("Entendido")
                    }
                }
            }
        }
    }

    // ================================================================
    // DIÁLOGO CENTRADO: detalle de asignaturas al clickear semicírculo

    // ================================================================
    if (indicadorExpandido != null) {
        val asignaturasEstudiante = programa.estudiante?.asignaturas.orEmpty()

        val (tituloBanner, materiasBanner) = when (indicadorExpandido) {
            "LINEA" -> {
                val nombreLinea = otraLineaSeleccionada ?: "Ninguna"
                "Línea $nombreLinea" to programa.asignaturasDeLinea(otraLineaSeleccionada)
            }
            "PROFESIONALES" -> {
                "Asignaturas profesionales" to materiasProfesionalizacionGui(programa)
            }
            "COMPLEMENTARIAS" -> {
                "Electivas complementarias" to asignaturasEstudiante.filter {
                    it.componente.contains("Electiva complementaria", ignoreCase = true)
                }
            }
            "ELECTIVAS_PROF" -> {
                "Electivas profesionales" to asignaturasEstudiante.filter {
                    it.componente.contains("Electiva profesional", ignoreCase = true)
                }
            }
            else -> "" to emptyList()
        }

        Dialog(
            onDismissRequest = { indicadorExpandido = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .wrapContentHeight(),
                shape = EstiloGui.radio28,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                shadowElevation = 24.dp
            ) {
                PanelAsignaturas(
                    titulo = tituloBanner,
                    materias = materiasBanner,
                    onMateriaClick = { materia ->
                        indicadorExpandido = null
                        materiaSeleccionada = materia
                    },
                    onCerrar = { indicadorExpandido = null }
                )
            }
        }
    }

    if (materiaSeleccionada != null) {
        DialogoInformacionMateria(
            materia = materiaSeleccionada!!,
            viewModel = viewModel,
            onDismiss = { materiaSeleccionada = null }
        )
    }
}


/** Una unidad visual conserva la fracción de crédito y el clic de su contenedor. */
@Composable
private fun CirculoRequisitoGui(progreso: Float, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val fraccion = fraccionVisual(progreso)
    Box(modifier.aspectRatio(1f), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val trazo = 1.5.dp.toPx()
            val radio = (size.minDimension - trazo) / 2f
            if (radio > 0f) {
                if (fraccion >= 1f) drawCircle(c.primary, radio)
                else {
                    if (fraccion > 0f) drawArc(c.primary, -90f, 360f * fraccion, true,
                        topLeft = Offset(center.x - radio, center.y - radio),
                        size = Size(radio * 2, radio * 2))
                    drawCircle(c.primary, radio, style = Stroke(trazo))
                }
            }
        }
        if (fraccion >= 1f) {
            Icon(Icons.Filled.Check, null, Modifier.fillMaxSize(.63f), tint = c.onPrimary)
        }
    }
}

@Composable
private fun ResumenEvaluacionPracticasGui(grupos: Int, texto: String, completo: Boolean,
    materias: List<Asignatura>, onMateriaClick: (Asignatura) -> Unit) {
    val c = MaterialTheme.colorScheme
    val niveles = remember(materias) { nivelesPracticasPorNombre(materias) { it.nombre } }
    val aprobados = niveles.count { it?.aprobo() == true }
    val verde = tintaRuta(0)
    Surface(Modifier.fillMaxWidth(), shape = EstiloGui.radio20,
        color = androidx.compose.ui.graphics.lerp(c.surface, c.primaryContainer, .45f)) {
        BoxWithConstraints(Modifier.fillMaxWidth().padding(12.dp)) {
            val apilado = maxWidth < 300.dp || LocalDensity.current.fontScale > 1.2f
            val resumen: @Composable (Modifier) -> Unit = { m ->
                Column(m, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(if (completo) "COMPLETO" else "EN PROCESO",
                        style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold,
                        color = tintaRuta(if (completo) 0 else 2))
                    Text("Grupos completos", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(texto, style = MaterialTheme.typography.bodySmall)
                }
            }
            val indicadores: @Composable (Modifier) -> Unit = { m ->
                Column(m, horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Box(Modifier.widthIn(max = 100.dp).fillMaxWidth().aspectRatio(1f),
                        contentAlignment = Alignment.Center) {
                        Canvas(Modifier.fillMaxSize().padding(2.dp)) {
                            val trazo = size.minDimension * .17f
                            val margen = trazo / 2
                            repeat(4) { i ->
                                drawArc(
                                    color = if (i < grupos) c.primary else c.primary.copy(alpha = .16f),
                                    startAngle = -90f + i * 90f + 1.5f, sweepAngle = 87f,
                                    useCenter = false, topLeft = Offset(margen, margen),
                                    size = Size(size.width - trazo, size.height - trazo),
                                    style = Stroke(trazo, cap = StrokeCap.Butt)
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$grupos/4", style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold)
                            Text("Grupos", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Row(Modifier.fillMaxWidth()) {
                        niveles.forEachIndexed { i, materia ->
                            val listo = materia?.aprobo() == true
                            Column(Modifier.weight(1f).heightIn(min = 44.dp)
                                .clickable(enabled = materia != null, role = Role.Button) { materia?.let(onMateriaClick) }
                                .semantics { stateDescription = if (listo) "Aprobado" else "Pendiente" },
                                horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(Modifier.fillMaxWidth().height(24.dp), contentAlignment = Alignment.Center) {
                                    Canvas(Modifier.fillMaxSize()) {
                                        val radio = 8.dp.toPx()
                                        val grosor = 1.5.dp.toPx()
                                        if (i > 0) drawLine(
                                            if (listo && niveles[i - 1]?.aprobo() == true) verde else c.outline,
                                            Offset(0f, center.y), Offset(center.x - radio, center.y), grosor)
                                        if (i < niveles.lastIndex) drawLine(
                                            if (listo && niveles[i + 1]?.aprobo() == true) verde else c.outline,
                                            Offset(center.x + radio, center.y), Offset(size.width, center.y), grosor)
                                    }
                                    Surface(Modifier.size(16.dp), shape = CircleShape,
                                        color = if (listo) verde else c.surfaceContainer,
                                        border = BorderStroke(1.5.dp, if (listo) verde else c.outline)) {
                                        if (listo) Icon(Icons.Filled.Check, null, Modifier.padding(2.dp), tint = contenidoSobreGui(verde))
                                    }
                                }
                                Text(listOf("I", "II", "III")[i], style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    Text("Prácticas · $aprobados/3 niveles", style = MaterialTheme.typography.labelSmall,
                        textAlign = TextAlign.Center, color = c.onSurfaceVariant)
                }
            }
            if (apilado) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    resumen(Modifier.fillMaxWidth())
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        indicadores(Modifier.widthIn(max = 170.dp).fillMaxWidth())
                    }
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    resumen(Modifier.weight(.60f))
                    VerticalDivider(Modifier.height(120.dp), color = c.outlineVariant)
                    indicadores(Modifier.weight(.40f))
                }
            }
        }
    }
}

@Composable
private fun IndicadoresLineasProfesionalesPracticas(
    avanceLineas: Map<String, AvanceLineaProfesional>,
    materiasPorLinea: Map<String, Asignatura?>,
    onMateriaClick: (Asignatura) -> Unit,
    onInfoClick: () -> Unit
) {
    var expandido by rememberSaveable { mutableStateOf(false) }
    val scheme = MaterialTheme.colorScheme
    val lineas = listOf(
        "Social",
        "Organizacional",
        "Educativa",
        "Clínica"
    )

    ModuloEvaluacionPracticasGui(
        titulo = "Líneas profesionales", icono = IconosAcademicosGui.Groups,
        cumple = lineas.all { avanceLineas.containsKey(if (it == "Clínica") "Clínica/NeuroClínica" else it) },
        mostrarEstadoAbierto = true,
        abierto = expandido, onToggle = { expandido = !expandido }, onInfo = onInfoClick
    ) {
        @OptIn(ExperimentalLayoutApi::class)
        @Composable
        fun IndicadoresLineas() {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                lineas.forEach { linea ->
                    val claveAvance = if (linea == "Clínica") "Clínica/NeuroClínica" else linea
                    val cursada = avanceLineas.containsKey(claveAvance)
                    val materia = materiasPorLinea[linea]
                    Row(
                        modifier = Modifier.heightIn(min = 48.dp)
                            .then(if (materia != null) Modifier.clickable(role = Role.Button) { onMateriaClick(materia) } else Modifier)
                            .semantics { stateDescription = if (cursada) "Cumple" else "Pendiente" }
                            .padding(horizontal = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            if (cursada) Icons.Outlined.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (cursada) tintaRuta(0) else scheme.outline,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(linea, style = MaterialTheme.typography.labelSmall,
                            color = scheme.onSurface, maxLines = 1)
                    }
                }
            }
        }
        IndicadoresLineas()
    }
}

@Composable
private fun CirculosElectivasPracticas(
    estadosComplementarias: List<Boolean>,
    estadosProfesionales: List<Boolean>,
    materias: List<Asignatura?>,
    onMateriaClick: (Asignatura) -> Unit,
    onInfoClick: () -> Unit
) {
    var expandido by rememberSaveable { mutableStateOf(false) }
    val scheme = MaterialTheme.colorScheme
    val estados = (estadosComplementarias + estadosProfesionales).take(6).let { lista ->
        if (lista.size >= 6) lista else lista + List(6 - lista.size) { false }
    }
    val etiquetas = listOf("I", "II", "I", "II", "III", "IV")

    ModuloEvaluacionPracticasGui(
        titulo = "Asignaturas electivas", icono = IconosAcademicosGui.Description,
        cumple = estados.count { it } >= 4,
        mostrarEstadoAbierto = true,
        subtitulo = if (expandido) "${estados.count { it }} de 6 aprobadas" else null,
        abierto = expandido, onToggle = { expandido = !expandido }, onInfo = onInfoClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            @Composable
            fun GrupoElectivas(titulo: String, indices: IntRange, modifier: Modifier) {
                Column(modifier, horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(titulo, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center,
                        color = scheme.onSurfaceVariant)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        indices.forEach { index ->
                            val cursada = estados.getOrNull(index) == true
                            val materia = materias.getOrNull(index)
                            Column(
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                    .then(if (materia != null) Modifier.clickable(role = Role.Button) { onMateriaClick(materia) } else Modifier)
                                    .semantics { stateDescription = if (cursada) "Aprobada" else "Pendiente" },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                CirculoRequisitoGui(if (cursada) 1f else 0f, Modifier.widthIn(max = 26.dp).fillMaxWidth())
                                Text(etiquetas[index], style = MaterialTheme.typography.labelSmall,
                                    color = scheme.onSurface, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
            GrupoElectivas("Complementarias", 0..1, Modifier.weight(2f))
            VerticalDivider(Modifier.fillMaxHeight(), color = scheme.outlineVariant)
            GrupoElectivas("Profesionales", 2..5, Modifier.weight(4f))
        }

        Text(
            text = "Es posible iniciar prácticas debiendo hasta 2 asignaturas electivas",
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp, vertical = 2.dp),
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun CirculosProfesionalizacionPracticas(
    titulo: String,
    creditos: Int,
    creditosTotales: Int,
    unidades: Int,
    modifier: Modifier = Modifier,
    onBarClick: ((Int) -> Unit)? = null,
    onInfoClick: () -> Unit
) {
    var expandido by rememberSaveable { mutableStateOf(false) }
    val progreso = creditos.coerceIn(0, creditosTotales)
    val completo = creditos >= creditosTotales && creditosTotales > 0
    val creditosPorUnidad = if (creditosTotales == 27 && unidades == 9) 3 else 1

    ModuloEvaluacionPracticasGui(
        titulo = titulo, icono = IconosAcademicosGui.School,
        cumple = completo, detalle = "$progreso/$creditosTotales créditos", subtitulo = if (expandido) "${(progreso / creditosPorUnidad).coerceAtMost(unidades)} de $unidades asignaturas aprobadas" else null, modifier = modifier,
        abierto = expandido, onToggle = { expandido = !expandido }, onInfo = onInfoClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            repeat(unidades) { indice ->
                val fraccion = fraccionSegmento(progreso, indice, creditosPorUnidad)
                Box(
                    modifier = Modifier.weight(1f)
                        .then(if (onBarClick != null) Modifier.clickable(role = Role.Button,
                            onClickLabel = "Ver asignaturas profesionales") { onBarClick(indice) } else Modifier)
                        .semantics { stateDescription = when {
                            fraccion >= 1f -> "Unidad ${indice + 1} aprobada"
                            fraccion > 0f -> "Unidad ${indice + 1} parcialmente completada"
                            else -> "Unidad ${indice + 1} pendiente"
                        } }
                        .heightIn(min = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CirculoRequisitoGui(fraccion, Modifier.widthIn(max = 30.dp).fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun IndicadorCreditos(
    titulo: String,
    creditos: Int,
    total: Int,
    modifier: Modifier = Modifier,
    seleccionado: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val creditosSeguros = creditos.coerceIn(0, total)
    val progresoObjetivo =
        if (total > 0) creditosSeguros.toFloat() / total.toFloat() else 0f

    val progresoAnimado by animateFloatAsState(
        targetValue = progresoObjetivo,
        animationSpec = tween(durationMillis = 700),
        label = "progresoCreditos"
    )

    val completo = creditos >= total
    val scheme = MaterialTheme.colorScheme
    val colorIndicador = if (completo) AprobadoColor else scheme.primary

    TarjetaGui(
        modifier = if (onClick != null) modifier.heightIn(min = 104.dp).clickable { onClick() } else modifier.heightIn(min = 104.dp),
        shape = EstiloGui.radio18,
        colors = CardDefaults.cardColors(
            containerColor = if (seleccionado) scheme.primaryContainer.copy(alpha = 0.20f) else scheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (seleccionado) 4.dp else 2.dp),
        border = BorderStroke(
            width = if (seleccionado) 1.5.dp else 1.dp,
            color = if (seleccionado) colorIndicador else scheme.outlineVariant.copy(alpha = 0.40f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 9.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.onSurfaceVariant,
                    maxLines = 2,
                    lineHeight = MaterialTheme.typography.labelMedium.lineHeight
                )

                // SÚTIL SIMBOLO CLICKEABLE
                Text(
                    text = "Ver materias ›",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = scheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Semicírculo: 180°, no círculo completo.
            Box(
                modifier = Modifier
                    .width(72.dp)
                    .height(58.dp),
                contentAlignment = Alignment.Center
            ) {
                ArcoProgresoGui(
                    progreso = progresoAnimado,
                    modifier = Modifier.fillMaxSize(),
                    grosor = 6.dp,
                    semicirculo = true,
                    color = colorIndicador,
                    progresoSemantico = progresoObjetivo
                )

                Text(
                    text = "$creditosSeguros/$total",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = colorIndicador,
                    modifier = Modifier.padding(top = 17.dp)
                )
            }
        }
    }
}

// ========================================================================
// DATOS DERIVADOS DE PRÁCTICAS (cálculo centralizado y memoizado)
// ========================================================================

/**
 * Snapshot inmutable de todos los datos que la pantalla de Prácticas
 * necesita renderizar. La lógica de negocio vive en [ProgramaM];
 * esta data class solo es un contenedor de UI.
 */
private data class DatosPracticas(
    val creditosLineaSeleccionada: Int,
    val creditosProfesionales: Int,
    val todasLasLineasCursadas: Boolean,
    val avanceLineas: Map<String, AvanceLineaProfesional>,
    val materiasLinea: List<com.renea.psicologiauv.model.Asignatura>
)

private fun calcularDatosPracticas(
    programa: ProgramaM,
    otraLineaSeleccionada: String?
): DatosPracticas = DatosPracticas(
    creditosLineaSeleccionada = if (otraLineaSeleccionada != null)
        programa.creditosLineaProfesional(otraLineaSeleccionada) else 0,
    creditosProfesionales = programa.creditosDeProfesionalizacion(),
    todasLasLineasCursadas = programa.todasLasLineasCursadas(),
    avanceLineas = programa.avanceLineasProfundizacion(),
    materiasLinea = programa.asignaturasDeLinea(otraLineaSeleccionada)
)


// ========================================================================
// BANNER DE ESTADO (cumple / no cumple)
// ========================================================================

@Composable
private fun BannerEstado(texto: String, cumple: Boolean) {
    val scheme = MaterialTheme.colorScheme
    val color = if (cumple) tintaRuta(0) else tintaRuta(2)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = .72f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (cumple) {
                    Icons.Filled.CheckCircle
                } else {
                    Icons.Filled.HourglassEmpty
                },
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(16.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = texto,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = color
            )
        }
    }
}


// ========================================================================
// MÓDULO DE INFORMACIÓN Y EDICIÓN DE ASIGNATURAS
// ========================================================================

@Composable
private fun DialogoInformacionMateria(
    materia: Asignatura,
    viewModel: ControlV?,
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
                                imageVector = if (aprobada) Icons.Filled.CheckCircle else IconosAcademicosGui.School,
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
                            etiqueta = "Semestre",
                            valor = if (materia.semestre > 0 && materia.semestre != 99) "Semestre ${materia.semestre}" else "-",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio10)
                    ) {
                        FichaInformacionTile(
                            etiqueta = "Créditos",
                            valor = "${materia.creditos} CR",
                            modifier = Modifier.weight(1f)
                        )
                        FichaInformacionTile(
                            etiqueta = "Calificación",
                            valor = if (materia.nota > 0) materia.nota.toString() else (materia.notaEspecial ?: "Sin nota"),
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
                }
            }
        }
    } else {
        DialogoEditarMateria(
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

@Composable
private fun DialogoEditarMateria(
    materia: Asignatura,
    viewModel: ControlV?,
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
                    horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio6)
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
                                        imageVector = Icons.Filled.CheckCircle,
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
                        viewModel?.editarMateria(materia, nota = 0f, marca = null, onGuardado = onDismiss)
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
                        nuevoSemestre != null && codigoValido && viewModel != null -> {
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


// ========================================================================
// PANEL DE ASIGNATURAS (diálogo centrado al hacer clic en semicírculo)
// ========================================================================

@Composable
private fun PanelAsignaturas(
    titulo: String,
    materias: List<Asignatura>,
    onMateriaClick: (Asignatura) -> Unit,
    onCerrar: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val primary = scheme.primary

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio0)
    ) {
        // CABECERA
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Ícono decorativo
            Surface(
                modifier = Modifier.size(40.dp),
                shape = EstiloGui.radio12,
                color = primary.copy(alpha = 0.10f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = IconosAcademicosGui.School,
                        contentDescription = null,
                        tint = primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (materias.isEmpty()) "Sin asignaturas" else "${materias.size} asignaturas",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Botón X
            Surface(
                modifier = Modifier
                    .size(32.dp)
                    .clickable { onCerrar() },
                shape = RoundedCornerShape(50),
                color = scheme.onSurfaceVariant.copy(alpha = 0.10f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Cerrar",
                        tint = scheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.40f))
        Spacer(modifier = Modifier.height(16.dp))

        // LISTA DE MATERIAS
        if (materias.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio10)
                ) {
                    Surface(
                        modifier = Modifier.size(56.dp),
                        shape = EstiloGui.radio18,
                        color = scheme.surfaceVariant
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = IconosAcademicosGui.School,
                                contentDescription = null,
                                tint = scheme.onSurfaceVariant.copy(alpha = 0.50f),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Text(
                        text = "Sin asignaturas registradas",
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio10)
            ) {
                materias.forEach { materia ->
                    TarjetaMateriaBanner(
                        materia = materia,
                        onClick = { onMateriaClick(materia) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaMateriaBanner(
    materia: Asignatura,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val aprobada = materia.aprobo()
    val acento = if (aprobada) AprobadoColor else scheme.primary
    val fondoCard = if (aprobada)
        AprobadoColor.copy(alpha = 0.06f)
    else
        scheme.surfaceContainerLow

    TarjetaGui(
        modifier = Modifier
            .width(156.dp)
            .height(148.dp)
            .clickable(onClick = onClick),
        shape = EstiloGui.radio20,
        colors = CardDefaults.cardColors(containerColor = fondoCard),
        border = BorderStroke(1.dp, acento.copy(alpha = if (aprobada) 0.30f else 0.18f)),
        elevation = EstiloGui.elevacion0()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(0.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // ZONA SUPERIOR: indicador de estado + nombre
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 13.dp)
                    .padding(top = 13.dp),
                verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio6)
            ) {
                // PASTILLA DE ESTADO
                Surface(
                    shape = RoundedCornerShape(50),
                    color = acento.copy(alpha = 0.13f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio4)
                    ) {
                        if (aprobada) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = acento,
                                modifier = Modifier.size(10.dp)
                            )
                        }
                        Text(
                            text = if (aprobada) materia.textoNota() else "Pendiente",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (aprobada) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // NOMBRE — máximo 2 líneas, corte con ellipsis
                Text(
                    text = materia.nombre,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = MaterialTheme.typography.bodySmall.lineHeight
                )
            }

            // ZONA INFERIOR: créditos + botón editar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 13.dp)
                    .padding(bottom = 11.dp),
                verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio7)
            ) {
                // CRÉDITOS
                Text(
                    text = "${materia.creditos} créditos",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant
                )

                // BOTÓN EDITAR
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onClick),
                    shape = EstiloGui.radio10,
                    color = acento.copy(alpha = 0.12f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 7.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = null,
                            tint = acento,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Editar",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (aprobada) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}


@Composable
private fun IconoPracticas(icono: ImageVector, tamano: Int = 32) {
    IconoGui(icono, MaterialTheme.colorScheme.primary, tamano.dp, (tamano * .55f).dp)
}
