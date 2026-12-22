package com.renea.psicologiauv.gui.horario

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.gui.ContenidoDesplegableGui
import com.renea.psicologiauv.gui.DialogoTematicoGui
import com.renea.psicologiauv.gui.EstiloGui
import com.renea.psicologiauv.gui.HorarioSemanalGui
import com.renea.psicologiauv.gui.IconoTematicoGui
import com.renea.psicologiauv.gui.IconosAcademicosGui
import com.renea.psicologiauv.gui.TarjetaGui
import com.renea.psicologiauv.gui.TarjetaTematicaGui
import com.renea.psicologiauv.gui.encabezadoDesplegableGui
import com.renea.psicologiauv.gui.horaHorarioGui
import com.renea.psicologiauv.gui.recordarDiaActual
import com.renea.psicologiauv.model.AsignaturaHorario

@Composable
internal fun ModuloHorarioEstudiante(
    expandido: Boolean,
    cambiarExpansion: (Boolean) -> Unit,
    horario: List<AsignaturaHorario>,
    semestreActual: Int,
    hayGrupoMatriculado: Boolean,
    candidatoAGrado: Boolean,
    catalogoLegible: Boolean = true,
    sesionesPendientes: List<AsignaturaHorario> = emptyList(),
    onImportarDatos: () -> Unit,
    onVerMapa: (String) -> Unit
) {

    var claseSeleccionadaClave by rememberSaveable { mutableStateOf<String?>(null) }
    val claseSeleccionada = claseSeleccionadaClave?.let { clave ->
        (horario + sesionesPendientes).firstOrNull { it.claveSeleccion() == clave }
    }

    if (candidatoAGrado) {
        TarjetaGui(
            modifier = Modifier.fillMaxWidth(),
            shape = EstiloGui.radio18,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio10)
            ) {
                Icon(
                    IconosAcademicosGui.School,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    "Completaste el plan de estudios y cumples los requisitos de grado.",
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        return
    }

    if (!hayGrupoMatriculado) {
        TarjetaGui(
            modifier = Modifier.fillMaxWidth(),
            shape = EstiloGui.radio18,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio10)
            ) {
                Icon(Icons.Default.FileDownload, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio8)
                ) {
                    Text(
                        "Importa tu tabulado de SIRA para ver las clases de este semestre",
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Button(onClick = onImportarDatos) {
                        Icon(Icons.Default.FileDownload, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Importar tabulado SIRA")
                    }
                }
            }
        }
        return
    }

    if (!catalogoLegible && horario.isEmpty()) {
        TarjetaGui(
            modifier = Modifier.fillMaxWidth(),
            shape = EstiloGui.radio18,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio10)
            ) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                Text(
                    "No se pudo leer el catálogo de horarios de la aplicación.",
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        return
    }

    if (horario.isEmpty() && sesionesPendientes.isEmpty()) {
        TarjetaGui(
            modifier = Modifier.fillMaxWidth(),
            shape = EstiloGui.radio18,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio6)
            ) {
                Text(
                    "Sin coincidencia en el catálogo de horarios",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "Tus materias matriculadas no coinciden con el catálogo vigente de SIRA.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    val vista = remember { BringIntoViewRequester() }
    var desplazar by remember { mutableStateOf(false) }
    LaunchedEffect(expandido) {
        if (expandido && desplazar) {
            delay(300)
            vista.bringIntoView()
            desplazar = false
        }
    }
    TarjetaTematicaGui(modifier = Modifier.fillMaxWidth().bringIntoViewRequester(vista)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio9)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(EstiloGui.radio12)
                    .encabezadoDesplegableGui(expandido) { desplazar = !expandido; cambiarExpansion(!expandido) }
                    .padding(horizontal = 4.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconoTematicoGui(Icons.Default.CalendarMonth, tamano = 30.dp, tamanoIcono = 19.dp)
                Spacer(Modifier.width(6.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "Horario semanal",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "Semestre $semestreActual · ${horario.size} ${if (horario.size == 1) "sesión encontrada" else "sesiones encontradas"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = if (expandido) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            ContenidoDesplegableGui(expandido) {
                if (horario.isEmpty() && sesionesPendientes.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio10),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "No se encontraron horarios para tus asignaturas del semestre actual. Importa tus datos para cargar tu tabulado.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Button(onClick = onImportarDatos) {
                            Icon(Icons.Default.FileDownload, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Importar mis datos")
                        }
                    }
                } else {
                    if (horario.isNotEmpty()) HorarioInicio(horario, { claseSeleccionadaClave = it.claveSeleccion() }, onVerMapa)
                    if (sesionesPendientes.isNotEmpty()) {
                        Text("Sesiones por verificar", style = MaterialTheme.typography.titleSmall)
                        HorarioSemanalGui(sesionesPendientes, recordarDiaActual().value.codigo, {
                            claseSeleccionadaClave = it.claveSeleccion()
                        })
                    }
                }
            }
        }
    }

    claseSeleccionada?.let { clase ->
        DialogoTematicoGui(
            onDismissRequest = { claseSeleccionadaClave = null },
            title = { Text(clase.nombreAsignatura) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio8)) {
                    DatoHorario("Código", clase.codigo)
                    DatoHorario("Grupo", clase.grupo.ifBlank { "No especificado" })
                    DatoHorario("Día de clase", nombreDiaHorario(clase.diaClase))
                    DatoHorario("Horas de clase", clase.horasClase)
                    DatoHorario("Hora de inicio", horaHorarioGui(clase.horaInicio))
                    DatoHorario("Espacio", clase.espacio)
                    com.renea.psicologiauv.mapa.codigo(clase.espacio)?.let { edificio ->
                        TextButton(onClick = { onVerMapa(edificio); claseSeleccionadaClave = null }) {
                            Text("Ver en mapa")
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { claseSeleccionadaClave = null }) { Text("Cerrar") } }
        )
    }
}

private fun AsignaturaHorario.claveSeleccion(): String =
    "${codigo.trim()}|${grupo.trim()}|${diaClase.trim()}|${horaInicio}|${horaFin}"

@Composable
private fun DatoHorario(etiqueta: String, valor: String) {
    Column(verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio1)) {
        Text(
            etiqueta,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(valor, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}

private fun nombreDiaHorario(dia: String): String = when (dia) {
    "LUN" -> "Lunes"
    "MAR" -> "Martes"
    "MIE" -> "Miércoles"
    "JUE" -> "Jueves"
    "VIE" -> "Viernes"
    "SAB" -> "Sábado"
    "DOM" -> "Domingo"
    else -> dia
}
