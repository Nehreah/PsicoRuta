package com.renea.psicologiauv.gui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.aplicacion.EstadoPerfil
import com.renea.psicologiauv.model.Estudiante

@Composable
internal fun recordarRestauracionPerfil(viewModel: ControlV, onRestaurado: () -> Unit): () -> Unit {
    var respaldo by remember { mutableStateOf<Estudiante?>(null) }
    var guardando by remember { mutableStateOf(false) }
    val selector = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.ejecutar("No se pudo leer el archivo de respaldo JSON.") {
            respaldo = viewModel.sesion.documentos.leerRespaldo(uri)
        }
    }
    respaldo?.let { perfil ->
        val tienePdfSira = viewModel.sesion.perfil.disponible()?.pdfSira != null
        val avisoPdf = if (tienePdfSira) " Se desvinculará la copia local del PDF de SIRA." else ""
        DialogoTematicoGui(
            onDismissRequest = { if (!guardando) respaldo = null },
            title = { Text("¿Restaurar el perfil?") },
            text = { Text("${perfil.nombre.ifBlank { "Estudiante" }} · ${perfil.asignaturas.size} asignaturas. El respaldo sustituirá el perfil actual.$avisoPdf") },
            dismissButton = {
                TextButton(onClick = { respaldo = null }, enabled = !guardando) { Text("Cancelar") }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.ejecutar("No se pudo restaurar el respaldo. El perfil anterior se conserva.") {
                        guardando = true
                        try {
                            viewModel.sesion.perfil.restaurar(perfil)
                            respaldo = null
                            onRestaurado()
                            viewModel.avisar("Perfil restaurado con éxito.")
                        } finally {
                            guardando = false
                        }
                    }
                }, enabled = !guardando) { Text("Restaurar perfil") }
            }
        )
    }
    return { selector.launch(arrayOf("application/json", "text/plain", "*/*")) }
}

@Composable
internal fun RecuperarPerfilClasico(estado: EstadoPerfil, viewModel: ControlV) {
    val restaurar = recordarRestauracionPerfil(viewModel) {}
    var confirmar by rememberSaveable { mutableStateOf(false) }
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (estado == EstadoPerfil.Cargando) {
            CircularProgressIndicator()
        } else {
            Text("No se pudo cargar la información del estudiante.")
            Button(onClick = viewModel.sesion::reintentarPerfil) { Text("Reintentar") }
            OutlinedButton(onClick = restaurar) { Text("Restaurar copia de seguridad") }
            TextButton(onClick = { confirmar = true }) { Text("Restablecer perfil") }
        }
    }
    if (confirmar) {
        DialogoTematicoGui(
            onDismissRequest = { confirmar = false },
            title = { Text("¿Restablecer el perfil?") },
            text = { Text("El perfil actual se reemplazará por el pénsum inicial.") },
            dismissButton = { TextButton(onClick = { confirmar = false }) { Text("Cancelar") } },
            confirmButton = {
                Button(onClick = { viewModel.restablecerPerfil { confirmar = false } }) { Text("Restablecer") }
            }
        )
    }
}
