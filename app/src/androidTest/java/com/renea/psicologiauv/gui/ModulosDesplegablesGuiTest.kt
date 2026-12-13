package com.renea.psicologiauv.gui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.Test

class ModulosDesplegablesGuiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun plegadoInicialYAlternancia() {
        compose.setContent {
            MaterialTheme {
                var abierto by remember { mutableStateOf(false) }
                Column {
                    Text("Módulo", Modifier.encabezadoDesplegableGui(abierto) { abierto = !abierto })
                    ContenidoDesplegableGui(abierto, 8.dp) {
                        Text("Primer detalle")
                        Text("Segundo detalle")
                    }
                }
            }
        }
        val cabecera = compose.onNodeWithText("Módulo")
        cabecera.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Plegado"))
        compose.onNodeWithText("Primer detalle").assertDoesNotExist()
        cabecera.performClick()
        compose.waitForIdle()
        cabecera.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Desplegado"))
        val primero = compose.onNodeWithText("Primer detalle").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val segundo = compose.onNodeWithText("Segundo detalle").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        check(segundo.top >= primero.bottom)
        cabecera.performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Primer detalle").assertDoesNotExist()
    }

    @Test fun informacionNoCambiaElEstadoDelModulo() {
        compose.setContent {
            MaterialTheme {
                var abierto by remember { mutableStateOf(false) }
                var info by remember { mutableStateOf(false) }
                Column {
                    Row(Modifier.fillMaxWidth().encabezadoDesplegableGui(abierto) { abierto = !abierto }) {
                        Text("Requisitos")
                        TextButton(onClick = { info = true }) { Text("Información") }
                    }
                    if (info) Text("Ayuda visible")
                    ContenidoDesplegableGui(abierto) { Text("Detalle académico") }
                }
            }
        }
        compose.onNodeWithText("Información").performClick()
        compose.onNodeWithText("Ayuda visible").assertIsDisplayed()
        compose.onNodeWithText("Detalle académico").assertDoesNotExist()
        compose.onNodeWithText("Requisitos").assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Plegado"))
    }
}
