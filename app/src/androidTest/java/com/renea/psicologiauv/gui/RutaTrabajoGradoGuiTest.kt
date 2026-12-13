package com.renea.psicologiauv.gui

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Rule
import org.junit.Test

class RutaTrabajoGradoGuiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun resumenCerradoInicialmenteYExpansionIndependiente() {
        compose.setContent {
            MaterialTheme {
                Column {
                    HitoTrabajoGradoGui("Semestre VII", "Seminario I", "Anteproyecto", true, false)
                    HitoTrabajoGradoGui("Semestre VIII", "Seminario II", "Proyecto", false, true)
                }
            }
        }
        compose.onNodeWithText("Anteproyecto").assertDoesNotExist()
        compose.onNodeWithText("Proyecto").assertDoesNotExist()
        compose.onNodeWithText("Seminario I", substring = false).performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Anteproyecto").assertIsDisplayed()
        compose.onNodeWithText("Proyecto").assertDoesNotExist()
        compose.onNodeWithText("Seminario II", substring = false).performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Proyecto").assertIsDisplayed()
        compose.onNodeWithText("Seminario I", substring = false).performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Anteproyecto").assertDoesNotExist()
        compose.onNodeWithText("Proyecto").assertIsDisplayed()
    }

    @Test fun detallesDeEtapaSoloVisiblesAlDesplegar() {
        compose.setContent {
            MaterialTheme {
                HitoTrabajoGradoGui("Semestre VII", "Seminario I", "Preparación", true, true,
                    detalles = listOf("Entregable" to "Anteproyecto avalado"))
            }
        }
        compose.onNodeWithText("Entregable").assertDoesNotExist()
        compose.onNodeWithText("Seminario I").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Preparación").assertIsDisplayed()
        compose.onNodeWithText("Entregable").assertIsDisplayed()
        compose.onNodeWithText("Anteproyecto avalado").assertIsDisplayed()
        compose.onNodeWithText("Seminario I").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Anteproyecto avalado").assertDoesNotExist()
    }
}
