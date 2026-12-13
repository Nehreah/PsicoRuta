package com.renea.psicologiauv.gui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AvanceAcademicoGuiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun resumenMuestraDatosRecibidos() {
        compose.setContent { MaterialTheme { ResumenAvanceGui(73f, .73f, 123, 168) } }
        listOf("73%", "Avance de carrera", "Créditos de carrera", "123", "/ 168 cr.").forEach {
            compose.onNodeWithText(it, useUnmergedTree = true).assertExists()
        }
    }

    @Test fun seleccionSemestreConservaDiezDestinos() {
        var elegido = 0
        compose.setContent { MaterialTheme {
            SemestresAvanceGui((1..7).toSet(), 8, null, Color.Green, Color.Red, Color.White) { elegido = it }
        } }
        (1..10).forEach { compose.onNodeWithText(it.toString()).assertHasClickAction() }
        compose.onNodeWithText("8").performClick()
        compose.runOnIdle { assertEquals(8, elegido) }
    }
}
