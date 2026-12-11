package com.renea.psicologiauv.ui.pensum

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.R
import com.renea.psicologiauv.model.Asignatura
import com.renea.psicologiauv.model.EdicionMateria
import com.renea.psicologiauv.model.NotaImportada
import com.renea.psicologiauv.model.ProgramaM
import com.renea.psicologiauv.ui.common.*

private enum class Filtro(val texto: String, val aprobadas: Boolean?) {
    TODOS("Todas", null), APROBADAS("Aprobadas", true), PENDIENTES("No aprobadas", false)
}

private enum class Complemento { ELEGIR, ASIGNATURA, ACTIVIDAD }

@Composable
internal fun PantallaPensum(
    programa: ProgramaM,
    guardarMateria: suspend (Asignatura, EdicionMateria) -> Unit,
    eliminarMateria: suspend (Asignatura) -> Unit,
    agregar: suspend (String, Int, String?, Int, NotaImportada) -> Unit,
    onPracticas: () -> Unit,
    onTrabajoGrado: () -> Unit
) {
    val estudiante = checkNotNull(programa.estudiante)
    val semestres = programa.semestresDelPlan()
    var seleccionado by rememberSaveable { mutableStateOf<Int?>(null) }
    var mostrarFiltros by rememberSaveable { mutableStateOf(false) }
    var area by rememberSaveable { mutableStateOf<String?>(null) }
    var filtro by rememberSaveable { mutableStateOf(Filtro.TODOS) }
    var seleccionMateria by rememberSaveable { mutableIntStateOf(-1) }
    var agregarComplemento by rememberSaveable { mutableStateOf<Complemento?>(null) }
    var modulo by rememberSaveable { mutableStateOf<String?>(null) }
    val semestre = seleccionado?.takeIf { it in semestres } ?: programa.semestreEnCurso()
    val indice = semestres.indexOf(semestre)
    val filtradas = remember(programa, area, filtro, semestre) {
        programa.asignaturasFiltradas(area, filtro.aprobadas).filter { it.semestre == semestre }
    }
    val total = programa.totalAsignaturasSemestre(semestre)
    val hayFiltro = area != null || filtro != Filtro.TODOS
    val abrir: (Asignatura) -> Unit = { materia -> seleccionMateria = estudiante.asignaturas.indexOfFirst { it === materia } }
    val desplazar: (Int) -> Unit = { delta -> semestres.getOrNull(indice + delta)?.let { seleccionado = it } }

    Pagina {
        Panel(destacado = true) {
            Row(
                Modifier.fillMaxWidth().pointerInput(semestre, semestres) {
                    var distancia = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { distancia = 0f },
                        onDragEnd = {
                            val umbral = 56.dp.toPx()
                            if (distancia > umbral) desplazar(-1)
                            if (distancia < -umbral) desplazar(1)
                        },
                        onHorizontalDrag = { cambio, delta -> cambio.consume(); distancia += delta }
                    )
                },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton({ desplazar(-1) }, enabled = indice > 0) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Semestre anterior")
                }
                Box(Modifier.weight(1f)) {
                    Selector("Semestre", semestre, semestres, { "Semestre $it" }) { seleccionado = it }
                }
                IconButton({ desplazar(1) }, enabled = indice >= 0 && indice < semestres.lastIndex) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Semestre siguiente")
                }
            }
            val completado = programa.semestreCompletado(semestre)
            EtiquetaEstado(when {
                completado -> "Completado"
                semestre == programa.semestreEnCurso() -> "En curso"
                else -> "Pendiente"
            }, completado)
            val cantidad = pluralStringResource(R.plurals.asignaturas, total, total)
            TextoSecundario("$cantidad · ${programa.creditosTotalesSemestre(semestre)} créditos")
            HorizontalDivider(Modifier.padding(vertical = 4.dp))
            TituloSeccion("Consejo para el semestre $semestre")
            Text(programa.consejoPensum(semestre).texto)
            if (semestre == 8) TextButton(onPracticas) { Text("Ir a prácticas profesionales") }
            if (semestre == 9) TextButton(onTrabajoGrado) { Text("Ampliar en Trabajo de grado") }
        }

        TextButton({ mostrarFiltros = !mostrarFiltros }, Modifier.heightIn(min = 48.dp)) {
            Text(if (mostrarFiltros) "Ocultar filtros" else if (hayFiltro) "Filtros activos" else "Filtros")
        }
        if (mostrarFiltros) {
            Panel {
                Selector("Área", area, listOf<String?>(null) + programa.areasDelEstudiante(),
                    { it ?: "Todas las áreas" }) { area = it }
                Selector("Estado", filtro, Filtro.entries, Filtro::texto) { filtro = it }
                if (hayFiltro) TextButton({ area = null; filtro = Filtro.TODOS }) { Text("Limpiar filtros") }
            }
        }
        if (hayFiltro) TextoSecundario(listOfNotNull(area, filtro.takeUnless { it == Filtro.TODOS }?.texto).joinToString(" · "))

        GrupoFilas("Asignaturas") {
            if (filtradas.isEmpty()) {
                MensajeEstado(
                    if (hayFiltro) "Sin resultados" else "Sin asignaturas en este semestre",
                    if (hayFiltro) "Cambia o limpia los filtros para volver a ver las asignaturas."
                    else "Elige otro semestre para consultar sus materias."
                )
                if (hayFiltro) TextButton({ area = null; filtro = Filtro.TODOS }) { Text("Limpiar filtros") }
            } else {
                filtradas.forEach { materia -> FilaMateria(materia, onClick = { abrir(materia) }) }
            }
        }

        Panel {
            TituloSeccion("Créditos complementarios")
            val aprobados = programa.creditosComplementariosAprobados()
            Text("$aprobados de ${programa.creditosComplementarios} créditos")
            LinearProgressIndicator({ aprobados.toFloat() / programa.creditosComplementarios }, Modifier.fillMaxWidth())
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(programa.creditosComplementarios) { posicion ->
                    val materia = programa.asignaturaComplementariaParaCredito(posicion)
                    OutlinedButton(
                        onClick = { if (materia != null) abrir(materia) else agregarComplemento = Complemento.ELEGIR },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("Crédito ${posicion + 1}") }
                }
            }
            Button({ agregarComplemento = Complemento.ELEGIR }) {
                Icon(Icons.Filled.Add, null)
                Spacer(Modifier.width(8.dp))
                Text("Agregar complemento")
            }
            TextButton({ modulo = "Créditos complementarios" }) { Text("¿Qué son los créditos complementarios?") }
        }
        val complementos = estudiante.asignaturas.filter { it.complementaria || it.codigo == "402226M" }
        if (complementos.isNotEmpty()) {
            GrupoFilas("Actividades y asignaturas complementarias") {
                complementos.forEach { FilaMateria(it, onClick = { abrir(it) }) }
            }
        }
        GrupoFilas("Electivas") {
            Electivas(programa, abrir)
            TextButton({ modulo = "Electivas" }) { Text("Información sobre electivas") }
        }
        GrupoFilas("Idiomas") {
            FilasIdiomas(programa, abrir)
            TextButton({ modulo = "Idiomas" }) { Text("Información sobre idiomas") }
        }
        val otras = estudiante.asignaturas.filter {
            it.semestre !in semestres && !it.complementaria && !it.esElectivaOIdioma() && it.codigo != "402226M"
        }
        if (otras.isNotEmpty()) {
            GrupoFilas("Otras asignaturas del perfil") {
                otras.forEach { FilaMateria(it, "Registro en semestre ${it.semestre}") { abrir(it) } }
            }
        }
    }

    modulo?.let { titulo ->
        val texto = when (titulo) {
            "Créditos complementarios" -> "Son cinco créditos, conocidos como «créditos fantasma». Pueden certificarse con actividades académicas o extracurriculares como congresos, ponencias, eventos o asignaturas equivalentes."
            "Electivas" -> "El pénsum incluye dos electivas complementarias y cuatro profesionales. Las profesionales incluyen «Problemas actuales del individuo en la sociedad» y tres a elección. Las complementarias abarcan asignaturas formativas como baile, teatro o cine."
            else -> EXPLICACION_IDIOMAS
        }
        AlertDialog(onDismissRequest = { modulo = null }, title = { Text(titulo) }, text = { Text(texto) },
            confirmButton = { TextButton({ modulo = null }) { Text("Entendido") } })
    }

    when (agregarComplemento) {
        Complemento.ELEGIR -> AlertDialog(
            onDismissRequest = { agregarComplemento = null },
            title = { Text("Agregar créditos complementarios") },
            text = { Text("¿Vas a registrar una actividad o una asignatura?") },
            confirmButton = { Button({ agregarComplemento = Complemento.ASIGNATURA }) { Text("Asignatura") } },
            dismissButton = { TextButton({ agregarComplemento = Complemento.ACTIVIDAD }) { Text("Actividad") } }
        )
        Complemento.ASIGNATURA, Complemento.ACTIVIDAD -> FormularioComplemento(
            agregarComplemento == Complemento.ACTIVIDAD, semestre, agregar
        ) { agregarComplemento = null }
        null -> Unit
    }
    estudiante.asignaturas.getOrNull(seleccionMateria)?.let {
        EditorMateria(it, guardarMateria, eliminarMateria) { seleccionMateria = -1 }
    }
}

