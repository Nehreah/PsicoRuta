package com.renea.psicologiauv.gui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.renea.psicologiauv.model.AsignaturaHorario
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HorariosGuiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun agrupacionVisibleYAccionIndividual() {
        val primera = AsignaturaHorario(nombreAsignatura = "Psicología Organizacional III", diaClase = "MIE",
            horaInicio = 7, horaFin = 10, espacio = "E23-1026")
        val segunda = AsignaturaHorario(nombreAsignatura = "Orientación Profesional y de Carrera", diaClase = "MIE",
            horaInicio = 10, horaFin = 13)
        var seleccion: AsignaturaHorario? = null
        compose.setContent {
            MaterialTheme { HorarioSemanalGui(listOf(segunda, primera), "MIE", { seleccion = it }) }
        }
        compose.onNodeWithText("Mié").assertExists()
        compose.onNodeWithText("2 sesiones").assertExists()
        compose.onNodeWithText("Hoy").assertExists()
        compose.onNodeWithText("07:00 – 10:00").assertExists()
        compose.onNodeWithText("E23-1026").assertExists()
        compose.onNodeWithText("Sin espacio").assertExists()
        compose.onNodeWithText(segunda.nombreAsignatura).assertHasClickAction().performClick()
        compose.runOnIdle { assertEquals(segunda, seleccion) }
    }
}
