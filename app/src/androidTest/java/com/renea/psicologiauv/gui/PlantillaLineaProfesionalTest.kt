package com.renea.psicologiauv.gui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Rule
import org.junit.Test

class PlantillaLineaProfesionalTest {
    @get:Rule val compose = createComposeRule()

    @Test fun muestraContenidoYPermiteExpandir() {
        val datos = contenidoLineaProfesional(LineaInformativaPracticas.SOCIAL)
        compose.setContent { MaterialTheme { PantallaLineaInformativa(LineaInformativaPracticas.SOCIAL) } }
        compose.onNodeWithText(datos.titulo).assertExists()
        compose.onNodeWithText(datos.descripcion).assertExists()
        val modulo = compose.onNodeWithText("Competencias profesionales")
        modulo.performScrollTo().assertHasClickAction()
        compose.onNodeWithText(datos.competencias).assertDoesNotExist()
        modulo.performClick()
        compose.waitForIdle()
        compose.onNodeWithText(datos.competencias).performScrollTo().assertIsDisplayed()
        modulo.performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithText(datos.competencias).assertDoesNotExist()
    }

    @Test fun clinicaDiferenciaAmbosCampos() {
        compose.setContent { MaterialTheme { PantallaLineaInformativa(LineaInformativaPracticas.CLINICA_NEUROPSICOLOGIA) } }
        compose.onNodeWithText("Psicología Clínica").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Neuropsicología").performScrollTo().assertIsDisplayed()
    }
}
