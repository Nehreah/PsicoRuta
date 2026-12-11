package com.renea.psicologiauv.ui.common

import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
internal fun Pagina(
    modifier: Modifier = Modifier,
    anchoMaximo: Dp = 920.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    BoxWithConstraints(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val margen = if (maxWidth >= 600.dp) 24.dp else 16.dp
        Column(
            Modifier.widthIn(max = anchoMaximo).fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = margen).padding(top = 12.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            content = content
        )
    }
}

@Composable
internal fun TituloSeccion(texto: String, modifier: Modifier = Modifier) {
    Text(texto, modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
}

@Composable
internal fun TextoSecundario(texto: String, modifier: Modifier = Modifier) {
    Text(texto, modifier, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
internal fun Panel(
    modifier: Modifier = Modifier,
    destacado: Boolean = false,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (destacado) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = if (destacado) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = contenido)
    }
}

@Composable
internal fun MensajeEstado(titulo: String, descripcion: String, icono: ImageVector = Icons.Filled.Info) {
    Panel {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icono, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            TituloSeccion(titulo)
        }
        TextoSecundario(descripcion)
    }
}

@Composable
internal fun AvisoError(texto: String?) {
    if (texto == null) return
    Surface(
        Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.errorContainer
    ) {
        Text(texto, Modifier.padding(12.dp), color = MaterialTheme.colorScheme.onErrorContainer)
    }
}

@Composable
internal fun FilaAccion(
    titulo: String,
    descripcion: String? = null,
    icono: ImageVector? = null,
    onClick: () -> Unit
) {
    ListItem(
        headlineContent = { Text(titulo) },
        supportingContent = descripcion?.let { texto -> { Text(texto) } },
        leadingContent = icono?.let { imagen -> { Icon(imagen, contentDescription = null, tint = MaterialTheme.colorScheme.primary) } },
        trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) },
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onClick),
        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface)
    )
}

@Composable
internal fun GrupoFilas(titulo: String, content: @Composable ColumnScope.() -> Unit) {
    Column {
        TituloSeccion(titulo, Modifier.padding(bottom = 6.dp))
        content()
    }
}

@Composable
internal fun EtiquetaEstado(etiqueta: String, cumplido: Boolean) {
    val colores = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (cumplido) colores.tertiaryContainer else colores.surfaceContainerHigh,
        contentColor = if (cumplido) colores.onTertiaryContainer else colores.onSurfaceVariant
    ) {
        Row(
            Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (cumplido) Icon(Icons.Filled.CheckCircle, null, Modifier.size(16.dp))
            Text(etiqueta, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
internal fun <T> Selector(
    etiqueta: String,
    actual: T,
    opciones: List<T>,
    texto: (T) -> String,
    habilitado: Boolean = true,
    onSeleccionar: (T) -> Unit
) {
    var abierto by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        TextoSecundario(etiqueta)
        Box {
            OutlinedButton(
                onClick = { abierto = true },
                enabled = habilitado,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(texto(actual), Modifier.weight(1f, fill = false))
                Icon(Icons.Filled.ExpandMore, null)
            }
            DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
                opciones.forEach { opcion ->
                    DropdownMenuItem(
                        text = { Text(texto(opcion)) },
                        leadingIcon = if (actual == opcion) {
                            { Icon(Icons.Filled.CheckCircle, "Seleccionado") }
                        } else null,
                        onClick = {
                            abierto = false
                            onSeleccionar(opcion)
                        }
                    )
                }
            }
        }
    }
}

@Composable
internal fun <T> OpcionesRadio(
    opciones: List<T>, actual: T, etiqueta: (T) -> String, seleccionar: (T) -> Unit
) {
    Column(Modifier.selectableGroup()) {
        opciones.forEach { opcion ->
            Row(
                Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    .selectable(actual == opcion, role = Role.RadioButton, onClick = { seleccionar(opcion) })
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RadioButton(selected = actual == opcion, onClick = null)
                Text(etiqueta(opcion))
            }
        }
    }
}

@Composable
internal fun Confirmacion(
    titulo: String,
    mensaje: String,
    accion: String,
    onCancelar: () -> Unit,
    onConfirmar: () -> Unit,
    destructiva: Boolean = false
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(titulo) },
        text = { Text(mensaje, Modifier.verticalScroll(rememberScrollState())) },
        dismissButton = { TextButton(onCancelar) { Text(stringResource(R.string.cancelar)) } },
        confirmButton = {
            Button(
                onClick = onConfirmar,
                colors = if (destructiva) ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ) else ButtonDefaults.buttonColors()
            ) { Text(accion) }
        }
    )
}

/** El botón del sistema y la flecha del contenedor usan el mismo gesto de regreso. */
@Composable
internal fun ProtegerSalida(
    modificado: Boolean, ocupado: Boolean, salir: () -> Unit, interceptarSiempre: Boolean = false
): () -> Unit {
    var confirmar by rememberSaveable { mutableStateOf(false) }
    val solicitar: () -> Unit = {
        if (!ocupado) {
            if (modificado) confirmar = true else salir()
        }
    }
    BackHandler(enabled = modificado || ocupado || interceptarSiempre, onBack = solicitar)
    if (confirmar) {
        Confirmacion(
            "¿Descartar cambios?", "Los cambios de este formulario todavía no están guardados.", "Descartar",
            onCancelar = { confirmar = false },
            onConfirmar = { confirmar = false; salir() }
        )
    }
    return solicitar
}

@Stable
internal class OperacionUi(private val scope: CoroutineScope) {
    var ocupada by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun limpiarError() { error = null }

    fun ejecutar(mensajeError: String, trabajo: suspend () -> Unit) {
        if (ocupada) return
        ocupada = true
        error = null
        scope.launch {
            try {
                trabajo()
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (validacion: IllegalArgumentException) {
                error = validacion.message ?: mensajeError
            } catch (fallo: Exception) {
                Log.w("PsicoRuta", mensajeError, fallo)
                error = mensajeError
            } finally {
                ocupada = false
            }
        }
    }
}

@Composable
internal fun recordarOperacion(): OperacionUi {
    val scope = rememberCoroutineScope()
    return remember(scope) { OperacionUi(scope) }
}
