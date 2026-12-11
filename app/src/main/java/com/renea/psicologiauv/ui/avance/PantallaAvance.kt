package com.renea.psicologiauv.ui.avance

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.model.ProgramaM
import com.renea.psicologiauv.ui.common.*
import kotlinx.coroutines.delay

@Composable
internal fun PantallaAvance(
    programa: ProgramaM,
    cambiarSemestre: suspend (Int, Boolean?) -> Unit,
    onIdiomas: () -> Unit,
    onGrado: () -> Unit,
    onInforme: () -> Unit
) {
    var semestre by rememberSaveable { mutableStateOf<Int?>(null) }
    val materias = programa.estudiante?.asignaturas.orEmpty()
    val notas = remember(materias) { materias.filter { it.nota > 0f && it.notaEspecial == null }.map { it.nota } }
    val progreso = programa.avanceCarrera()
    val operacion = recordarOperacion()

    Pagina {
        Panel(destacado = true) {
            TextoSecundario("CRÉDITOS DE CARRERA")
            Text("${programa.creditosQueSirvenParaCarrera()} de ${programa.creditosCarrera}",
                style = MaterialTheme.typography.displaySmall)
            LinearProgressIndicator({ progreso / 100f }, Modifier.fillMaxWidth())
            Text("${progreso.toInt()} % de avance · ${programa.creditosFaltantesCarrera()} créditos por completar")
        }

        GrupoFilas("Estadísticas académicas") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Dato("Promedio general", promedio(programa.promedioGeneral()))
                Dato("Nota más alta", notas.maxOrNull()?.let { "%.1f".format(it) } ?: "—")
                Dato("Nota más baja", notas.minOrNull()?.let { "%.1f".format(it) } ?: "—")
                Dato("Materias aprobadas", materias.count { it.aprobo() }.toString())
            }
        }

        GrupoFilas("Semestres") {
            TextoSecundario("${(1..10).count(programa::semestreCompletado)} de 10 semestres del plan completados")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                programa.semestresDelPlan().forEach { numero ->
                    val etiqueta = if (numero == 11) "Adicional · 11" else "Semestre $numero"
                    val estado = if (programa.semestreCompletado(numero)) "Completado" else "Pendiente"
                    FilterChip(
                        selected = semestre == numero,
                        onClick = { semestre = numero.takeUnless { semestre == it } },
                        label = { Text("$etiqueta · $estado") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
            semestre?.takeIf { it in programa.semestresDelPlan() }?.let { numero ->
                Panel {
                    TituloSeccion("Semestre $numero")
                    Text("Promedio: ${promedio(programa.promedioSemestre(numero))}")
                    Text("Asignaturas cursadas: ${programa.asignaturasCursadasSemestre(numero)}/${programa.totalAsignaturasSemestre(numero)}")
                    Text("Créditos aprobados: ${programa.creditosAprobadosSemestre(numero)}/${programa.creditosTotalesSemestre(numero)}")
                    val manual = programa.estadoSemestreManual(numero) != null
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Semestre completado")
                            TextoSecundario(if (manual) "Ajustado manualmente" else "Calculado según tus notas")
                        }
                        Switch(
                            checked = programa.semestreCompletado(numero),
                            onCheckedChange = { valor ->
                                operacion.ejecutar("No se pudo guardar el semestre.") { cambiarSemestre(numero, valor) }
                            },
                            enabled = !operacion.ocupada
                        )
                    }
                    if (manual) TextButton(
                        { operacion.ejecutar("No se pudo restaurar el cálculo.") { cambiarSemestre(numero, null) } },
                        enabled = !operacion.ocupada
                    ) { Text("Volver al cálculo automático") }
                    AvisoError(operacion.error)
                }
            }
        }

        Panel {
            TituloSeccion("Avance por área")
            programa.avanceAreas().forEach { (area, porcentaje) ->
                Text(area)
                TextoSecundario("${porcentaje.toInt()} %")
                LinearProgressIndicator({ porcentaje / 100f }, Modifier.fillMaxWidth())
            }
        }

        GrupoFilas("Requisitos y documentos") {
            FilaAccion("Idiomas", "Consulta los dos niveles", Icons.Filled.Translate, onIdiomas)
            FilaAccion("Candidatura a grado", if (programa.cumpleRequisitosGrado()) "Requisitos completos" else "Consulta qué te falta",
                Icons.Filled.School, onGrado)
            FilaAccion("Generar informe PDF", icono = Icons.Filled.Description, onClick = onInforme)
        }
        ConsejosCampus()
    }
}

@Composable
private fun Dato(titulo: String, valor: String) {
    Column(Modifier.widthIn(min = 130.dp).padding(vertical = 8.dp)) {
        TextoSecundario(titulo)
        Text(valor, style = MaterialTheme.typography.headlineSmall)
    }
}

private fun promedio(valor: Float): String = if (valor > 0f) "%.2f".format(valor) else "—"

@Composable
private fun ConsejosCampus() {
    var actual by rememberSaveable { mutableIntStateOf(0) }
    var pausado by rememberSaveable { mutableStateOf(false) }
    val lista = rememberSaveable { ArrayList(consejos.shuffled()) }
    LaunchedEffect(pausado) {
        while (!pausado) {
            delay(10_000)
            actual = (actual + 1) % lista.size
        }
    }
    Panel {
        TituloSeccion("Consejo de campus")
        Text(lista[actual])
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton({ pausado = !pausado }) { Text(if (pausado) "Reanudar" else "Pausar") }
            TextButton({ actual = (actual + 1) % lista.size }) { Text("Siguiente consejo") }
        }
    }
}

private val consejos = listOf(
    "Habito el campus y limpio los espacios que uso.",
    "No soy cochinx, no dejo restos tirados en ningún espacio de mi universidad.",
    "Respeto a mis compañerxs y espero que también me respeten a mí.",
    "Cuido las zonas verdes, porque son zonas de vida.",
    "El piso NO es basurero. Uso los botes de basura porque amo mi universidad.",
    "Bajo el volumen en espacios de estudio compartidos.",
    "Respeto a mis compañerxs en su diversidad.",
    "Si lo ensucio, lo limpio.",
    "Si ofendo a un compañerx, me disculpo.",
    "No dejo basura «para después»: el después siempre se convierte en nunca.",
    "Mi libertad termina donde empieza la libertad de lxs demás.",
    "Cuido a los animales que habitan el campus y no los molesto ni alimento irresponsablemente.",
    "No normalizo el acoso, la discriminación ni las burlas. Apoyo a quien lo necesita.",
    "Todo lo hago desde el respeto y los buenos deseos.",
    "La digna rabia y la protesta social son consignas justas.",
    "Después de sexto semestre parece que la universidad y la vida pesan más; apóyate en tus compañerxs."
)
