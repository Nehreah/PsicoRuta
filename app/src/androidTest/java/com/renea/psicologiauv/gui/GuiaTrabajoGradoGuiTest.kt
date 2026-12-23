package com.renea.psicologiauv.gui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Rule
import org.junit.Test

class GuiaTrabajoGradoGuiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun modalidadesSeDesplieganSinCambiarOtrasSecciones() {
        compose.setContent { MaterialTheme { PantallaGuiaTrabajoGrado() } }
        compose.onNodeWithText("Cómo hacer tu trabajo de grado").assertIsDisplayed()
        compose.onNodeWithText("Consultar guía").assertIsSelected()
        compose.onNodeWithText("Mi proyecto").assertIsNotSelected()
        compose.onNodeWithText("Mi proyecto").performClick().assertIsSelected()
        compose.onNodeWithText("Consultar guía").performClick().assertIsSelected()
        compose.onNodeWithText("Monografía", substring = false).assertDoesNotExist()
        compose.onNodeWithText("Elige tu modalidad").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Monografía", substring = false).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Publicación de artículo en revista indexada", substring = false).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Seminario I · Anteproyecto", substring = false).assertDoesNotExist()
        compose.onNodeWithText("Elige tu modalidad").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Monografía", substring = false).assertDoesNotExist()
    }
}
