package com.renea.psicologiauv.ui.pensum

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.R
import com.renea.psicologiauv.model.Asignatura
import com.renea.psicologiauv.model.EdicionMateria
import com.renea.psicologiauv.model.NotaImportada
import com.renea.psicologiauv.ui.common.*

private val marcas = listOf("C.U", "E.X", "A.P")

private fun marcaEspecial(valor: String): String? {
    val normalizado = valor.trim().uppercase().replace(".", "")
    return marcas.firstOrNull { it.replace(".", "") == normalizado }
}

@Composable
internal fun EditorMateria(
    materia: Asignatura,
    guardar: suspend (Asignatura, EdicionMateria) -> Unit,
    eliminar: (suspend (Asignatura) -> Unit)?,
    onCerrar: () -> Unit
) {
    var nombre by rememberSaveable { mutableStateOf(materia.nombre) }
    var codigo by rememberSaveable { mutableStateOf(materia.codigo) }
    var semestre by rememberSaveable { mutableStateOf(materia.semestre.toString()) }
    var creditos by rememberSaveable { mutableStateOf(materia.creditos.toString()) }
    var nota by rememberSaveable { mutableStateOf(materia.nota.takeIf { it > 0f && materia.notaEspecial == null }?.toString().orEmpty()) }
    var marca by rememberSaveable { mutableStateOf(materia.notaEspecial) }
    var mostrarEliminar by rememberSaveable { mutableStateOf(false) }
    var mostrarSalida by rememberSaveable { mutableStateOf(false) }
    val operacion = recordarOperacion()
    val editada = nombre != materia.nombre || codigo != materia.codigo ||
        semestre != materia.semestre.toString() || creditos != materia.creditos.toString() ||
        marca != materia.notaEspecial || (marca == null && (notaNumero(nota) ?: 0f) != materia.nota)
    val cancelar = {
        if (!operacion.ocupada) {
            if (editada) mostrarSalida = true else onCerrar()
        }
    }
    val semestreNumero = semestre.trim().toIntOrNull()
    val creditosNumero = creditos.trim().toIntOrNull()
    val semestreValido = semestreNumero != null && (semestreNumero == materia.semestre || semestreNumero in 0..15)
    val creditosValidos = creditosNumero != null && (creditosNumero == materia.creditos || creditosNumero >= 0)
    val valorNota = notaNumero(nota)
    val notaValida = marca != null || (valorNota != null && valorNota in 0f..5f)

    AlertDialog(
        onDismissRequest = cancelar,
        title = { Text("Editar asignatura") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (materia.permiteCambiarNombre()) {
                    OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre") }, enabled = !operacion.ocupada)
                } else {
                    TituloSeccion(materia.nombre)
                }
                if (materia.permiteCambiarCodigo()) {
                    OutlinedTextField(codigo, { codigo = it }, label = { Text("Código") }, enabled = !operacion.ocupada)
                } else {
                    TextoSecundario("Código · ${materia.codigo}")
                }
                CampoEntero(semestre, { semestre = it }, "Semestre", !semestreValido, !operacion.ocupada)
                if (materia.esElectivaOIdioma()) {
                    CampoEntero(creditos, { creditos = it }, "Créditos", !creditosValidos, !operacion.ocupada)
                } else {
                    TextoSecundario("${materia.creditos} créditos")
                }
                CamposNota(
                    nota, marca, !notaValida, !operacion.ocupada,
                    onTexto = {
                        marca = marcaEspecial(it)
                        nota = if (marca == null) it else ""
                    },
                    onMarca = {
                        marca = it.takeUnless { elegida -> elegida == marca }
                        nota = ""
                    }
                )
                TextButton(
                    onClick = {
                        operacion.ejecutar("No se pudo reiniciar la nota.") {
                            guardar(materia, EdicionMateria(materia.nombre, materia.codigo, materia.semestre,
                                materia.creditos, NotaImportada.Numerica(0f)))
                            onCerrar()
                        }
                    },
                    enabled = !operacion.ocupada && !materia.sinNota()
                ) { Text("Reiniciar nota") }
                if (materia.complementaria && eliminar != null) {
                    TextButton(
                        onClick = { mostrarEliminar = true },
                        enabled = !operacion.ocupada,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) { Text("Eliminar complemento") }
                }
                AvisoError(operacion.error)
            }
        },
        dismissButton = { TextButton(cancelar, enabled = !operacion.ocupada) { Text(stringResource(R.string.cancelar)) } },
        confirmButton = {
            Button(
                onClick = {
                    operacion.ejecutar("No se pudo guardar la asignatura.") {
                        guardar(materia, EdicionMateria(nombre, codigo, checkNotNull(semestreNumero),
                            checkNotNull(creditosNumero), marca?.let(NotaImportada::Especial)
                                ?: NotaImportada.Numerica(checkNotNull(valorNota))))
                        onCerrar()
                    }
                },
                enabled = !operacion.ocupada && nombre.isNotBlank() && codigo.isNotBlank() &&
                    semestreValido && creditosValidos && notaValida
            ) { Text(stringResource(R.string.guardar)) }
        }
    )
    if (mostrarSalida) {
        Confirmacion("¿Descartar cambios?", "La asignatura conservará sus datos anteriores.", "Descartar",
            { mostrarSalida = false }, onCerrar)
    }
    if (mostrarEliminar && eliminar != null) {
        Confirmacion("¿Eliminar este complemento?", materia.nombre, "Eliminar",
            onCancelar = { mostrarEliminar = false },
            onConfirmar = {
                mostrarEliminar = false
                operacion.ejecutar("No se pudo eliminar el complemento.") { eliminar(materia); onCerrar() }
            }, destructiva = true)
    }
}

