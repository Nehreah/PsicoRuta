package com.renea.psicologiauv.gui

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class EvaluacionPracticasGuiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun plegadoMuestraEstadoYDesplegadoMuestraDetalle() {
        compose.setContent {
            MaterialTheme {
                var abierto by remember { mutableStateOf(false) }
                ModuloEvaluacionPracticasGui("Asignaturas básicas", IconosAcademicosGui.School,
                    false, abierto, { abierto = !abierto }, {}) { Text("Detalle básico") }
            }
        }
        compose.onNodeWithText("No cumple", substring = true).assertExists()
        compose.onNodeWithText("Detalle básico").assertDoesNotExist()
        compose.onNodeWithText("Asignaturas básicas", substring = true).performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Detalle básico").assertIsDisplayed()
        compose.onNodeWithText("No cumple", substring = true).assertDoesNotExist()
    }

    @Test fun informacionNoDespliegaYLosModulosSonIndependientes() {
        var avisos = 0
        compose.setContent {
            MaterialTheme {
                var abiertoA by remember { mutableStateOf(false) }
                var abiertoB by remember { mutableStateOf(false) }
                Column {
                    ModuloEvaluacionPracticasGui("Básicas", IconosAcademicosGui.School,
                        false, abiertoA, { abiertoA = !abiertoA }, { avisos++ }) { Text("Detalle A") }
                    ModuloEvaluacionPracticasGui("Electivas", IconosAcademicosGui.Description,
                        true, abiertoB, { abiertoB = !abiertoB }, {}) { Text("Detalle B") }
                }
            }
        }
        compose.onNodeWithContentDescription("Información sobre Básicas").performClick()
        compose.runOnIdle { assertEquals(1, avisos) }
        compose.onNodeWithText("Detalle A").assertDoesNotExist()
        compose.onNodeWithText("Electivas", substring = true).performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Detalle B").assertIsDisplayed()
        compose.onNodeWithText("Detalle A").assertDoesNotExist()
    }
}
