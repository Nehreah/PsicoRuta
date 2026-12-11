package com.renea.psicologiauv.ui.practicas

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.model.Asignatura
import com.renea.psicologiauv.model.EdicionMateria
import com.renea.psicologiauv.model.LineaProfesional
import com.renea.psicologiauv.model.ProgramaM
import com.renea.psicologiauv.ui.common.*
import com.renea.psicologiauv.ui.pensum.EditorMateria
import com.renea.psicologiauv.ui.pensum.Electivas
import com.renea.psicologiauv.ui.pensum.FilaMateria
import com.renea.psicologiauv.ui.pensum.ROMANOS

@Composable
internal fun PantallaPracticasIntro(programa: ProgramaM, onEvaluar: () -> Unit) {
    val cumple = programa.requisitosInicioPracticasCompletos()
    Pagina {
        Panel(destacado = true) {
            Text("Aplica lo que has aprendido", style = MaterialTheme.typography.headlineSmall)
            Text("Las prácticas son el espacio para integrar conocimientos, habilidades y competencias bajo supervisión profesional.")
            EtiquetaEstado(if (cumple) "Cumples los requisitos" else "Aún faltan requisitos", cumple)
            Button(onEvaluar, Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Evaluar requisitos") }
        }
        Panel {
            TituloSeccion("Líneas y modalidades")
            TextoSecundario("Para iniciar, elige una de las cuatro líneas de profesionalización en una de sus cinco modalidades:")
            Text("• Social\n• Organizacional\n• Educativa\n• Clínica o Neuropsicología")
        }
    }
}

@Composable
internal fun PantallaPracticas(programa: ProgramaM, editar: suspend (Asignatura, EdicionMateria) -> Unit) {
    val asignaturas = programa.estudiante?.asignaturas.orEmpty()
    var linea by rememberSaveable { mutableStateOf(LineaProfesional.desde(programa.estudiante?.linea)) }
    var seleccion by rememberSaveable { mutableIntStateOf(-1) }
    var info by rememberSaveable { mutableStateOf<String?>(null) }
    val apto = programa.requisitosInicioPracticasCompletos(linea.nombre)
    val abrir: (Asignatura) -> Unit = { materia -> seleccion = asignaturas.indexOfFirst { it === materia } }
    val creditos = programa.creditosDeProfesionalizacion()
    val lineas = programa.avanceLineasProfundizacion()
    val electivas = programa.estadosElectivasPensum().count { it }

    Pagina {
        Panel(destacado = true) {
            TituloSeccion("¿Puedes iniciar tus prácticas?")
            EtiquetaEstado(if (apto) "Cumple requisitos" else "Requisitos pendientes", apto)
            Selector("Evaluar para", linea, listOf(LineaProfesional.NINGUNA) + LineaProfesional.opciones,
                LineaProfesional::etiqueta) { linea = it }
            TextoSecundario("Esta consulta no cambia la línea elegida en tu perfil.")
        }

        GrupoFilas("Asignaturas básicas") {
            val requisitos = listOf(
                Triple("Ética del ejercicio profesional", "402203M", programa.requisitosPracticasEtica()),
                Triple("Evaluación y Diagnóstico Psicológico", "402204M", programa.requisitosPracticasDiagnostico()),
                Triple("Práctica de Fundamentación Profesional I", "402212M", programa.requisitosPracticasFundamentacionI()),
                Triple("Práctica de Fundamentación Profesional II", "402221M", programa.requisitosPracticasFundamentacionII())
            )
            requisitos.forEach { (nombre, codigo, cumple) ->
                val materia = asignaturas.firstOrNull { it.codigo == codigo }
                if (materia != null) FilaMateria(materia) { abrir(materia) }
                else TextoSecundario("$nombre · ${if (cumple) "Aprobada" else "Pendiente"}", Modifier.padding(12.dp))
            }
            TextButton({ info = "Asignaturas básicas" }) { Text("Ver explicación") }
        }

        GrupoFilas("Profesionalización") {
            Panel {
                Text("$creditos de ${programa.creditosProfesionales} créditos requeridos")
                LinearProgressIndicator({ (creditos.toFloat() / programa.creditosProfesionales).coerceIn(0f, 1f) },
                    Modifier.fillMaxWidth())
            }
            val profesionales = asignaturas.filter { it.componente.contains("Profesionalización", ignoreCase = true) }
            AcordeonMaterias("Ver asignaturas de profesionalización", profesionales, abrir)
            TextButton({ info = "Profesionalización" }) { Text("Ver explicación") }
        }

        GrupoFilas("Líneas profesionales") {
            listOf("Educativa", "Social", "Organizacional", "Clínica/NeuroClínica").forEach { nombre ->
                val avance = lineas[nombre]
                val materia = avance?.let { logrado ->
                    programa.asignaturasDeLinea(logrado.opcion).firstOrNull { it.nombre == logrado.asignatura }
                } ?: if (nombre == "Clínica/NeuroClínica") {
                    programa.asignaturasDeLinea("Clínica").firstOrNull() ?: programa.asignaturasDeLinea("NeuroClínica").firstOrNull()
                } else programa.asignaturasDeLinea(nombre).firstOrNull()
                val resultado = avance?.let { "Cumplido · ${it.textoNivel()}" } ?: "Pendiente"
                if (materia == null) TextoSecundario("$nombre · $resultado", Modifier.padding(12.dp))
                else FilaAccion(nombre, "$resultado · ${materia.nombre}", onClick = { abrir(materia) })
            }
            TextButton({ info = "Líneas profesionales" }) { Text("Ver explicación") }
        }

        GrupoFilas("Electivas") {
            TextoSecundario("$electivas de 6 electivas aprobadas. Puedes iniciar debiendo hasta dos.")
            Electivas(programa, abrir)
            TextButton({ info = "Electivas" }) { Text("Ver explicación") }
        }

        GrupoFilas("Niveles de tu práctica") {
            if (linea == LineaProfesional.NINGUNA) {
                MensajeEstado("Selecciona una línea", "Elige una modalidad arriba para consultar sus tres niveles.")
            } else {
                val materiasLinea = programa.asignaturasDeLinea(linea.nombre)
                (0..2).forEach { indice ->
                    val nivel = "Nivel ${ROMANOS[indice]}"
                    val materiasNivel = materiasLinea.filter { it.nombre.trim().substringAfterLast(' ') == ROMANOS[indice] }
                    if (materiasNivel.isEmpty()) TextoSecundario("$nivel · Sin registro", Modifier.padding(12.dp))
                    materiasNivel.forEach { FilaMateria(it, nivel) { abrir(it) } }
                }
            }
            TextButton({ info = "Niveles de tu práctica" }) { Text("Ver explicación") }
        }
    }
    info?.let { titulo ->
        val texto = when (titulo) {
            "Asignaturas básicas" -> "Ética, Evaluación y Diagnóstico y las dos prácticas de fundamentación son indispensables para iniciar las prácticas profesionales supervisadas."
            "Profesionalización" -> "Debes aprobar al menos 27 créditos en asignaturas de las líneas profesionales."
            "Líneas profesionales" -> "Debes aprobar al menos un nivel en cada una de las cuatro líneas. Clínica y Neuropsicología cuentan como una sola para este requisito general."
            "Electivas" -> "Las profesionales incluyen «Problemas actuales del individuo en la sociedad» y tres asignaturas a elección. Las complementarias incluyen otras actividades o asignaturas formativas."
            else -> "En la modalidad donde harás tus prácticas necesitas aprobar los niveles I, II y III. Clínica y Neuroclínica son independientes para este requisito."
        }
        AlertDialog(onDismissRequest = { info = null }, title = { Text(titulo) }, text = { Text(texto) },
            confirmButton = { TextButton({ info = null }) { Text("Entendido") } })
    }
    asignaturas.getOrNull(seleccion)?.let { EditorMateria(it, editar, null) { seleccion = -1 } }
}

@Composable
private fun AcordeonMaterias(titulo: String, materias: List<Asignatura>, abrir: (Asignatura) -> Unit) {
    var abierto by rememberSaveable { mutableStateOf(false) }
    TextButton({ abierto = !abierto }) { Text(if (abierto) "Ocultar asignaturas" else titulo) }
    if (abierto) {
        if (materias.isEmpty()) TextoSecundario("Sin asignaturas registradas.")
        materias.forEach { FilaMateria(it) { abrir(it) } }
    }
}
