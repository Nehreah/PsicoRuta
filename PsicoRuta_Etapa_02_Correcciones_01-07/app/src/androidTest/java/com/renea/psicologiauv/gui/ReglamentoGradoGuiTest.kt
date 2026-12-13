package com.renea.psicologiauv.gui

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Rule
import org.junit.Test

class ReglamentoGradoGuiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun acordeonesIndependientes() {
        compose.setContent {
            MaterialTheme {
                Column {
                    SeccionTrabajoGrado("Plazos y ciclo", IconosAcademicosGui.Clock) { Text("Detalle de plazos") }
                    SeccionTrabajoGrado("Cómo se evalúa", IconosAcademicosGui.ShieldCheck) { Text("Detalle de evaluación") }
                }
            }
        }
        compose.onNodeWithText("Detalle de plazos").assertDoesNotExist()
        compose.onNodeWithText("Plazos y ciclo").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Detalle de plazos").assertIsDisplayed()
        compose.onNodeWithText("Detalle de evaluación").assertDoesNotExist()
        compose.onNodeWithText("Cómo se evalúa").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Detalle de evaluación").assertIsDisplayed()
        compose.onNodeWithText("Plazos y ciclo").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Detalle de plazos").assertDoesNotExist()
        compose.onNodeWithText("Detalle de evaluación").assertIsDisplayed()
    }

    @Test fun botonAlternaContenido() {
        compose.setContent {
            MaterialTheme {
                var ampliado by remember { mutableStateOf(false) }
                Column {
                    BotonAmpliarReglamentoGui(ampliado) { ampliado = !ampliado }
                    if (ampliado) Text("Contenido ampliado")
                }
            }
        }
        compose.onNodeWithText("Ver más").performClick()
        compose.onNodeWithText("Contenido ampliado").assertIsDisplayed()
        compose.onNodeWithText("Ver menos").performClick()
        compose.onNodeWithText("Contenido ampliado").assertDoesNotExist()
    }

    @Test fun candidaturaYRequisitosVisibles() {
        compose.setContent {
            MaterialTheme {
                Column {
                    EstadoCandidaturaGradoGui(false)
                    RequisitosGradoGui(listOf(RequisitoGradoGui("Idiomas I y II", true),
                        RequisitoGradoGui("Créditos de carrera", false, "123 / 168 créditos")))
                }
            }
        }
        compose.onNodeWithText("Aún no eres candidato a grado").assertIsDisplayed()
        compose.onNodeWithText("1 / 2 cumplidos").assertIsDisplayed()
        compose.onNodeWithText("Cumple", substring = false).assertIsDisplayed()
        compose.onNodeWithText("No cumple", substring = false).assertIsDisplayed()
    }
}
