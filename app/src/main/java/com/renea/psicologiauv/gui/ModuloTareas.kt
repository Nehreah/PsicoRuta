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
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.renea.psicologiauv.gui.agenda.AgendaViewModel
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
    var expandido by rememberSaveable { mutableStateOf(false) } // Cerrado por defecto al abrir la pantalla.
    val agenda = viewModel.sesion.agenda
    val agendaVm = remember(agenda) { AgendaViewModel(agenda) }
    val estado by agendaVm.estadoTareas.collectAsStateWithLifecycle()
    val editorEstado by agendaVm.estadoEditor.collectAsStateWithLifecycle()
    val tareas = (estado as? EstadoTareas.Disponible)?.tareas.orEmpty()
    val hoy = recordarDiaActual().value.fecha
    var asignaturaActivaClave by rememberSaveable { mutableStateOf<String?>(claseInicial?.claveAgenda()) }
    var tareaEditandoId by rememberSaveable { mutableStateOf<String?>(null) }
    var tareaPresentandoId by rememberSaveable { mutableStateOf<String?>(null) }
    var creando by rememberSaveable { mutableStateOf(false) }
    var gestionandoClave by rememberSaveable { mutableStateOf<String?>(null) }
    var seleccionandoAsignatura by rememberSaveable { mutableStateOf(false) }
    var incluirVencidas by rememberSaveable { mutableStateOf(false) }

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

    val asignaturaActiva = asignaturaActivaClave?.let { clave -> asignaturas.firstOrNull { it.claveAgenda() == clave } }
    val gestionandoAsignatura = gestionandoClave?.let { clave -> asignaturas.firstOrNull { it.claveAgenda() == clave } }
    val tareaEditando = tareaEditandoId?.let { id -> tareas.firstOrNull { it.id == id } }
    val tareaPresentando = tareaPresentandoId?.let { id -> tareas.firstOrNull { it.id == id } }

    fun liberarPermisoSiHuerfano(uriTexto: String, tareaExcluidaId: String?) {
        if (uriTexto.isBlank()) return
        val enUsoPorOtra = tareas.any { it.id != tareaExcluidaId && it.pdfUri == uriTexto }
        if (!enUsoPorOtra) {
            runCatching {
                contexto.contentResolver.releasePersistableUriPermission(
                    Uri.parse(uriTexto),
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
        }
    }

    val selectorReemplazoDetalle = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        val actual = tareaPresentando ?: return@rememberLauncherForActivityResult
        if (uri != null) {
            val tomado = runCatching {
                contexto.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }.isSuccess
            if (tomado) {
                val uriNueva = uri.toString()
                val anterior = actual.pdfUri
                viewModel.ejecutar("No se pudo actualizar el PDF adjunto.", clave = "agenda") {
                    val actualizada = actual.copy(pdfUri = uriNueva)
                    agenda.guardar(actualizada, actual)
                    if (anterior != uriNueva) liberarPermisoSiHuerfano(anterior, actual.id)
                    tareaPresentandoId = actualizada.id
                }
            } else {
                viewModel.avisar("No se pudo conservar el acceso al PDF.")
            }
        }
    }
    LaunchedEffect(claseInicial) {
        if (claseInicial != null) {
            // Desde el horario se abre el gestor con todas las tareas de la asignatura,
            // incluidas las vencidas; no se fuerza directamente la creación.
            gestionandoClave = claseInicial.claveAgenda()
            asignaturaActivaClave = null
            creando = false
            tareaEditandoId = null
            onClaseInicialConsumida()
        }
    }
    LaunchedEffect(editorEstado.cerrarPendiente) {
        if (editorEstado.cerrarPendiente) {
            creando = false
            tareaEditandoId = null
            asignaturaActivaClave = null
            agendaVm.consumirCierre()
        }
    }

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
                        asignaturaActivaClave = materia.claveAgenda()
                        tareaPresentandoId = tarea.id
                        tareaEditandoId = null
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
                            gestionandoClave = materia.claveAgenda()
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
            onDismissRequest = { gestionandoClave = null },
            title = { Text("Tareas · ${materia.nombreAsignatura}") },
            text = {
                Column(
                    Modifier.fillMaxWidth().heightIn(max = 460.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio8)
                ) {
                    Text("Aquí aparecen todas las tareas, incluidas las vencidas.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Button(enabled = estado is EstadoTareas.Disponible, onClick = {
                        asignaturaActivaClave = materia.claveAgenda()
                        creando = true
                        tareaEditandoId = null
                        gestionandoClave = null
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
                                asignaturaActivaClave = materia.claveAgenda()
                                tareaPresentandoId = tarea.id
                                tareaEditandoId = null
                                creando = false
                                gestionandoClave = null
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
            confirmButton = { TextButton(onClick = { gestionandoClave = null }) { Text("Cerrar") } }
        )
    }

    tareaPresentando?.let { tarea ->
        val vencida = fechaValida(tarea.fecha) && tarea.fecha < hoy
        DialogoTematicoGui(
            onDismissRequest = { tareaPresentandoId = null },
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
                            Column(
                                Modifier.fillMaxWidth().padding(11.dp),
                                verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio6)
                            ) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Description, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                                    Spacer(Modifier.width(8.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text("Documento adjunto", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                        Text("Hay un PDF asociado a esta tarea.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio6)
                                ) {
                                    TextButton(onClick = {
                                        val abrir = Intent(Intent.ACTION_VIEW)
                                            .setDataAndType(Uri.parse(tarea.pdfUri), "application/pdf")
                                            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        if (runCatching { contexto.startActivity(abrir) }.isFailure) {
                                            viewModel.avisar("No se pudo abrir el PDF. Verifica que exista una app lectora o que el archivo siga disponible.")
                                        }
                                    }) { Text("Abrir") }
                                    TextButton(onClick = {
                                        selectorReemplazoDetalle.launch(arrayOf("application/pdf"))
                                    }) { Text("Reemplazar") }
                                    TextButton(onClick = {
                                        val anterior = tarea.pdfUri
                                        viewModel.ejecutar("No se pudo quitar el adjunto.", clave = "agenda") {
                                            val actualizada = tarea.copy(pdfUri = "")
                                            agenda.guardar(actualizada, tarea)
                                            liberarPermisoSiHuerfano(anterior, tarea.id)
                                            tareaPresentandoId = actualizada.id
                                        }
                                    }) { Text("Quitar") }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    tareaPresentandoId = null
                    tareaEditandoId = tarea.id
                    creando = false
                }) {
                    Text("Editar tarea")
                }
            },
            dismissButton = {
                TextButton(onClick = { tareaPresentandoId = null }) { Text("Cerrar") }
            },
            shape = EstiloGui.radio24
        )
    }

    if (asignaturaActiva != null && (creando || tareaEditando != null)) {
        val original = tareaEditando
        val cerrar = {
            if (!editorEstado.guardando) {
                agendaVm.limpiarError()
                creando = false
                tareaEditandoId = null
                asignaturaActivaClave = null
            }
        }
        DialogoTarea(
            contexto = contexto,
            asignatura = asignaturaActiva,
            original = original,
            nueva = creando,
            guardando = editorEstado.guardando,
            errorGuardado = editorEstado.error,
            onDismiss = cerrar,
            onGuardar = { tarea ->
                agendaVm.guardar(tarea, original) {
                    if (original != null && original.pdfUri.isNotBlank() && original.pdfUri != tarea.pdfUri) {
                        liberarPermisoSiHuerfano(original.pdfUri, tarea.id)
                    }
                }
            },
            onEliminar = { tarea ->
                agendaVm.eliminar(tarea) {
                    liberarPermisoSiHuerfano(tarea.pdfUri, tarea.id)
                }
            }
        )
    }
}

@Composable
private fun DialogoTarea(
    contexto: Context,
    asignatura: AsignaturaHorario,
    original: Tarea?,
    nueva: Boolean,
    guardando: Boolean,
    errorGuardado: String?,
    onDismiss: () -> Unit,
    onGuardar: (Tarea) -> Unit,
    onEliminar: (Tarea) -> Unit
) {
    var nombre by rememberSaveable(original?.id) { mutableStateOf(original?.nombre ?: "") }
    var descripcion by rememberSaveable(original?.id) { mutableStateOf(original?.descripcion ?: "") }
    var fecha by rememberSaveable(original?.id) { mutableStateOf(original?.fecha ?: fechaIso()) }
    var companero by rememberSaveable(original?.id) { mutableStateOf(original?.companero ?: "") }
    var pdfUri by rememberSaveable(original?.id) { mutableStateOf(original?.pdfUri ?: "") }
    var errorAdjunto by rememberSaveable(original?.id) { mutableStateOf(false) }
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
            OutlinedTextField(nombre, { nombre = it }, modifier = Modifier.fillMaxWidth(), shape = EstiloGui.radio12, label = { Text("Nombre de la tarea") }, singleLine = true, enabled = !guardando)
            OutlinedTextField(descripcion, { descripcion = it }, modifier = Modifier.fillMaxWidth(), shape = EstiloGui.radio12, label = { Text("Descripción") }, minLines = 2, enabled = !guardando)
            OutlinedTextField(fecha, { fecha = it }, modifier = Modifier.fillMaxWidth(), shape = EstiloGui.radio12, label = { Text("Fecha (AAAA-MM-DD)") }, singleLine = true, supportingText = { Text("Usa el formato 2026-10-22") }, enabled = !guardando)
            OutlinedTextField(companero, { companero = it }, modifier = Modifier.fillMaxWidth(), shape = EstiloGui.radio12, label = { Text("Compañero (opcional)") }, singleLine = true, enabled = !guardando)
            OutlinedButton(onClick = { pdfPicker.launch(arrayOf("application/pdf")) }, modifier = Modifier.fillMaxWidth(), enabled = !guardando) { Icon(Icons.Default.Description, null); Spacer(Modifier.width(6.dp)); Text(if (pdfUri.isBlank()) "Adjuntar PDF" else "Cambiar PDF adjunto") }
            if (pdfUri.isNotBlank()) Text("PDF adjunto", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
            if (errorAdjunto) Text("No se pudo conservar el acceso al PDF.", color = MaterialTheme.colorScheme.error)
            if (!errorGuardado.isNullOrBlank()) Text(errorGuardado, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
    }, confirmButton = { TextButton(enabled = !guardando && nombre.isNotBlank() && fechaValida(fecha), onClick = {
        onGuardar(Tarea(original?.id ?: UUID.randomUUID().toString(), asignatura.codigo, asignatura.nombreAsignatura, nombre.trim(), descripcion.trim(), fecha.trim(), pdfUri, companero.trim()))
    }) { Text(if (guardando) "Guardando…" else "Guardar") } }, dismissButton = {
        Row { if (original != null) TextButton(enabled = !guardando, onClick = { onEliminar(original) }) { Icon(Icons.Default.Delete, null); Text("Eliminar") }; TextButton(enabled = !guardando, onClick = onDismiss) { Text("Cancelar") } }
    })
}
