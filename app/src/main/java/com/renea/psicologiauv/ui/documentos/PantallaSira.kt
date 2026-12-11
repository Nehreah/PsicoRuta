package com.renea.psicologiauv.ui.documentos

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.renea.psicologiauv.aplicacion.EstadoSira
import com.renea.psicologiauv.aplicacion.FlujoSira
import com.renea.psicologiauv.model.NotaImportada
import com.renea.psicologiauv.model.ProgramaM
import com.renea.psicologiauv.ui.common.*
import com.renea.psicologiauv.ui.recursos.ENLACE_SIRA
import com.renea.psicologiauv.ui.recursos.abrirEnlace

@Composable
internal fun PantallaSira(
    flujo: FlujoSira,
    carpetaInicial: Uri?,
    onVolver: () -> Unit
) {
    val estado by flujo.estado.collectAsStateWithLifecycle()
    val contexto = LocalContext.current
    var aviso by rememberSaveable { mutableStateOf<String?>(null) }
    var seleccionInterrumpida by rememberSaveable { mutableStateOf(false) }
    var confirmarOtro by rememberSaveable { mutableStateOf(false) }
    val abrirPdf = rememberLauncherForActivityResult(
        remember(carpetaInicial) {
            object : ActivityResultContracts.OpenDocument() {
                override fun createIntent(context: Context, input: Array<String>): Intent =
                    super.createIntent(context, input).apply {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && carpetaInicial != null) {
                            putExtra(DocumentsContract.EXTRA_INITIAL_URI, carpetaInicial)
                        }
                    }
            }
        }
    ) { uri ->
        if (uri != null) {
            seleccionInterrumpida = true
            aviso = null
            flujo.seleccionar(uri)
        }
    }
    LaunchedEffect(estado) {
        if (estado is EstadoSira.Aplicado || estado is EstadoSira.Error) seleccionInterrumpida = false
    }
    val salir = ProtegerSalida(
        modificado = estado is EstadoSira.Revision || estado == EstadoSira.Leyendo,
        ocupado = estado == EstadoSira.Guardando,
        salir = { if (flujo.cerrar()) onVolver() },
        interceptarSiempre = true
    )

    Pagina(Modifier.imePadding()) {
        when (val paso = estado) {
            EstadoSira.Inicial, is EstadoSira.Error -> {
                Panel(destacado = true) {
                    Text("Actualiza tus datos desde SIRA", style = MaterialTheme.typography.headlineSmall)
                    Text("1. Abre SIRA y descarga tu tabulado en PDF.\n2. Selecciónalo aquí para leer notas, créditos, periodos y grupos.\n3. Revisa las asignaturas que requieran tu decisión.")
                    OutlinedButton({
                        aviso = if (contexto.abrirEnlace(ENLACE_SIRA)) null else "No hay una app disponible para abrir SIRA."
                    }) { Text("Abrir SIRA") }
                    Button({ abrirPdf.launch(arrayOf("application/pdf")) }) { Text("Seleccionar PDF") }
                }
                AvisoError((paso as? EstadoSira.Error)?.mensaje ?: aviso ?:
                    "La lectura anterior se interrumpió. Selecciona el PDF de nuevo.".takeIf { seleccionInterrumpida })
            }
            EstadoSira.Leyendo -> {
                LinearProgressIndicator(Modifier.fillMaxWidth())
                TextoSecundario("Leyendo el tabulado… Puedes cancelar sin cambiar el perfil.")
                TextButton(salir) { Text("Cancelar lectura") }
            }
            EstadoSira.Guardando -> {
                LinearProgressIndicator(Modifier.fillMaxWidth())
                TextoSecundario("Guardando el tabulado en el perfil…")
            }
            is EstadoSira.Revision -> {
                RevisionSira(paso, flujo)
                AvisoError(paso.error)
                Button(flujo::confirmar, Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text(if (paso.destinos.isEmpty() && paso.semestres.isEmpty()) "Aplicar con los valores actuales" else "Aplicar importación")
                }
                if (paso.error != null) TextButton({ confirmarOtro = true }) { Text("Seleccionar otro PDF") }
                TextButton(salir) { Text("Cancelar importación") }
            }
            is EstadoSira.Aplicado -> {
                Panel(destacado = true) {
                    EtiquetaEstado("Importación aplicada", true)
                    val resumen = paso.resumen
                    Text("Notas actualizadas: ${resumen.notas}")
                    Text("Grupos actualizados: ${resumen.grupos}")
                    Text("Semestres ajustados: ${resumen.semestres}")
                    Text("Créditos ajustados: ${resumen.creditos}")
                    Text("Asignaturas nuevas o vinculadas: ${resumen.nuevas}")
                }
                Button(salir) { Text("Listo") }
            }
        }
    }
    if (confirmarOtro) Confirmacion(
        "¿Seleccionar otro PDF?", "Se perderá esta revisión. Tu perfil seguirá igual.", "Seleccionar PDF",
        onCancelar = { confirmarOtro = false },
        onConfirmar = {
            confirmarOtro = false
            if (flujo.cerrar()) {
                seleccionInterrumpida = false
                abrirPdf.launch(arrayOf("application/pdf"))
            }
        }
    )
}

