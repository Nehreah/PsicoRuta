package com.renea.psicologiauv.gui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.assertEquals

class InicioAplicacionGuiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun avisoExigeConfirmacion() {
        var confirmaciones = 0
        compose.setContent { MaterialTheme { AvisoInicialTematicoGui { confirmaciones++ } } }
        compose.onNodeWithText("Continuar").assertIsNotEnabled()
        compose.onNodeWithText("He leído y comprendido este aviso.").performScrollTo().performClick()
        compose.onNodeWithText("Continuar").performScrollTo().assertIsEnabled().performClick()
        compose.runOnIdle { assertEquals(1, confirmaciones) }
    }

    @Test fun bienvenidaSeleccionaLineaEImporta() {
        var linea = ""
        var importaciones = 0
        compose.setContent { MaterialTheme { BienvenidaTematicaGui("Social", { linea = it }, { importaciones++ }, {}) } }
        compose.onNodeWithText("Organizacional").performScrollTo().performClick()
        compose.onNodeWithText("Importar mis datos").performScrollTo().performClick()
        compose.runOnIdle { assertEquals("Organizacional", linea); assertEquals(1, importaciones) }
    }

    @Test fun omitirSinElegirNoAsignaUnaLinea() {
        var linea = "Ninguna"
        var omitido = false
        compose.setContent { MaterialTheme { BienvenidaTematicaGui("Ninguna", { linea = it }, {}, { omitido = true }) } }
        compose.onNodeWithText("Más tarde").performScrollTo().performClick()
        compose.runOnIdle { assertEquals("Ninguna", linea); assertEquals(true, omitido) }
    }

    @Test fun importarSinCopiaUsaUnSoloSelector() {
        var veces = 0
        compose.setContent { MaterialTheme {
            TarjetaMiPdfSira(null, {}, { veces++ }, {}, {}, {}, {})
        } }
        compose.onNodeWithText("Importar PDF de SIRA").performClick()
        compose.runOnIdle { assertEquals(1, veces) }
    }
}
