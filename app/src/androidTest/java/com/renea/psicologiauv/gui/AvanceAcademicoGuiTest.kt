package com.renea.psicologiauv.gui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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

    @Test fun diezSemestresEnUnaFilaEstrecha() {
        var elegido = 0
        compose.setContent {
            MaterialTheme {
                Box(Modifier.width(280.dp)) {
                    SemestresAvanceGui((1..7).toSet(), 8, null, Color.Green, Color.Red, Color.White) { elegido = it }
                }
            }
        }
        val limites = (1..10).map { semestre ->
            compose.onNodeWithText(semestre.toString()).assertHasClickAction()
                .assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        }
        limites.forEach { assertEquals(limites.first().center.y, it.center.y, 1f) }
        limites.zipWithNext().forEach { (a, b) ->
            org.junit.Assert.assertTrue(a.right <= b.left + 1f)
        }
        compose.onNodeWithText("10").performClick()
        compose.runOnIdle { assertEquals(10, elegido) }
    }
}
