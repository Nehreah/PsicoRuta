package com.renea.psicologiauv.gui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.renea.psicologiauv.ui.theme.TipografiaGui
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.renea.psicologiauv.aplicacion.EstadoTareas
import com.renea.psicologiauv.aplicacion.fechaIso
import com.renea.psicologiauv.aplicacion.fechaValida
import com.renea.psicologiauv.model.AsignaturaHorario
import com.renea.psicologiauv.model.Tarea
import java.util.UUID

private fun AsignaturaHorario.claveAgenda(): String =
    if (codigo.isBlank()) "nombre:${nombreAsignatura.trim()}" else "codigo:${codigo.trim().uppercase()}"

@Composable
internal fun ModuloTareas(
    contexto: Context, viewModel: ControlV, horario: List<AsignaturaHorario>,
    claseInicial: AsignaturaHorario? = null, onClaseInicialConsumida: () -> Unit = {}
) {
    // El módulo inicia recogido y solo se despliega cuando el usuario lo solicita.
    var expandido by remember { mutableStateOf(false) } // Cerrado por defecto al abrir la pantalla.
    val agenda = viewModel.sesion.agenda
    val estado by agenda.estado.collectAsStateWithLifecycle()
    val tareas = (estado as? EstadoTareas.Disponible)?.tareas.orEmpty()
    val hoy = recordarDiaActual().value.fecha
    var asignaturaActiva by remember { mutableStateOf<AsignaturaHorario?>(claseInicial) }
    var tareaEditando by remember { mutableStateOf<Tarea?>(null) }
    var tareaPresentando by remember { mutableStateOf<Tarea?>(null) }
    var creando by remember { mutableStateOf(false) }
    var gestionandoAsignatura by remember { mutableStateOf<AsignaturaHorario?>(null) }
    var seleccionandoAsignatura by remember { mutableStateOf(false) }
    var incluirVencidas by remember { mutableStateOf(false) }
    LaunchedEffect(claseInicial) {
        if (claseInicial != null) {
            // Desde el horario se abre el gestor con todas las tareas de la asignatura,
            // incluidas las vencidas; no se fuerza directamente la creación.
            gestionandoAsignatura = claseInicial
            asignaturaActiva = null
            creando = false
            tareaEditando = null
            onClaseInicialConsumida()
        }
    }
    val delHorario = remember(horario) { horario.distinctBy { it.claveAgenda() } }
    val materiasConTareas = remember(tareas, delHorario) {
        tareas.map { tarea ->
            val registrada = AsignaturaHorario(tarea.codigoAsignatura, tarea.nombreAsignatura)
            val materia = delHorario.find { it.claveAgenda() == registrada.claveAgenda() }
                ?: delHorario.filter {
                    tarea.codigoAsignatura.isBlank() && it.nombreAsignatura.trim() == tarea.nombreAsignatura.trim()
                }.singleOrNull()
                ?: registrada
            materia to tarea
        }
    }
    val tareasPorClave = remember(materiasConTareas) {
        materiasConTareas.groupBy({ (materia, _) -> materia.claveAgenda() }, { (_, tarea) -> tarea })
    }
    val asignaturas = (delHorario + materiasConTareas.map { it.first })
        .distinctBy { it.claveAgenda() }.sortedBy { it.nombreAsignatura }

    TarjetaTematicaGui(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(6.dp), verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio8)) {
            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(EstiloGui.radio12).encabezadoDesplegableGui(expandido) { expandido = !expandido }.padding(3.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = EstiloGui.radio20, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)) { Box(Modifier.size(30.dp), contentAlignment = Alignment.Center) { Icon(Icons.Default.Description, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp)) } }
                Spacer(Modifier.width(6.dp))
                Column(Modifier.weight(1f)) { Text("Tareas", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold); Text(when (estado) {
                    EstadoTareas.Cargando -> "Cargando agenda…"
                    EstadoTareas.NoDisponible -> "Agenda no disponible"
                    else -> if (tareas.size == 1) "1 tarea guardada · ordenada por fecha" else "${tareas.size} tareas guardadas · ordenadas por fecha"
                }, style = TipografiaGui.secundario, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                Icon(if (expandido) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown, null)
            }
            ContenidoDesplegableGui(expandido, EstiloGui.espacio8) {
                if (estado == EstadoTareas.NoDisponible) {
                    Text("No se pudo cargar la agenda.")
                    TextButton(onClick = viewModel.sesion::reintentarAgenda) { Text("Reintentar") }
                } else if (estado == EstadoTareas.Cargando) {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                } else if (asignaturas.isEmpty()) {
                    Text("Importa tu horario para organizar las tareas por asignatura.",
                        style = TipografiaGui.cuerpo, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(8.dp))
                } else {
                    val grupos = remember(materiasConTareas, hoy, incluirVencidas) {
                        agruparAgendaGui(materiasConTareas, hoy, incluirVencidas,
                            fechaDe = { it.second.fecha }, fechaValida = ::fechaValida)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    OutlinedButton(onClick = { seleccionandoAsignatura = true },
                        modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Gestionar tareas por asignatura")
                    }
                    val cantidadVencidas = tareas.count { fechaValida(it.fecha) && it.fecha < hoy }
                    if (cantidadVencidas > 0) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("Mostrar vencidas ($cantidadVencidas)",
                                style = TipografiaGui.cuerpo, modifier = Modifier.weight(1f))
                            Switch(checked = incluirVencidas, onCheckedChange = { incluirVencidas = it },
                                modifier = Modifier.semantics { contentDescription = "Mostrar tareas vencidas" })
                        }
                    }
                    if (grupos.isEmpty()) Text("No hay tareas próximas.", style = TipografiaGui.cuerpo,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(8.dp))
                    else AgendaCronologicaGui(grupos, hoy) { materia, tarea ->
                        asignaturaActiva = materia
                        tareaPresentando = tarea
                        tareaEditando = null
                        creando = false
                    }
                }
            }
        }
    }
    if (seleccionandoAsignatura) {
        DialogoTematicoGui(
            onDismissRequest = { seleccionandoAsignatura = false },
            title = { Text("Elegir asignatura") },
            text = {
                Column(Modifier.fillMaxWidth().heightIn(max = 460.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    asignaturas.forEach { materia ->
                        val cantidad = tareasPorClave[materia.claveAgenda()].orEmpty().size
                        Surface(Modifier.fillMaxWidth().clickable {
                            seleccionandoAsignatura = false
                            gestionandoAsignatura = materia
                        }, shape = EstiloGui.radio12, color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                            Column(Modifier.padding(12.dp)) {
                                Text(materia.nombreAsignatura, style = TipografiaGui.tituloFila)
                                Text(if (cantidad == 1) "1 tarea guardada" else "$cantidad tareas guardadas",
                                    style = TipografiaGui.secundario, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { seleccionandoAsignatura = false }) { Text("Cerrar") } }
        )
    }

    gestionandoAsignatura?.let { materia ->
        val tareasMateria = tareasPorClave[materia.claveAgenda()].orEmpty().sortedBy { it.fecha }
        DialogoTematicoGui(
            onDismissRequest = { gestionandoAsignatura = null },
            title = { Text("Tareas · ${materia.nombreAsignatura}") },
            text = {
                Column(
                    Modifier.fillMaxWidth().heightIn(max = 460.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio8)
                ) {
                    Text("Aquí aparecen todas las tareas, incluidas las vencidas.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Button(enabled = estado is EstadoTareas.Disponible, onClick = {
                        asignaturaActiva = materia
                        creando = true
                        tareaEditando = null
                        gestionandoAsignatura = null
                    }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Agregar tarea")
                    }
                    if (tareasMateria.isEmpty()) {
                        Text("Todavía no hay tareas para esta asignatura.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else tareasMateria.forEach { tarea ->
                        val vencida = fechaValida(tarea.fecha) && tarea.fecha < hoy
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable {
                                asignaturaActiva = materia
                                tareaPresentando = tarea
                                tareaEditando = null
                                creando = false
                                gestionandoAsignatura = null
                            },
                            shape = EstiloGui.radio12,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio3)) {
                                    Text(tarea.nombre, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text(tarea.fecha, style = MaterialTheme.typography.labelMedium, color = if (vencida) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                                    if (vencida) Text("Fecha vencida", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                                    if (tarea.descripcion.isNotBlank()) Text(tarea.descripcion, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Ver o editar tarea")
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { gestionandoAsignatura = null }) { Text("Cerrar") } }
        )
    }

    tareaPresentando?.let { tarea ->
        val vencida = fechaValida(tarea.fecha) && tarea.fecha < hoy
        DialogoTematicoGui(
            onDismissRequest = { tareaPresentando = null },
            title = {
                Column(verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio5)) {
                    Text("DETALLE DE LA TAREA", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text(tarea.nombre, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    Modifier.fillMaxWidth().heightIn(max = 500.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio12)
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = EstiloGui.radio14,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio5)) {
                            Text("FECHA DE ENTREGA", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold)
                            Text(tarea.fecha, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.SemiBold)
                            if (vencida) Text("Esta fecha ya venció", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio6)) {
                        Text("Asignatura", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text(tarea.nombreAsignatura, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Column(verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio6)) {
                        Text("Descripción", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = EstiloGui.radio12,
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                tarea.descripcion.ifBlank { "No se ha añadido una descripción para esta tarea." },
                                modifier = Modifier.fillMaxWidth().padding(13.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Justify,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (tarea.companero.isNotBlank()) {
                        Column(verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio4)) {
                            Text("Trabajo en compañía", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            Text(tarea.companero, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    if (tarea.pdfUri.isNotBlank()) {
                        Surface(
                            shape = EstiloGui.radio10,
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Row(Modifier.fillMaxWidth().padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Description, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text("Documento adjunto", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                    Text("Hay un PDF asociado a esta tarea.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    tareaPresentando = null
                    tareaEditando = tarea
                    creando = false
                }) {
                    Text("Editar tarea")
                }
            },
            dismissButton = {
                TextButton(onClick = { tareaPresentando = null }) { Text("Cerrar") }
            },
            shape = EstiloGui.radio24
        )
    }

    if (asignaturaActiva != null && (creando || tareaEditando != null)) {
        val original = tareaEditando
        val cerrar = { creando = false; tareaEditando = null; asignaturaActiva = null }
        DialogoTarea(contexto, asignaturaActiva!!, original, creando, onDismiss = cerrar, onGuardar = { tarea ->
            viewModel.ejecutar("No se pudo guardar la tarea.") { agenda.guardar(tarea, original); cerrar() }
        }, onEliminar = { tarea ->
            viewModel.ejecutar("No se pudo eliminar la tarea.") { agenda.eliminar(tarea); cerrar() }
        })
    }
}

@Composable
private fun DialogoTarea(contexto: Context, asignatura: AsignaturaHorario, original: Tarea?, nueva: Boolean, onDismiss: () -> Unit, onGuardar: (Tarea) -> Unit, onEliminar: (Tarea) -> Unit) {
    var nombre by remember(original?.id) { mutableStateOf(original?.nombre ?: "") }
    var descripcion by remember(original?.id) { mutableStateOf(original?.descripcion ?: "") }
    var fecha by remember(original?.id) { mutableStateOf(original?.fecha ?: fechaIso()) }
    var companero by remember(original?.id) { mutableStateOf(original?.companero ?: "") }
    var pdfUri by remember(original?.id) { mutableStateOf(original?.pdfUri ?: "") }
    var errorAdjunto by remember { mutableStateOf(false) }
    val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            errorAdjunto = runCatching {
                contexto.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }.isFailure
            if (!errorAdjunto) pdfUri = uri.toString()
        }
    }
    DialogoTematicoGui(onDismissRequest = onDismiss, title = { Text(if (nueva) "Agregar tarea" else "Editar tarea") }, text = {
        Column(Modifier.heightIn(max = 520.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio8)) {
            Text(asignatura.nombreAsignatura, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            OutlinedTextField(nombre, { nombre = it }, modifier = Modifier.fillMaxWidth(), shape = EstiloGui.radio12, label = { Text("Nombre de la tarea") }, singleLine = true)
            OutlinedTextField(descripcion, { descripcion = it }, modifier = Modifier.fillMaxWidth(), shape = EstiloGui.radio12, label = { Text("Descripción") }, minLines = 2)
            OutlinedTextField(fecha, { fecha = it }, modifier = Modifier.fillMaxWidth(), shape = EstiloGui.radio12, label = { Text("Fecha (AAAA-MM-DD)") }, singleLine = true, supportingText = { Text("Usa el formato 2026-10-22") })
            OutlinedTextField(companero, { companero = it }, modifier = Modifier.fillMaxWidth(), shape = EstiloGui.radio12, label = { Text("Compañero (opcional)") }, singleLine = true)
            OutlinedButton(onClick = { pdfPicker.launch(arrayOf("application/pdf")) }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Description, null); Spacer(Modifier.width(6.dp)); Text(if (pdfUri.isBlank()) "Adjuntar PDF" else "Cambiar PDF adjunto") }
            if (pdfUri.isNotBlank()) Text("PDF adjunto", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
            if (errorAdjunto) Text("No se pudo conservar el acceso al PDF.", color = MaterialTheme.colorScheme.error)
        }
    }, confirmButton = { TextButton(enabled = nombre.isNotBlank() && fechaValida(fecha), onClick = {
        onGuardar(Tarea(original?.id ?: UUID.randomUUID().toString(), asignatura.codigo, asignatura.nombreAsignatura, nombre.trim(), descripcion.trim(), fecha.trim(), pdfUri, companero.trim()))
    }) { Text("Guardar") } }, dismissButton = {
        Row { if (original != null) TextButton(onClick = { onEliminar(original) }) { Icon(Icons.Default.Delete, null); Text("Eliminar") }; TextButton(onClick = onDismiss) { Text("Cancelar") } }
    })
}
