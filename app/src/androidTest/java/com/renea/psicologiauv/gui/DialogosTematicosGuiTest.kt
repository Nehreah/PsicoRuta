package com.renea.psicologiauv.gui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Rule
import org.junit.Test

class DialogosTematicosGuiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun confirmacionInvocaAccion() {
        compose.setContent {
            MaterialTheme {
                var abierto by remember { mutableStateOf(true) }
                if (abierto) DialogoTematicoGui(
                    onDismissRequest = { abierto = false },
                    title = { Text("Guardar cambios") },
                    text = { Text("Revisa tus datos") },
                    confirmButton = { TextButton(onClick = { abierto = false }) { Text("Guardar") } }
                ) else Text("Cambios guardados")
            }
        }
        compose.onNodeWithText("Revisa tus datos").assertIsDisplayed()
        compose.onNodeWithText("Guardar", substring = false).performClick()
        compose.onNodeWithText("Cambios guardados").assertIsDisplayed()
    }

    @Test fun cancelarNoConfirma() {
        compose.setContent {
            MaterialTheme {
                var abierto by remember { mutableStateOf(true) }
                var confirmado by remember { mutableStateOf(false) }
                if (abierto) DialogoTematicoGui(
                    onDismissRequest = { abierto = false },
                    title = { Text("Restaurar perfil") },
                    confirmButton = { TextButton(onClick = { confirmado = true; abierto = false }) { Text("Restaurar") } },
                    dismissButton = { TextButton(onClick = { abierto = false }) { Text("Cancelar") } }
                ) else Text(if (confirmado) "Perfil restaurado" else "Perfil conservado")
            }
        }
        compose.onNodeWithText("Cancelar").performClick()
        compose.onNodeWithText("Perfil conservado").assertIsDisplayed()
        compose.onNodeWithText("Perfil restaurado").assertDoesNotExist()
    }
}
