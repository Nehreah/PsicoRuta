package com.renea.psicologiauv

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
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
        compose.waitUntil(10_000) {
            compose.onAllNodesWithText("Más tarde").fetchSemanticsNodes().isNotEmpty() ||
                compose.onAllNodesWithText("Pensum").fetchSemanticsNodes().isNotEmpty()
        }
        if (compose.onAllNodesWithText("Más tarde").fetchSemanticsNodes().isNotEmpty()) {
            compose.onNodeWithText("Más tarde").performScrollTo().performClick()
        }
        compose.onNodeWithText("Pensum").performClick()
        compose.onNode(hasText("Semestre ", substring = true) and hasClickAction()).performClick()
        compose.onNodeWithText("Semestre 9").performScrollTo().performClick()
        compose.onNodeWithText("Consejo para el semestre 9").assertExists()
        compose.onNodeWithText("Ampliar en Trabajo de grado").performScrollTo().performClick()
        compose.onNodeWithText("Ruta por semestres").assertExists()
        compose.onNodeWithText("Ver reglamento completo").performScrollTo().performClick()
        compose.onNodeWithText("Resolución 60-2019 · Consejo del Instituto de Psicología").assertExists()
        compose.onNodeWithContentDescription("Volver").performClick()
        compose.onNodeWithText("Ruta por semestres").assertExists()
        compose.onNodeWithContentDescription("Volver").performClick()
        compose.onNodeWithText("Consejo para el semestre 9").assertExists()
    }
}
