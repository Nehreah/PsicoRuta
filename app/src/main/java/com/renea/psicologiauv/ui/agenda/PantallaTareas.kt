package com.renea.psicologiauv.ui.agenda

import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.R
import com.renea.psicologiauv.aplicacion.EstadoTareas
import com.renea.psicologiauv.aplicacion.fechaIso
import com.renea.psicologiauv.aplicacion.fechaValida
import com.renea.psicologiauv.model.AsignaturaHorario
import com.renea.psicologiauv.model.Tarea
import com.renea.psicologiauv.ui.common.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.UUID

private enum class FiltroTareas(val etiqueta: String) {
    VIGENTES("Vigentes"), VENCIDAS("Vencidas"), TODAS("Todas")
}

private data class MateriaAgenda(val codigo: String, val nombre: String) {
    val clave: String get() = if (codigo.isBlank()) "nombre:${nombre.trim()}" else "codigo:${codigo.trim().uppercase()}"
}

@Composable
internal fun PantallaTareas(
    estado: EstadoTareas,
    horario: List<AsignaturaHorario>,
    codigoInicial: String?,
    nombreInicial: String?,
    recargar: () -> Unit,
    guardar: suspend (Tarea, Tarea?) -> Unit,
    eliminar: suspend (Tarea) -> Unit
) {
    val hoy = recordarDiaActual().fecha
    val inicial = nombreInicial?.let { MateriaAgenda(codigoInicial.orEmpty(), it) }
    var clave by rememberSaveable { mutableStateOf(inicial?.clave) }
    var filtro by rememberSaveable { mutableStateOf(if (inicial == null) FiltroTareas.VIGENTES else FiltroTareas.TODAS) }
    var detalle by rememberSaveable { mutableStateOf<String?>(null) }
    var editando by rememberSaveable { mutableStateOf<String?>(null) }
    var creando by rememberSaveable { mutableStateOf(false) }
    val tareas = (estado as? EstadoTareas.Disponible)?.tareas.orEmpty()
    val materias = remember(horario, tareas, inicial) {
        val deHorario = horario.map { MateriaAgenda(it.codigo, it.nombreAsignatura) }.distinctBy { it.clave }
        val archivadas = tareas.map { tarea -> materiaPara(tarea, deHorario) }
        (deHorario + listOfNotNull(inicial) + archivadas).distinctBy { it.clave }.sortedBy { it.nombre }
    }
    val materiaActiva = materias.find { it.clave == clave }
    val visibles = remember(tareas, materias, clave, filtro, hoy) {
        tareas.filter { tarea ->
            val coincide = clave == null || materiaPara(tarea, materias).clave == clave
            val vencida = tareaVencida(tarea, hoy)
            coincide && (filtro == FiltroTareas.TODAS || vencida == (filtro == FiltroTareas.VENCIDAS))
        }.sortedBy { it.fecha }
    }

    Pagina {
        when (estado) {
            EstadoTareas.Cargando -> LinearProgressIndicator(Modifier.fillMaxWidth())
            EstadoTareas.NoDisponible -> {
                MensajeEstado("No se pudo leer tu agenda", "Vuelve a intentar. Tus tareas locales no se han sustituido.")
                Button(recargar) { Text("Reintentar") }
            }
            is EstadoTareas.Disponible -> {
                Panel(destacado = true) {
                    TituloSeccion("Entregas")
                    Selector("Asignatura", materiaActiva, listOf<MateriaAgenda?>(null) + materias,
                        { it?.nombre ?: "Todas las asignaturas" }) { clave = it?.clave }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FiltroTareas.entries.forEach { opcion ->
                            FilterChip(filtro == opcion, { filtro = opcion }, label = { Text(opcion.etiqueta) },
                                modifier = Modifier.heightIn(min = 48.dp))
                        }
                    }
                }
                if (materias.isNotEmpty()) {
                    Button({ creando = true }, Modifier.heightIn(min = 48.dp)) {
                        Icon(Icons.Filled.Add, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Agregar tarea")
                    }
                }
                if (visibles.isEmpty()) MensajeEstado(
                    "Sin tareas en esta vista",
                    if (materias.isEmpty()) "Importa el horario para registrar tareas por asignatura."
                    else "Cambia los filtros o agrega una tarea para una de tus asignaturas."
                )
                GrupoFilas("Por fecha de entrega") {
                    visibles.forEach { tarea ->
                        val vencida = tareaVencida(tarea, hoy)
                        FilaAccion(tarea.nombre, "${tarea.fecha} · ${tarea.nombreAsignatura}" +
                            if (vencida) " · Vencida" else "", Icons.Filled.Description) { detalle = tarea.id }
                    }
                }
            }
        }
    }

    tareas.find { it.id == detalle }?.let { tarea ->
        DetalleTarea(tarea, hoy, onCerrar = { detalle = null }) {
            detalle = null
            editando = tarea.id
        }
    }
    val original = tareas.find { it.id == editando }
    if (creando || original != null) {
        val materia = original?.let { materiaPara(it, materias) } ?: materiaActiva ?: materias.firstOrNull()
        if (materia != null) {
            FormularioTarea(original, materia, if (original == null) materias else listOf(materia), guardar, eliminar) {
                editando = null
                creando = false
            }
        }
    }
}