@Composable
internal fun FilaMateria(materia: Asignatura, detalle: String? = null, onClick: () -> Unit) {
    val estado = when {
        materia.aprobo() -> "Aprobada · ${materia.textoNota()}"
        !materia.sinNota() -> "Reprobada · ${materia.textoNota()}"
        materia.grupo.isNotBlank() -> "En curso · Grupo ${materia.grupo}"
        else -> "Pendiente"
    }
    FilaAccion(materia.nombre, listOfNotNull(materia.codigo, "$estado · ${materia.creditos} cr.", detalle)
        .joinToString(" · "), onClick = onClick)
}

@Composable
internal fun Electivas(programa: ProgramaM, abrir: (Asignatura) -> Unit) {
    val complementarias = programa.electivasComplementarias()
    val profesionales = listOf(programa.estudiante?.asignaturas?.find { it.codigo.trim() == "402197M" }) +
        programa.electivasProfesionalesIIaIV()
    (0..5).forEach { indice ->
        val etiqueta = if (indice < 2) "Complementaria ${ROMANOS[indice]}" else "Profesional ${ROMANOS[indice - 2]}"
        val materia = if (indice < 2) complementarias.getOrNull(indice) else profesionales.getOrNull(indice - 2)
        if (materia != null) FilaMateria(materia, etiqueta) { abrir(materia) }
        else TextoSecundario("Electiva $etiqueta · Sin asignatura registrada", Modifier.padding(12.dp))
    }
}

