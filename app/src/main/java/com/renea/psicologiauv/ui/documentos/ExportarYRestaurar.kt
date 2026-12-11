package com.renea.psicologiauv.ui.documentos

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.renea.psicologiauv.aplicacion.DocumentosAcademicos
import com.renea.psicologiauv.model.Estudiante
import com.renea.psicologiauv.model.ProgramaM
import com.renea.psicologiauv.ui.common.*
import com.renea.psicologiauv.ui.recursos.abrirPdf

@Composable
internal fun PantallaRespaldo(
    estudiante: Estudiante?,
    documentos: DocumentosAcademicos,
    restaurar: suspend (Estudiante) -> Unit,
    onVolver: () -> Unit
) {
    val operacion = recordarOperacion()
    var paraRestaurar by remember { mutableStateOf<Estudiante?>(null) }
    var exportado by rememberSaveable { mutableStateOf<String?>(null) }
    var aviso by rememberSaveable { mutableStateOf<String?>(null) }
    val selector = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            aviso = null
            operacion.ejecutar("No se pudo leer el respaldo. Selecciona un JSON exportado por PsicoRuta.") {
                paraRestaurar = documentos.leerRespaldo(uri)
            }
        }
    }
    val exportar = PermisoDescargas(
        onDenegado = { aviso = "Se necesita permiso para escribir en Descargas en esta versión de Android." },
        onPermitido = {
            if (estudiante != null) {
                aviso = null
                operacion.ejecutar("No se pudo exportar el perfil.") {
                    exportado = documentos.exportarRespaldo(estudiante).nombre
                }
            }
        }
    )
    ProtegerSalida(paraRestaurar != null, operacion.ocupada, onVolver, interceptarSiempre = true)

    Pagina {
        Panel(destacado = true) {
            TituloSeccion("Tu perfil académico en un archivo")
            Text("La copia JSON incluye el perfil, las asignaturas y el progreso. Las tareas y sus adjuntos se guardan por separado.")
            if (estudiante != null) {
                Button(exportar, enabled = !operacion.ocupada, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Exportar copia del perfil")
                }
            }
            exportado?.let { TextoSecundario("Guardada en Descargas: $it") }
        }
        Panel {
            TituloSeccion("Restaurar un respaldo")
            TextoSecundario("Elige la copia JSON. Podrás revisar el perfil encontrado antes de reemplazar el actual.")
            OutlinedButton(
                { selector.launch(arrayOf("application/json", "text/plain", "*/*")) },
                enabled = !operacion.ocupada
            ) { Text("Seleccionar JSON") }
        }
        if (operacion.ocupada) LinearProgressIndicator(Modifier.fillMaxWidth())
        AvisoError(operacion.error ?: aviso)
    }
    paraRestaurar?.let { respaldo ->
        Confirmacion(
            "¿Restaurar este perfil?",
            "${respaldo.nombre.ifBlank { "Estudiante" }} · ${respaldo.asignaturas.size} asignaturas. Esta copia reemplazará los datos académicos actuales.",
            "Restaurar perfil",
            onCancelar = { paraRestaurar = null },
            onConfirmar = {
                paraRestaurar = null
                operacion.ejecutar("No se pudo restaurar. El perfil anterior se conserva.") {
                    restaurar(respaldo)
                    onVolver()
                }
            }
        )
    }
}

@Composable
internal fun PantallaInforme(programa: ProgramaM, documentos: DocumentosAcademicos, onVolver: () -> Unit) {
    val contexto = LocalContext.current
    val operacion = recordarOperacion()
    var archivo by rememberSaveable { mutableStateOf<String?>(null) }
    var uri by rememberSaveable { mutableStateOf<String?>(null) }
    var aviso by rememberSaveable { mutableStateOf<String?>(null) }
    fun abrir(documento: Uri) {
        aviso = if (contexto.abrirPdf(documento)) null else "El archivo está en Descargas. No hay un visor PDF disponible."
    }
    val generar = PermisoDescargas(
        onDenegado = { aviso = "Concede permiso de almacenamiento para guardar el informe en Descargas." },
        onPermitido = {
            aviso = null
            operacion.ejecutar("No se pudo generar el informe. Tus informes anteriores se conservan.") {
                val documento = documentos.generarInforme(programa)
                archivo = documento.nombre
                uri = documento.uri.toString()
                abrir(documento.uri)
            }
        }
    )
    ProtegerSalida(false, operacion.ocupada, onVolver)
    Pagina {
        Panel(destacado = true) {
            TituloSeccion("Informe de avance académico")
            Text("Incluye tu avance, requisitos, electivas y las materias cursadas por semestre. El PDF se guarda en Descargas.")
            Button(generar, enabled = !operacion.ocupada, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(if (operacion.ocupada) "Generando informe…" else "Generar informe PDF")
            }
        }
        if (operacion.ocupada) LinearProgressIndicator(Modifier.fillMaxWidth())
        archivo?.let { nombre ->
            Panel {
                EtiquetaEstado("Guardado en Descargas", true)
                Text(nombre)
                val guardado = uri
                if (guardado != null) OutlinedButton({ abrir(Uri.parse(guardado)) }) { Text("Abrir informe") }
            }
        }
        AvisoError(operacion.error ?: aviso)
    }
}

@Composable
private fun PermisoDescargas(onPermitido: () -> Unit, onDenegado: () -> Unit): () -> Unit {
    val context = LocalContext.current
    val permitido by rememberUpdatedState(onPermitido)
    val denegado by rememberUpdatedState(onDenegado)
    val permiso = Manifest.permission.WRITE_EXTERNAL_STORAGE
    val solicitar = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (concedido) permitido() else denegado()
    }
    return {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(context, permiso) != PackageManager.PERMISSION_GRANTED
        ) solicitar.launch(permiso) else permitido()
    }
}