@Composable
internal fun FormularioComplemento(
    actividad: Boolean,
    semestreInicial: Int,
    guardar: suspend (String, Int, String?, Int, NotaImportada) -> Unit,
    onCerrar: () -> Unit
) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var codigo by rememberSaveable { mutableStateOf("") }
    var semestre by rememberSaveable { mutableStateOf(semestreInicial.toString()) }
    var creditos by rememberSaveable { mutableStateOf("") }
    var nota by rememberSaveable { mutableStateOf("") }
    var marca by rememberSaveable { mutableStateOf<String?>(null) }
    var mostrarSalida by rememberSaveable { mutableStateOf(false) }
    val operacion = recordarOperacion()
    val cancelar = {
        if (!operacion.ocupada) {
            if (nombre.isNotEmpty() || codigo.isNotEmpty() || creditos.isNotEmpty() || nota.isNotEmpty() ||
                marca != null || semestre != semestreInicial.toString()) mostrarSalida = true
            else onCerrar()
        }
    }
    val creditosValidos = creditos.trim().toIntOrNull()?.let { it >= 0 } == true
    val semestreValido = semestre.trim().toIntOrNull()?.let { it in 0..15 } == true
    val valorNota = notaNumero(nota)
    val notaValida = marca != null || (valorNota != null && valorNota in 0f..5f)
    AlertDialog(
        onDismissRequest = cancelar,
        title = { Text(if (actividad) "Agregar actividad" else "Agregar asignatura") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre") }, enabled = !operacion.ocupada)
                CampoEntero(creditos, { creditos = it }, "Créditos", creditos.isNotBlank() && !creditosValidos, !operacion.ocupada)
                if (!actividad) {
                    OutlinedTextField(codigo, { codigo = it }, label = { Text("Código") }, enabled = !operacion.ocupada)
                    CampoEntero(semestre, { semestre = it }, "Semestre", !semestreValido, !operacion.ocupada)
                    CamposNota(nota, marca, !notaValida, !operacion.ocupada,
                        onTexto = { marca = marcaEspecial(it); nota = if (marca == null) it else "" },
                        onMarca = { marca = it.takeUnless { opcion -> opcion == marca }; nota = "" })
                } else {
                    TextoSecundario("La actividad se registra como aprobada en Créditos complementarios.")
                }
                AvisoError(operacion.error)
            }
        },
        dismissButton = { TextButton(cancelar, enabled = !operacion.ocupada) { Text(stringResource(R.string.cancelar)) } },
        confirmButton = {
            Button(
                onClick = {
                    operacion.ejecutar("No se pudo guardar el complemento.") {
                        val notaGuardada = if (actividad) NotaImportada.Especial("A.P")
                        else marca?.let(NotaImportada::Especial) ?: NotaImportada.Numerica(checkNotNull(valorNota))
                        guardar(nombre, creditos.trim().toInt(), codigo.takeUnless { actividad },
                            if (actividad) 0 else semestre.trim().toInt(), notaGuardada)
                        onCerrar()
                    }
                },
                enabled = !operacion.ocupada && nombre.isNotBlank() && creditosValidos &&
                    (actividad || (codigo.isNotBlank() && semestreValido && notaValida))
            ) { Text(stringResource(R.string.guardar)) }
        }
    )
    if (mostrarSalida) {
        Confirmacion("¿Descartar el complemento?", "Este registro todavía no se ha guardado.", "Descartar",
            { mostrarSalida = false }, onCerrar)
    }
}

private fun notaNumero(texto: String): Float? =
    texto.trim().ifBlank { "0" }.replace(',', '.').toFloatOrNull()

@Composable
private fun CampoEntero(valor: String, cambiar: (String) -> Unit, etiqueta: String, error: Boolean, habilitado: Boolean) {
    OutlinedTextField(
        valor, cambiar, label = { Text(etiqueta) }, singleLine = true, isError = error, enabled = habilitado,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        supportingText = if (error) { { Text("Revisa el valor ingresado.") } } else null
    )
}

@Composable
private fun CamposNota(
    nota: String, marca: String?, error: Boolean, habilitado: Boolean,
    onTexto: (String) -> Unit, onMarca: (String) -> Unit
) {
    OutlinedTextField(
        nota, onTexto, label = { Text("Nota") }, placeholder = { Text(marca ?: "Sin nota") },
        singleLine = true, isError = error, enabled = habilitado,
        supportingText = { Text(if (error) "Escribe una nota entre 0 y 5." else "Puedes usar coma o punto decimal.") }
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        marcas.forEach { opcion ->
            FilterChip(
                selected = marca == opcion,
                onClick = { onMarca(opcion) },
                label = { Text(opcion) },
                enabled = habilitado,
                modifier = Modifier.heightIn(min = 48.dp)
            )
        }
    }
    if (marca != null) TextoSecundario("$marca cuenta como aprobada y se excluye del promedio numérico.")
}
