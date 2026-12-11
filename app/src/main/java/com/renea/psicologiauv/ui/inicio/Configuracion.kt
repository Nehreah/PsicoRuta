package com.renea.psicologiauv.ui.inicio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.R
import com.renea.psicologiauv.data.AjustesApp
import com.renea.psicologiauv.data.ModoTema
import com.renea.psicologiauv.model.Estudiante
import com.renea.psicologiauv.model.LineaProfesional
import com.renea.psicologiauv.ui.common.*

@Composable
internal fun Configuracion(
    estudiante: Estudiante,
    ajustes: AjustesApp,
    onTema: (ModoTema) -> Unit,
    onNeutro: (Boolean) -> Unit,
    guardarPerfil: suspend (String, Int, String) -> Unit,
    restablecer: suspend () -> Unit,
    onRespaldo: () -> Unit,
    onVolver: () -> Unit
) {
    var nombre by rememberSaveable(estudiante.nombre) { mutableStateOf(estudiante.nombre) }
    var codigo by rememberSaveable(estudiante.codigo) { mutableStateOf(estudiante.codigo.takeIf { it > 0 }?.toString().orEmpty()) }
    var linea by rememberSaveable(estudiante.linea) { mutableStateOf(LineaProfesional.desde(estudiante.linea)) }
    var confirmarRestablecer by rememberSaveable { mutableStateOf(false) }
    val operacion = recordarOperacion()
    val modificado = nombre != estudiante.nombre ||
        codigo != estudiante.codigo.takeIf { it > 0 }?.toString().orEmpty() ||
        linea != LineaProfesional.desde(estudiante.linea)
    val codigoNumero = codigo.trim().toIntOrNull()
    val codigoIncorrecto = codigo.isNotBlank() && (codigoNumero == null || codigoNumero <= 0)
    val salir = ProtegerSalida(modificado, operacion.ocupada, onVolver)

    Pagina(Modifier.imePadding()) {
        Panel {
            TituloSeccion("Datos personales")
            OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre completo") },
                modifier = Modifier.fillMaxWidth(), singleLine = true, enabled = !operacion.ocupada)
            OutlinedTextField(
                codigo, { codigo = it },
                label = { Text("Código estudiantil") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true, enabled = !operacion.ocupada, isError = codigoIncorrecto,
                supportingText = if (codigoIncorrecto) { { Text("Escribe un número entero mayor que cero.") } } else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Selector("Línea profesional", linea, listOf(LineaProfesional.NINGUNA) + LineaProfesional.opciones,
                LineaProfesional::etiqueta, habilitado = !operacion.ocupada) { linea = it }
            AvisoError(operacion.error)
            Button(
                onClick = {
                    operacion.ejecutar("No se pudo guardar el perfil. Puedes reintentar.") {
                        guardarPerfil(nombre.trim(), codigoNumero ?: estudiante.codigo, linea.nombre)
                        onVolver()
                    }
                },
                enabled = modificado && !codigoIncorrecto && !operacion.ocupada,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) { Text(stringResource(R.string.guardar)) }
            TextButton(salir, enabled = !operacion.ocupada) { Text(stringResource(R.string.cancelar)) }
        }

        Panel {
            TituloSeccion("Apariencia")
            Selector("Modo de color", ajustes.tema, ModoTema.entries, ModoTema::etiqueta, onSeleccionar = onTema)
            Row(
                Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    .toggleable(ajustes.temaNeutro, role = Role.Switch, onValueChange = onNeutro),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Tema neutro")
                    TextoSecundario("Quita el acento de color sin cambiar tu línea profesional.")
                }
                Switch(ajustes.temaNeutro, onCheckedChange = null)
            }
        }

        GrupoFilas("Datos locales") {
            FilaAccion(stringResource(R.string.respaldo), "Exporta o restaura tu perfil", onClick = onRespaldo)
            TextButton(
                onClick = { confirmarRestablecer = true },
                enabled = !operacion.ocupada,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) { Text("Restablecer perfil") }
        }
    }

    if (confirmarRestablecer) {
        Confirmacion(
            "¿Restablecer el perfil?",
            "Se reemplazarán el perfil, las materias y el avance por el pénsum inicial. Las tareas, preferencias y archivos de Descargas se conservan.",
            "Restablecer perfil",
            onCancelar = { confirmarRestablecer = false },
            onConfirmar = {
                confirmarRestablecer = false
                operacion.ejecutar("No se pudo restablecer el perfil.") { restablecer(); onVolver() }
            },
            destructiva = true
        )
    }
}

@Composable
internal fun SelectorLineaActual(
    lineaActual: String, guardar: suspend (String) -> Unit, onVolver: () -> Unit
) {
    val operacion = recordarOperacion()
    var seleccion by rememberSaveable { mutableStateOf(LineaProfesional.desde(lineaActual)) }
    val salir = ProtegerSalida(seleccion != LineaProfesional.desde(lineaActual), operacion.ocupada, onVolver)
    Pagina {
        TextoSecundario("La línea del perfil personaliza el tema y se usa para evaluar tus prácticas.")
        Panel {
            OpcionesRadio(listOf(LineaProfesional.NINGUNA) + LineaProfesional.opciones,
                seleccion, LineaProfesional::etiqueta) { if (!operacion.ocupada) seleccion = it }
        }
        AvisoError(operacion.error)
        Button(
            onClick = { operacion.ejecutar("No se pudo guardar la línea.") { guardar(seleccion.nombre); onVolver() } },
            enabled = !operacion.ocupada
        ) { Text(stringResource(R.string.guardar)) }
        TextButton(salir, enabled = !operacion.ocupada) { Text(stringResource(R.string.cancelar)) }
    }
}
