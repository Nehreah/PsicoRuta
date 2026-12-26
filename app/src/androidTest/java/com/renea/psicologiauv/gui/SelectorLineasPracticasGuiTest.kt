package com.renea.psicologiauv.gui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.renea.psicologiauv.model.Asignatura
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SelectorLineasPracticasGuiTest {
    @get:Rule val compose = createComposeRule()

    private fun materia(nombre: String, nota: Float = 0f) = Asignatura(
        nombre = nombre, codigo = "TEST", semestre = 7, creditos = 3,
        lineaProfesional = "Social", componente = "Profesionalización", area = "Prueba", nota = nota)

    @Test fun cincoDestinosYConsultaIndependiente() {
        var consultas = 0
        compose.setContent {
            MaterialTheme {
                var linea by remember { mutableStateOf<String?>("Social") }
                SelectorLineasPracticasGui(linea, emptyList(), { linea = it; consultas++ }, {}, {})
            }
        }
        compose.onNodeWithText("Cambiar").assertExists()
        compose.onNodeWithText("Cambiar").performClick()
        listOf("Educativa", "Social", "Organizacional", "Clínica", "Neuroclínica").forEach {
            compose.onNodeWithContentDescription(it).assertExists()
        }
        compose.onNodeWithContentDescription("Social").assertIsSelected()
        compose.onNodeWithContentDescription("Neuroclínica").performClick()
        compose.onNodeWithText("Cambiar").performClick()
        compose.onNodeWithContentDescription("Neuroclínica").assertIsSelected()
        compose.onNodeWithContentDescription("Clínica").assertIsNotSelected()
        compose.runOnIdle { assertEquals(1, consultas) }
    }

    @Test fun nivelesFijosYDetalleCorrecto() {
        val tercero = materia("Psicología Social III", 4f)
        val segundo = materia("Psicología Social II")
        var abierta: Asignatura? = null
        compose.setContent {
            MaterialTheme {
                SelectorLineasPracticasGui("Social", listOf(tercero, segundo), {}, {}, { abierta = it })
            }
        }
        compose.onNodeWithText("Nivel I").assertIsNotEnabled()
        compose.onNodeWithText("Nivel II").assertIsEnabled()
        compose.onNodeWithText("Nivel III").performClick()
        compose.runOnIdle { assertEquals(tercero, abierta) }
    }

    @Test fun moduloSiempreDesplegadoYSinAccionDePlegar() {
        compose.setContent {
            MaterialTheme {
                SelectorLineasPracticasGui("Social", emptyList(), {}, {}, {})
            }
        }
        compose.onNodeWithText("Líneas de prácticas").assertExists()
        compose.onNodeWithText("Cambiar").assertExists()
        compose.onNodeWithText("Nivel I").assertExists()
        compose.onNodeWithText("Líneas de prácticas").performClick()
        compose.onNodeWithText("Cambiar").assertExists()
        compose.onNodeWithText("Nivel I").assertExists()
    }
}
