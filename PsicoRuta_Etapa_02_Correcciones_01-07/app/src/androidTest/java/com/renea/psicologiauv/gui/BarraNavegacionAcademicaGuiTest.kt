package com.renea.psicologiauv.gui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Rule
import org.junit.Test

class BarraNavegacionAcademicaGuiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun seleccionExclusivaDePestanas() {
        compose.setContent {
            MaterialTheme {
                var destino by remember { mutableStateOf(PantallasApp.USUARIO) }
                BarraNavegacionAcademicaGui(destino, onSeleccionar = { destino = it })
            }
        }
        val pensum = compose.onNodeWithText("Pensum")
        val practicas = compose.onNodeWithText("Prácticas")
        val tg = compose.onNodeWithText("Trabajo de grado")
        val inicio = compose.onNodeWithText("Inicio")
        inicio.assertIsSelected()
        compose.onNodeWithText("Consejería").performClick().assertIsSelected()
        inicio.assertIsNotSelected()
        inicio.performClick().assertIsSelected()
        pensum.assertIsNotSelected().performClick().assertIsSelected()
        inicio.assertIsNotSelected()
        practicas.assertIsNotSelected().performClick().assertIsSelected()
        pensum.assertIsNotSelected()
        tg.performClick().assertIsSelected()
        practicas.assertIsNotSelected()
        pensum.performClick().assertIsSelected()
        inicio.performClick().assertIsSelected()
        pensum.assertIsNotSelected()
    }
}