internal fun tareaVencida(tarea: Tarea, hoy: String): Boolean = fechaValida(tarea.fecha) && tarea.fecha < hoy

private fun materiaPara(tarea: Tarea, materias: List<MateriaAgenda>): MateriaAgenda {
    val legada = MateriaAgenda(tarea.codigoAsignatura, tarea.nombreAsignatura)
    val exacta = materias.firstOrNull { it.clave == legada.clave }
    if (exacta != null) return exacta
    if (tarea.codigoAsignatura.isNotBlank()) return legada
    return materias.filter { it.nombre.trim() == tarea.nombreAsignatura.trim() && it.codigo.isNotBlank() }
        .singleOrNull() ?: legada
}

@Composable
private fun DetalleTarea(tarea: Tarea, hoy: String, onCerrar: () -> Unit, editar: () -> Unit) {
    val context = LocalContext.current
    val pdfAccesible by produceState(false, tarea.pdfUri) {
        if (tarea.pdfUri.isNotBlank()) value = withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.openFileDescriptor(Uri.parse(tarea.pdfUri), "r")?.use { true } ?: false
            }.getOrDefault(false)
        }
    }
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(tarea.nombre) },
        text = {
            Column(Modifier.verticalScrollParaDetalle(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                EtiquetaEstado(if (tareaVencida(tarea, hoy)) "Fecha vencida" else "Fecha de entrega", false)
                Text(tarea.fecha, style = MaterialTheme.typography.titleMedium)
                Text(tarea.nombreAsignatura)
                Text(tarea.descripcion.ifBlank { "No hay una descripción para esta tarea." })
                if (tarea.companero.isNotBlank()) TextoSecundario("Compañero: ${tarea.companero}")
                if (tarea.pdfUri.isNotBlank()) TextoSecundario(
                    if (pdfAccesible) "PDF adjunto" else "PDF no disponible. Puedes volver a adjuntarlo al editar la tarea."
                )
            }
        },
        confirmButton = { Button(editar) { Text("Editar tarea") } },
        dismissButton = { TextButton(onCerrar) { Text("Cerrar") } }
    )
}

