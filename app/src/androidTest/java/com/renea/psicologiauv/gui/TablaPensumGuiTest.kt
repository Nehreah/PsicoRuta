package com.renea.psicologiauv.gui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.renea.psicologiauv.model.Asignatura
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class TablaPensumGuiTest {
    @get:Rule val compose = createComposeRule()

    private val materia = Asignatura(
        nombre = "Práctica de Fundamentación Profesional II",
        codigo = "402221M", semestre = 8, creditos = 3,
        lineaProfesional = "", componente = "", area = ""
    )

    @Test fun conservaColumnasYSeleccionDeMateria() {
        var seleccion: Asignatura? = null
        compose.setContent {
            MaterialTheme { TablaPensumGui(listOf(materia), { seleccion = it }) }
        }
        listOf("Asignatura", "Código", "Cr", "Nota", "402221M", "3", "-").forEach {
            compose.onNodeWithText(it, useUnmergedTree = true).assertExists()
        }
        compose.onNodeWithText(materia.nombre).assertHasClickAction().performClick()
        compose.runOnIdle { assertEquals(materia, seleccion) }
    }

    @Test fun conservaMarcasEspecialesDeAprobacion() {
        compose.setContent {
            MaterialTheme { TablaPensumGui(listOf(materia.copy(notaEspecial = "A.P")), {}) }
        }
        compose.onNodeWithText("A.P", useUnmergedTree = true).assertExists()
        compose.onNodeWithContentDescription("Asignatura aprobada", useUnmergedTree = true).assertExists()
    }
}
