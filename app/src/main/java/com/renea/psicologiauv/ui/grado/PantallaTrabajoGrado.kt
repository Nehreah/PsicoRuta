package com.renea.psicologiauv.ui.grado

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.model.ProgramaM
import com.renea.psicologiauv.ui.common.*

private data class Hito(val periodo: String, val titulo: String, val descripcion: String)

private val hitos = listOf(
    Hito("Semestre VII", "Seminario de Trabajo de Grado I",
        "Exploras temas y enfoques según las líneas del Instituto. Cierras con el Anteproyecto, avalado por tu Director."),
    Hito("Semestre VIII", "Seminario de Trabajo de Grado II",
        "Elaboras el Proyecto con tu Director, lo entregas a la Dirección del Programa y lo sustentas ante dos jurados."),
    Hito("Semestre IX", "Trabajo de Grado I",
        "Ejecutas el proyecto y entregas «Avances del Trabajo de Grado»; el Director conceptúa Aprobado o Desaprobado."),
    Hito("Semestre X", "Trabajo de Grado II",
        "Entregas el «Informe final» a los dos jurados para su sustentación.")
)

@Composable
internal fun PantallaTrabajoGrado(programa: ProgramaM, onVerReglamento: () -> Unit) {
    var director by rememberSaveable { mutableStateOf(false) }
    val pendientes = programa.requisitosInicioTrabajoGrado().filterNot { it.second }.map { it.first }
    Pagina {
        Panel(destacado = true) {
            TituloSeccion("¿Puedes iniciar?")
            EtiquetaEstado(if (pendientes.isEmpty()) "Requisitos completos" else "Requisitos pendientes", pendientes.isEmpty())
            if (pendientes.isEmpty()) Text("Cumples con todas las asignaturas básicas para iniciar el ciclo de Trabajo de Grado.")
            else {
                Text(if (pendientes.size == 1) "Te falta aprobar:" else "Te faltan por aprobar:")
                pendientes.forEach { Text("• $it") }
            }
        }
        FilaAccion("Cómo elegir director y línea", "Tres pasos para orientar tu proyecto") { director = true }
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            TituloSeccion("Ruta por semestres")
            hitos.forEachIndexed { indice, hito ->
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.small) {
                        Text("${indice + 1}", Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.titleMedium)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextoSecundario(hito.periodo)
                        TituloSeccion(hito.titulo)
                        Text(hito.descripcion, style = MaterialTheme.typography.bodyMedium)
                        if (indice < hitos.lastIndex) HorizontalDivider(Modifier.padding(top = 8.dp))
                    }
                }
            }
        }
        Button(onVerReglamento, Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Ver reglamento completo") }
    }

    if (director) AlertDialog(
        onDismissRequest = { director = false },
        title = { Text("Director y línea de investigación") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Punto("1. Línea", "Elige un tema afín a las líneas de investigación y prácticas del Instituto.")
                Punto("2. Director", "Acuerda con un docente del Instituto o de la Universidad que acepte dirigirte.")
                Punto("3. Oficialización", "Las áreas relacionadas avalan y la Dirección del Programa lo oficializa. Si es externo, lo autoriza el Comité de Programa.")
            }
        },
        confirmButton = { TextButton({ director = false }) { Text("Entendido") } }
    )
}

@Composable
internal fun SeccionTrabajoGrado(
    titulo: String,
    icono: ImageVector,
    abierta: Boolean,
    alternar: () -> Unit,
    modifier: Modifier = Modifier,
    contenido: @Composable () -> Unit
) {
    Column {
        ListItem(
            headlineContent = { TituloSeccion(titulo) },
            leadingContent = { Icon(icono, null, tint = MaterialTheme.colorScheme.primary) },
            trailingContent = { Icon(if (abierta) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null) },
            modifier = modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Button, onClick = alternar)
                .semantics { stateDescription = if (abierta) "Expandido" else "Contraído" }
        )
        if (abierta) Panel { contenido() }
        HorizontalDivider()
    }
}

@Composable
internal fun Texto(texto: String) { Text(texto, style = MaterialTheme.typography.bodyLarge) }

@Composable
internal fun Punto(titulo: String, texto: String) {
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("$titulo. ") }
            append(texto)
        },
        style = MaterialTheme.typography.bodyLarge
    )
}

@Composable
internal fun Opciones(vararg opciones: Pair<String, String>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        opciones.forEach { (nombre, descripcion) ->
            Punto(nombre, descripcion)
        }
    }
}
