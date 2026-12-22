package com.renea.psicologiauv.gui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PracticasIntroGuiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun cuatroFilasEmitenDestinosIndependientes() {
        val recibidas = mutableListOf<LineaInformativaPracticas>()
        compose.setContent { MaterialTheme { SelectorLineasPracticasIntroGui({ recibidas.add(it) }) } }
        LineaInformativaPracticas.entries.forEach { linea ->
            compose.onNodeWithText(linea.titulo).assertHasClickAction().performClick()
        }
        compose.runOnIdle { assertEquals(LineaInformativaPracticas.entries.toList(), recibidas) }
    }

    @Test fun evaluacionDisponibleAunqueFaltenRequisitos() {
        var llamadas = 0
        compose.setContent { MaterialTheme { BotonEvaluarPracticasGui(false, { llamadas++ }) } }
        compose.onNodeWithText("Ver mis requisitos").assertHasClickAction().performClick()
        compose.runOnIdle { assertEquals(1, llamadas) }
    }

    @Test fun estadoPendienteConservaMensaje() {
        compose.setContent { MaterialTheme { EstadoPracticasIntroGui(false) } }
        compose.onNodeWithText("Aún no cumples con los requisitos").assertExists()
    }

    @Test fun estadoCompletoConservaMensaje() {
        compose.setContent { MaterialTheme { EstadoPracticasIntroGui(true) } }
        compose.onNodeWithText("Cumples con los requisitos").assertExists()
    }
}