internal val ROMANOS = listOf("I", "II", "III", "IV")

internal const val EXPLICACION_IDIOMAS =
    "Para optar al título debes completar dos niveles de un idioma extranjero. Además de inglés, puedes cursar otro idioma ofertado por la Universidad."

@Composable
internal fun FilasIdiomas(programa: ProgramaM, abrir: (Asignatura) -> Unit) {
    val idiomas = programa.datosIdiomas()
    listOf(idiomas.idiomasICandidatas, idiomas.idiomasIICandidatas).forEachIndexed { indice, candidatas ->
        val activa = programa.materiaIdiomaActiva(candidatas)
        if (activa == null) TextoSecundario("Idiomas ${ROMANOS[indice]} · Sin registro", Modifier.padding(12.dp))
        else FilaMateria(activa) { abrir(activa) }
        candidatas.filter { it !== activa }.forEach { FilaMateria(it) { abrir(it) } }
    }
}

@Composable
internal fun PantallaIdiomas(programa: ProgramaM, editar: suspend (Asignatura, EdicionMateria) -> Unit) {
    val asignaturas = programa.estudiante?.asignaturas.orEmpty()
    var seleccion by rememberSaveable { mutableIntStateOf(-1) }
    Pagina {
        MensajeEstado("Dos niveles de idioma extranjero", EXPLICACION_IDIOMAS)
        FilasIdiomas(programa) { materia -> seleccion = asignaturas.indexOfFirst { it === materia } }
    }
    asignaturas.getOrNull(seleccion)?.let { EditorMateria(it, editar, null) { seleccion = -1 } }
}
