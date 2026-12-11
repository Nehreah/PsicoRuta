package com.renea.psicologiauv

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.test.espresso.Espresso.pressBack
import com.renea.psicologiauv.gui.MainActivity
import org.junit.Rule
import org.junit.Test

class NavegacionAcademicaTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun consejoDeNovenoAbreTrabajoDeGradoYRegresaAlMismoSemestre() {
        if (compose.onAllNodesWithText("Antes de comenzar").fetchSemanticsNodes().isNotEmpty()) {
            compose.onNodeWithText("He leído y comprendido este aviso.").performScrollTo().performClick()
            compose.onNodeWithText("Continuar").performScrollTo().performClick()
        }
        compose.waitUntil(20_000) {
            compose.onAllNodesWithText("Más tarde").fetchSemanticsNodes().isNotEmpty() ||
                compose.onAllNodesWithText("Pensum").fetchSemanticsNodes().isNotEmpty()
        }
        if (compose.onAllNodesWithText("Más tarde").fetchSemanticsNodes().isNotEmpty()) {
            compose.onNodeWithText("Más tarde").performScrollTo().performClick()
        }
        compose.onNodeWithText("Pensum").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Elegir semestre").performScrollTo().performClick()
        compose.onNodeWithText("Semestre 9").performScrollTo().performClick()
        compose.onNodeWithText("Ir a Trabajo de grado").performScrollTo().performClick()
        compose.onNodeWithText("Sem. VII").assertExists()
        compose.onNodeWithText("Seminario de Trabajo de Grado I").assertExists()
        compose.onNodeWithText("Ver reglamento completo").performScrollTo().performClick()
        compose.onNodeWithText("Reglamento").assertExists()
        pressBack()
        compose.onNodeWithText("Sem. VII").assertExists()
        compose.onNodeWithText("Seminario de Trabajo de Grado I").assertExists()
        pressBack()
        compose.onNodeWithText("Semestre 9").assertExists()
        compose.onNodeWithText("Ir a Trabajo de grado").assertExists()
    }
}
