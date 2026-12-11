package com.renea.psicologiauv.ui.agenda

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.aplicacion.fechaIso
import com.renea.psicologiauv.model.AsignaturaHorario
import com.renea.psicologiauv.model.Estudiante
import com.renea.psicologiauv.model.HorarioAcademico
import com.renea.psicologiauv.ui.common.*
import kotlinx.coroutines.delay
import java.util.Calendar

private val nombresDia = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo")

@Composable
internal fun PantallaHorario(
    estudiante: Estudiante,
    semestre: Int,
    onSira: () -> Unit,
    onTareas: (AsignaturaHorario) -> Unit
) {
    val horario = estudiante.horario
    val hoy = recordarDiaActual()
    var diaElegido by rememberSaveable { mutableStateOf<String?>(null) }
    var verMatriz by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var clase by rememberSaveable { mutableIntStateOf(-1) }
    var diaCentrado by rememberSaveable { mutableStateOf<String?>(null) }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val ancho = maxWidth
        val matriz = verMatriz ?: (ancho >= 720.dp)
        val dia = diaElegido ?: hoy.codigo
        Pagina {
            if (horario.isEmpty()) {
                val conoceMatricula = estudiante.matriculaSira != null
                val tieneGrupos = HorarioAcademico.gruposVigentes(estudiante, semestre).isNotEmpty()
                MensajeEstado(
                    when {
                        tieneGrupos -> "No hay coincidencias en el catálogo"
                        conoceMatricula -> "No hay matrícula vigente en el tabulado"
                        else -> "Importa tu tabulado"
                    },
                    when {
                        tieneGrupos -> "Hay grupos registrados, pero el catálogo incluido no tiene horarios para ellos."
                        conoceMatricula -> "El último periodo del tabulado no contiene clases vigentes con grupo."
                        else -> "Importa el PDF de SIRA con las asignaturas de este periodo para consultar tus franjas."
                    },
                    Icons.Filled.CalendarMonth
                )
                Button(onSira, Modifier.heightIn(min = 48.dp)) { Text("Importar tabulado SIRA") }
            } else {
                Panel(destacado = true) {
                    TituloSeccion(if (estudiante.matriculaSira != null) "Matrícula vigente en SIRA" else "Semestre $semestre")
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(!matriz, { verMatriz = false }, label = { Text("Por día") },
                            modifier = Modifier.heightIn(min = 48.dp))
                        FilterChip(matriz, { verMatriz = true }, label = { Text("Semana completa") },
                            modifier = Modifier.heightIn(min = 48.dp))
                    }
                }
                val abrir: (AsignaturaHorario) -> Unit = { sesion -> clase = horario.indexOfFirst { it === sesion } }
                if (matriz) {
                    val scroll = rememberScrollState()
                    val anchoDia = ((ancho.coerceAtMost(920.dp) - 72.dp) / 7).coerceAtLeast(120.dp)
                    val paso = with(LocalDensity.current) { (anchoDia + 4.dp).toPx() }
                    LaunchedEffect(hoy.codigo, paso) {
                        if (diaCentrado != hoy.codigo) {
                            val indice = HorarioAcademico.dias.indexOf(hoy.codigo).coerceAtLeast(0)
                            scroll.scrollTo((paso * indice).toInt())
                            diaCentrado = hoy.codigo
                        }
                    }
                    Row(Modifier.horizontalScroll(scroll), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        HorarioAcademico.dias.forEach { codigo ->
                            Panel(Modifier.width(anchoDia), destacado = codigo == hoy.codigo) {
                                TituloSeccion(nombreDia(codigo))
                                if (codigo == hoy.codigo) TextoSecundario("Hoy")
                                val clases = horario.filter { it.diaClase == codigo }
                                if (clases.isEmpty()) TextoSecundario("Sin clases")
                                clases.forEach { SesionHorario(it, abrir) }
                            }
                        }
                    }
                } else {
                    Selector("Día de la semana", dia, HorarioAcademico.dias,
                        { nombreDia(it) + if (it == hoy.codigo) " · Hoy" else "" }) { diaElegido = it }
                    val sesiones = horario.filter { it.diaClase == dia }
                    GrupoFilas(nombreDia(dia)) {
                        if (sesiones.isEmpty()) MensajeEstado("No hay clases este día", "Elige otro día para consultar tu horario.")
                        sesiones.forEach { SesionHorario(it, abrir) }
                    }
                }
                val otras = horario.filter { it.diaClase !in HorarioAcademico.dias }
                if (otras.isNotEmpty()) GrupoFilas("Sesiones sin día reconocido") { otras.forEach { SesionHorario(it, abrir) } }
            }
        }
    }
    horario.getOrNull(clase)?.let { sesion ->
        AlertDialog(
            onDismissRequest = { clase = -1 },
            title = { Text(sesion.nombreAsignatura) },
            text = {
                Column(Modifier.verticalScrollParaDetalle(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Código · ${sesion.codigo}")
                    Text("Grupo · ${sesion.grupo.ifBlank { "No especificado" }}")
                    Text("${nombreDia(sesion.diaClase)} · ${rango(sesion)}")
                    TextoSecundario("Franja de SIRA: ${sesion.horasClase}")
                    Text("Espacio · ${sesion.espacio.ifBlank { "No especificado" }}")
                }
            },
            confirmButton = { Button({ onTareas(sesion) }) { Text("Gestionar tareas") } },
            dismissButton = { TextButton({ clase = -1 }) { Text("Cerrar") } }
        )
    }
}

@Composable
private fun SesionHorario(sesion: AsignaturaHorario, abrir: (AsignaturaHorario) -> Unit) {
    FilaAccion(
        sesion.nombreAsignatura,
        "${rango(sesion)} · ${sesion.espacio.ifBlank { "Espacio por confirmar" }}",
        onClick = { abrir(sesion) }
    )
}

private fun nombreDia(codigo: String): String =
    nombresDia.getOrNull(HorarioAcademico.dias.indexOf(codigo)) ?: codigo.ifBlank { "Día sin especificar" }

private fun rango(sesion: AsignaturaHorario): String = "%02d:00–%02d:00".format(sesion.horaInicio, sesion.horaFin)

internal data class DiaActual(val codigo: String, val fecha: String)

@Composable
internal fun recordarDiaActual(): DiaActual {
    fun calcular(): DiaActual {
        val calendario = Calendar.getInstance()
        val dia = (calendario.get(Calendar.DAY_OF_WEEK) + 5) % 7
        return DiaActual(HorarioAcademico.dias[dia], fechaIso(calendario.time))
    }
    val dia by produceState(calcular()) {
        while (true) {
            value = calcular()
            // También refleja cambios de huso o fecha sin exigir reiniciar la app.
            delay(30_000)
        }
    }
    return dia
}