@Composable
private fun RevisionSira(paso: EstadoSira.Revision, flujo: FlujoSira) {
    val propuesta = paso.propuesta
    val complementarias = ProgramaM(estudiante = propuesta.previsto).electivasComplementarias()
    if (propuesta.sinCoincidencia.isNotEmpty()) {
        TituloSeccion("Asignaturas sin coincidencia")
        TextoSecundario("Puedes agregar cada asignatura como extracurricular o vincularla a un espacio de electiva complementaria.")
        propuesta.sinCoincidencia.forEach { materia ->
            val decision = paso.destinos[materia.codigo]
            val nombre = decision?.nombre ?: materia.nombre
            val posicion = decision?.posicion
            val nota = when (val valor = materia.nota) {
                is NotaImportada.Numerica -> "Nota ${valor.valor}"
                is NotaImportada.Especial -> valor.marca
                null -> "En curso"
            }
            Panel {
                TextoSecundario("${materia.codigo} · $nota · ${materia.creditos} créditos")
                OutlinedTextField(
                    nombre, { flujo.elegirDestino(materia.codigo, it, posicion) },
                    label = { Text("Nombre de la asignatura") }, modifier = Modifier.fillMaxWidth()
                )
                Selector("Destino", posicion, listOf<Int?>(null) + complementarias.indices.toList(), {
                    when (it) {
                        0 -> "Complementaria I"
                        1 -> "Complementaria II"
                        else -> "Guardar como extracurricular"
                    }
                }) { flujo.elegirDestino(materia.codigo, nombre, it) }
                posicion?.let { complementarias.getOrNull(it) }?.takeIf { !it.sinNota() || it.codigo !in setOf("1", "2") }?.let {
                    TextoSecundario("Reemplazará a «${it.nombre}».")
                }
            }
        }
    }
    if (propuesta.electivasPorUbicar.isNotEmpty()) {
        TituloSeccion("Semestre de las electivas profesionales")
        TextoSecundario("El tabulado no indicó el semestre de estas electivas. Puedes conservar el valor actual.")
        propuesta.electivasPorUbicar.forEach { materia ->
            Panel {
                TituloSeccion(materia.nombre)
                TextoSecundario(if (materia.sinNota()) "En curso" else "Nota ${materia.textoNota()}")
                val actual = paso.semestres[materia.codigo] ?: materia.semestre.takeIf { it in 1..11 }
                Selector("Semestre", actual, listOf<Int?>(null).takeIf { actual == null }.orEmpty() + (1..11),
                    { it?.let { numero -> "Semestre $numero" } ?: "Conservar valor actual" }) {
                    if (it != null) flujo.elegirSemestre(materia.codigo, it)
                }
            }
        }
    }
}
