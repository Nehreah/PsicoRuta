package com.renea.psicologiauv.gui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.renea.psicologiauv.model.Asignatura
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class BusquedaPensumGuiTest {
    @get:Rule val compose = createComposeRule()
    private val neuro = Asignatura("Neuroanatomía", "402256M", 2, 3, "", "", "")
    private val ingles = neuro.copy(nombre = "Inglés IV", codigo = "204368M", semestre = 12)

    @Test fun buscaPorNombreYCodigoYDevuelveLaFilaOriginal() {
        var seleccion: Asignatura? = null
        compose.setContent {
            var abierto by remember { mutableStateOf(true) }
            MaterialTheme {
                if (abierto) DialogoBuscarAsignaturaPensum(listOf(neuro, ingles), { abierto = false }) {
                    seleccion = it
                    abierto = false
                }
            }
        }
        val campo = compose.onNode(hasSetTextAction())
        campo.performTextInput("neuroanatomia")
        compose.onNodeWithText("Neuroanatomía").assertExists()
        compose.onNodeWithText("Inglés IV").assertDoesNotExist()
        compose.onNodeWithContentDescription("Limpiar búsqueda").performClick()
        campo.performTextInput("204368m")
        compose.onNodeWithText("204368M · Semestre 12", substring = false, useUnmergedTree = true).assertExists()
        compose.onNodeWithText("Inglés IV").performClick()
        compose.runOnIdle { assertEquals(ingles, seleccion) }
        compose.onNodeWithText("Buscar asignatura").assertDoesNotExist()
    }
    @Test fun muestraEstadoSinResultadosYCierre() {
        compose.setContent {
            var abierto by remember { mutableStateOf(true) }
            MaterialTheme { if (abierto) DialogoBuscarAsignaturaPensum(listOf(neuro), { abierto = false }, {}) }
        }
        compose.onNode(hasSetTextAction()).performTextInput("no existe")
        compose.onNodeWithText("No se encontraron asignaturas.").assertExists()
        compose.onNodeWithText("Cerrar").performClick()
        compose.onNodeWithText("Buscar asignatura").assertDoesNotExist()
    }
}
