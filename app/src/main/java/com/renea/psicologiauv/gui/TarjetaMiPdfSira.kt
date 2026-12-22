package com.renea.psicologiauv.gui

import android.text.format.Formatter
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.aplicacion.ReferenciaPdfSira
import com.renea.psicologiauv.ui.theme.TokensVisuales
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun TarjetaMiPdfSira(
    referencia: ReferenciaPdfSira?,
    onCerrar: () -> Unit,
    onImportar: () -> Unit,
    onDescargar: () -> Unit,
    onVerPdf: () -> Unit,
    onEliminar: () -> Unit
) {
    val colores = MaterialTheme.colorScheme
    val contexto = LocalContext.current
    var confirmarEliminacion by rememberSaveable { mutableStateOf(false) }

    if (confirmarEliminacion) {
        DialogoTematicoGui(
            onDismissRequest = { confirmarEliminacion = false },
            title = { Text("¿Eliminar copia local?") },
            text = {
                Text(
                    "Se eliminará la copia privada del PDF de SIRA guardada en la aplicación. " +
                        "Tus notas importadas y los archivos que ya hayas descargado no se modificarán."
                )
            },
            dismissButton = {
                TextButton(onClick = { confirmarEliminacion = false }) { Text("Cancelar") }
            },
            confirmButton = {
                Button(onClick = {
                    confirmarEliminacion = false
                    onEliminar()
                }) { Text("Eliminar copia") }
            }
        )
    }

    TarjetaTematicaGui(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio10)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconoTematicoGui(Icons.Default.Description, tamano = 36.dp, tamanoIcono = 20.dp)
                Spacer(Modifier.width(9.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Mi PDF de SIRA",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colores.onSurface
                    )
                    Text(
                        text = if (referencia == null) {
                            "Sin copia privada guardada"
                        } else {
                            "Copia privada del último tabulado aceptado"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colores.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onCerrar,
                    modifier = Modifier.size(TokensVisuales.objetivoTactilMinimo)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar Mi PDF de SIRA",
                        tint = colores.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            if (referencia == null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(EstiloGui.radio10)
                        .background(colores.surfaceVariant)
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio6)
                ) {
                    Text(
                        text = "Todavía no hay un PDF guardado",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colores.onSurface
                    )
                    Text(
                        text = "Al importar un tabulado de SIRA, PsicoRuta conserva una copia privada en tu dispositivo para que puedas consultarla o descargarla sin conexión.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colores.onSurfaceVariant
                    )
                }
                Button(
                    onClick = onImportar,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.FileDownload, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Importar PDF de SIRA")
                }
            } else {
                val fecha = DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.forLanguageTag("es-CO"))
                    .format(Date(referencia.importadoEpochMs))
                val tamano = Formatter.formatShortFileSize(contexto, referencia.tamanoBytes)
                val periodoTexto = referencia.periodo?.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty()

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(EstiloGui.radio10)
                        .background(colores.surfaceVariant)
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio4)
                ) {
                    Text(
                        text = "Tabulado original$periodoTexto",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colores.onSurface
                    )
                    Text(
                        text = "Importado el $fecha · $tamano",
                        style = MaterialTheme.typography.bodySmall,
                        color = colores.onSurfaceVariant
                    )
                    Text(
                        text = "El respaldo JSON del perfil no incluye este archivo.",
                        style = MaterialTheme.typography.labelSmall,
                        color = colores.onSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio7)
                ) {
                    AccionSiraCompacta(
                        modifier = Modifier.weight(1f),
                        texto = "Descargar original",
                        icono = Icons.Default.FileDownload,
                        onClick = onDescargar
                    )
                    AccionSiraCompacta(
                        modifier = Modifier.weight(1f),
                        texto = "Ver PDF",
                        icono = Icons.Default.PictureAsPdf,
                        onClick = onVerPdf
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio7)
                ) {
                    OutlinedButton(
                        onClick = onImportar,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reemplazar", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { confirmarEliminacion = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Eliminar copia", maxLines = 1)
                    }
                }
            }
        }
    }
}
