package com.renea.psicologiauv.gui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PerfilResumenGuiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun accionesIndependientesYDatosVisibles() {
        var linea = 0
        var ajustes = 0
        var avance = 0
        var avisos = 0
        compose.setContent {
            MaterialTheme {
                PerfilResumenGui("Estudiante de prueba", "1234567", "Organizacional", 73f, 123, 168,
                    false, { linea++ }, { ajustes++ }, { avance++ }, onAvisosClick = { avisos++ })
            }
        }
        compose.onNodeWithText("Estudiante de prueba").assertExists()
        compose.onNodeWithText("Código 1234567").assertExists()
        compose.onNodeWithText("73%").assertExists()
        compose.onNodeWithText("123 de 168 créditos").assertExists()
        compose.onNodeWithText("Organizacional").performClick()
        compose.onNodeWithContentDescription("Configuración").performClick()
        compose.onNodeWithText("73%").performClick()
        compose.onNodeWithContentDescription("Avisos de tareas").performClick()
        compose.runOnIdle {
            assertEquals(1, linea)
            assertEquals(1, ajustes)
            assertEquals(1, avance)
            assertEquals(1, avisos)
        }
    }

    @Test fun accesoAcademicoConservaSuAccion() {
        var llamadas = 0
        compose.setContent {
            MaterialTheme {
                AccesoPerfilGui(IconosAcademicosGui.School, "Pensum") { llamadas++ }
            }
        }
        compose.onNodeWithText("Pensum").assertHasClickAction().performClick()
        compose.runOnIdle { assertEquals(1, llamadas) }
    }
}
