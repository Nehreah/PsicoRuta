package com.renea.psicologiauv.ui.inicio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.R
import com.renea.psicologiauv.model.LineaProfesional
import com.renea.psicologiauv.ui.common.*

@Composable
internal fun AvisoInicial(onContinuar: () -> Unit) {
    var leido by rememberSaveable { mutableStateOf(false) }
    Pagina {
        Text("Antes de comenzar", style = MaterialTheme.typography.headlineMedium)
        TextoSecundario("PsicoRuta UV te ayuda a consultar y organizar tu recorrido académico.")
        Panel {
            TituloSeccion("Uso informativo")
            Text("PsicoRuta UV es un proyecto independiente. No es una aplicación oficial de la Universidad del Valle. Contrasta la información importante con sus fuentes y canales oficiales.")
        }
        Panel {
            TituloSeccion("Privacidad")
            Text("Evita introducir información personal que no necesites. Este aviso no sustituye la política de privacidad completa, disponible en la ficha de Google Play.")
        }
        Panel {
            TituloSeccion("Copias de seguridad")
            Text("El perfil y las tareas se guardan en tu dispositivo. Si desinstalas la app o pierdes el dispositivo, los datos locales pueden perderse. Puedes exportar una copia del perfil y guardarla por separado.")
        }
        Row(
            Modifier.fillMaxWidth().heightIn(min = 48.dp)
                .toggleable(leido, role = Role.Checkbox, onValueChange = { leido = it }),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Checkbox(leido, onCheckedChange = null)
            Text("He leído y comprendido este aviso.")
        }
        Button(onContinuar, Modifier.fillMaxWidth().heightIn(min = 48.dp), enabled = leido) {
            Text(stringResource(R.string.continuar))
        }
    }
}

@Composable
internal fun Bienvenida(
    lineaActual: String,
    oscuro: Boolean,
    guardarLinea: suspend (String) -> Unit,
    finalizar: (Boolean) -> Unit
) {
    var linea by rememberSaveable { mutableStateOf(LineaProfesional.desde(lineaActual)) }
    val operacion = recordarOperacion()
    val continuar: (Boolean) -> Unit = { importar ->
        operacion.ejecutar("No se pudo guardar tu línea. Intenta nuevamente.") {
            if (linea != LineaProfesional.desde(lineaActual)) guardarLinea(linea.nombre)
            finalizar(importar)
        }
    }
    Pagina {
        FondoAcademico(oscuro) {
            Text("Tu carrera, paso a paso", style = MaterialTheme.typography.headlineMedium)
            Text("Consulta tu pénsum, revisa requisitos y organiza tu semana académica.")
        }
        Panel {
            TituloSeccion("Elige tu línea profesional")
            TextoSecundario("Puedes cambiarla más adelante en Configuración.")
            OpcionesRadio(listOf(LineaProfesional.NINGUNA) + LineaProfesional.opciones,
                linea, LineaProfesional::etiqueta) { if (!operacion.ocupada) linea = it }
        }
        TextoSecundario("Para comenzar con tus notas y horario, descarga el tabulado en PDF desde SIRA y selecciónalo en la app.")
        AvisoError(operacion.error)
        Button({ continuar(true) }, Modifier.fillMaxWidth().heightIn(min = 48.dp), enabled = !operacion.ocupada) {
            Text("Importar mis datos")
        }
        TextButton({ continuar(false) }, enabled = !operacion.ocupada) { Text("Más tarde") }
    }
}