@Composable
private fun FormularioTarea(
    original: Tarea?,
    materia: MateriaAgenda,
    materias: List<MateriaAgenda>,
    guardar: suspend (Tarea, Tarea?) -> Unit,
    eliminar: suspend (Tarea) -> Unit,
    onCerrar: () -> Unit
) {
    val context = LocalContext.current
    val id = rememberSaveable { original?.id ?: UUID.randomUUID().toString() }
    val hoy = rememberSaveable { fechaIso() }
    var asignatura by rememberSaveable { mutableStateOf(materia.clave) }
    val elegida = materias.firstOrNull { it.clave == asignatura } ?: materia
    var nombre by rememberSaveable { mutableStateOf(original?.nombre.orEmpty()) }
    var descripcion by rememberSaveable { mutableStateOf(original?.descripcion.orEmpty()) }
    var fecha by rememberSaveable { mutableStateOf(original?.fecha ?: hoy) }
    var companero by rememberSaveable { mutableStateOf(original?.companero.orEmpty()) }
    var pdf by rememberSaveable { mutableStateOf(original?.pdfUri.orEmpty()) }
    var adjuntoError by rememberSaveable { mutableStateOf<String?>(null) }
    var confirmarEliminar by rememberSaveable { mutableStateOf(false) }
    var confirmarSalida by rememberSaveable { mutableStateOf(false) }
    val operacion = recordarOperacion()
    val cambios = nombre != original?.nombre.orEmpty() || descripcion != original?.descripcion.orEmpty() ||
        fecha != (original?.fecha ?: hoy) || companero != original?.companero.orEmpty() ||
        pdf != original?.pdfUri.orEmpty() || asignatura != materia.clave
    val cancelar = {
        if (!operacion.ocupada) {
            if (cambios) confirmarSalida = true else onCerrar()
        }
    }
    val selector = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                pdf = uri.toString()
                adjuntoError = null
            } catch (_: SecurityException) {
                adjuntoError = "Este proveedor no permite conservar el acceso al PDF. Selecciona otro archivo."
            }
        }
    }
    AlertDialog(
        onDismissRequest = cancelar,
        title = { Text(if (original == null) "Agregar tarea" else "Editar tarea") },
        text = {
            Column(Modifier.verticalScrollParaDetalle(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (materias.size > 1) Selector("Asignatura", elegida, materias, MateriaAgenda::nombre) { asignatura = it.clave }
                else TextoSecundario(elegida.nombre)
                OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre de la tarea") }, singleLine = true, enabled = !operacion.ocupada)
                OutlinedTextField(descripcion, { descripcion = it }, label = { Text("Descripción") }, minLines = 2, enabled = !operacion.ocupada)
                OutlinedTextField(
                    fecha, { fecha = it }, label = { Text("Fecha de entrega") }, singleLine = true,
                    enabled = !operacion.ocupada, isError = !fechaValida(fecha),
                    supportingText = { Text("Formato AAAA-MM-DD") }
                )
                OutlinedButton(
                    onClick = {
                        val inicial = if (fechaValida(fecha)) fecha else hoy
                        val (ano, mes, dia) = inicial.split('-').map(String::toInt)
                        DatePickerDialog(context, { _, anio, mesCero, diaMes ->
                            val diaElegido = Calendar.getInstance().apply { set(anio, mesCero, diaMes) }
                            fecha = fechaIso(diaElegido.time)
                        }, ano, mes - 1, dia).show()
                    },
                    enabled = !operacion.ocupada
                ) { Text("Elegir fecha") }
                OutlinedTextField(companero, { companero = it }, label = { Text("Compañero (opcional)") },
                    singleLine = true, enabled = !operacion.ocupada)
                OutlinedButton({ selector.launch(arrayOf("application/pdf")) }, enabled = !operacion.ocupada) {
                    Text(if (pdf.isBlank()) "Adjuntar PDF" else "Cambiar PDF adjunto")
                }
                if (original != null) TextButton({ confirmarEliminar = true }, enabled = !operacion.ocupada) {
                    Text("Eliminar tarea", color = MaterialTheme.colorScheme.error)
                }
                AvisoError(adjuntoError ?: operacion.error)
            }
        },
        dismissButton = { TextButton(cancelar, enabled = !operacion.ocupada) { Text(stringResource(R.string.cancelar)) } },
        confirmButton = {
            Button(
                onClick = {
                    operacion.ejecutar("No se pudo guardar la tarea.") {
                        val tarea = Tarea(id, original?.codigoAsignatura ?: elegida.codigo,
                            original?.nombreAsignatura ?: elegida.nombre, nombre.trim(), descripcion.trim(),
                            fecha.trim(), pdf, companero.trim())
                        guardar(tarea, original)
                        onCerrar()
                    }
                },
                enabled = !operacion.ocupada && nombre.isNotBlank() && fechaValida(fecha)
            ) { Text(stringResource(R.string.guardar)) }
        }
    )
    if (confirmarSalida) Confirmacion("¿Descartar cambios?", "La tarea no se ha guardado.", "Descartar",
        { confirmarSalida = false }, onCerrar)
    if (confirmarEliminar && original != null) Confirmacion("¿Eliminar tarea?", original.nombre, "Eliminar",
        onCancelar = { confirmarEliminar = false },
        onConfirmar = {
            confirmarEliminar = false
            operacion.ejecutar("No se pudo eliminar la tarea.") { eliminar(original); onCerrar() }
        }, destructiva = true)
}

@Composable
internal fun Modifier.verticalScrollParaDetalle(): Modifier =
    fillMaxWidth().heightIn(max = 500.dp).verticalScroll(rememberScrollState())
