package com.renea.psicologiauv.gui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.academico.BusquedaPensum
import com.renea.psicologiauv.model.Asignatura

/** Búsqueda global independiente de los filtros y el semestre activo. */
@Composable
internal fun DialogoBuscarAsignaturaPensum(
    materias: List<Asignatura>,
    onCerrar: () -> Unit,
    onSeleccionar: (Asignatura) -> Unit
) {
    var consulta by rememberSaveable { mutableStateOf("") }
    val resultados = remember(materias, consulta) { BusquedaPensum.buscar(materias, consulta) }

    DialogoTematicoGui(
        onDismissRequest = onCerrar,
        title = { Text("Buscar asignatura") },
        confirmButton = { TextButton(onClick = onCerrar) { Text("Cerrar") } },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = consulta,
                    onValueChange = { consulta = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nombre o código") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = if (consulta.isNotEmpty()) {
                        { IconButton(onClick = { consulta = "" }) { Icon(Icons.Default.Close, "Limpiar búsqueda") } }
                    } else null
                )
                when {
                    consulta.isBlank() -> Text("Busca en todos los semestres.", style = MaterialTheme.typography.bodySmall)
                    resultados.isEmpty() -> Text("No se encontraron asignaturas.", style = MaterialTheme.typography.bodyMedium)
                    else -> {
                        Text("${resultados.size} coincidencias", style = MaterialTheme.typography.labelMedium)
                        LazyColumn(Modifier.fillMaxWidth().heightIn(max = 300.dp)) {
                            items(resultados) { materia ->
                                Column(
                                    Modifier.fillMaxWidth().clickable(role = Role.Button) { onSeleccionar(materia) }
                                        .heightIn(min = 48.dp).padding(vertical = 9.dp, horizontal = 4.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(materia.nombre, style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                    val codigo = materia.codigo.trim().ifBlank { "-" }
                                    Text("$codigo · Semestre ${materia.textoSemestre()}",
                                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                        }
                    }
                }
            }
        }
    )
}
