package com.renea.psicologiauv.gui

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Rule
import org.junit.Test

class RutaTrabajoGradoGuiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun resumenVisibleInicialmenteYContraccionIndependiente() {
        compose.setContent {
            MaterialTheme {
                Column {
                    HitoTrabajoGradoGui("Semestre VII", "Seminario I", "Anteproyecto", true, false)
                    HitoTrabajoGradoGui("Semestre VIII", "Seminario II", "Proyecto", false, true)
                }
            }
        }
        compose.onNodeWithText("Anteproyecto").assertIsDisplayed()
        compose.onNodeWithText("Proyecto").assertIsDisplayed()
        compose.onNodeWithText("Seminario I", substring = true).performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Anteproyecto").assertDoesNotExist()
        compose.onNodeWithText("Proyecto").assertIsDisplayed()
        compose.onNodeWithText("Seminario I", substring = true).performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Anteproyecto").assertIsDisplayed()
    }
}
