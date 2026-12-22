package com.renea.psicologiauv.gui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import com.renea.psicologiauv.model.AsignaturaHorario
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HorariosGuiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun agrupacionVisibleYAccionIndividual() {
        val primera = AsignaturaHorario(
            nombreAsignatura = "Psicología Organizacional III",
            diaClase = "MIE",
            horaInicio = 7,
            horaFin = 10,
            espacio = "E23-1026"
        )
        val segunda = AsignaturaHorario(
            nombreAsignatura = "Orientación Profesional y de Carrera",
            diaClase = "MIE",
            horaInicio = 10,
            horaFin = 13
        )
        var seleccion: AsignaturaHorario? = null
        compose.setContent {
            MaterialTheme { HorarioSemanalGui(listOf(segunda, primera), "MIE", { seleccion = it }) }
        }
        compose.onNodeWithText("Mié").assertExists()
        compose.onNodeWithText("2 sesiones").assertDoesNotExist()
        compose.onNodeWithContentDescription("Miércoles, hoy, 2 sesiones").assertExists()
        compose.onNodeWithText("Hoy").assertExists()
        compose.onNodeWithText("07:00 – 10:00").assertExists()
        compose.onNodeWithText("E23-1026").assertExists()
        compose.onNodeWithText("Sin espacio").assertExists()
        compose.onNodeWithText(segunda.nombreAsignatura).assertHasClickAction().performClick()
        compose.runOnIdle { assertEquals(segunda, seleccion) }
    }

    @Test fun unaYCuatroSesionesConSabadoSinCortes() {
        val sabado = AsignaturaHorario(
            nombreAsignatura = "Seminario de Investigación",
            diaClase = "SAB",
            horaInicio = 8,
            horaFin = 11,
            espacio = "E21-204"
        )
        val cuatroMiercoles = (1..4).map { indice ->
            AsignaturaHorario(
                nombreAsignatura = "Materia $indice",
                diaClase = "MIE",
                horaInicio = 6 + indice * 2,
                horaFin = 8 + indice * 2,
                espacio = "Aula $indice"
            )
        }
        compose.setContent {
            MaterialTheme { HorarioSemanalGui(cuatroMiercoles + sabado, "SAB", {}) }
        }
        compose.onNodeWithText("Mié").assertExists()
        compose.onNodeWithContentDescription("Miércoles, 4 sesiones").assertExists()
        compose.onNodeWithText("Sáb").assertExists()
        compose.onNodeWithContentDescription("Sábado, hoy, 1 sesión").assertExists()
        compose.onNodeWithText("Hoy").assertExists()
    }

    @Test fun fuenteAmpliadaMueveDiaArribaSinCortar() {
        val sesion = AsignaturaHorario(
            nombreAsignatura = "Psicología Clínica",
            diaClase = "MIE",
            horaInicio = 14,
            horaFin = 17,
            espacio = "E26-101"
        )
        compose.setContent {
            val base = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(base.density, fontScale = 2.0f)) {
                MaterialTheme { HorarioSemanalGui(listOf(sesion), "MIE", {}) }
            }
        }
        compose.onNodeWithText("Mié").assertIsDisplayed()
        compose.onNodeWithText("Hoy").assertIsDisplayed()
        compose.onNodeWithContentDescription("Miércoles, hoy, 1 sesión").assertExists()
        compose.onNodeWithText("14:00 – 17:00").assertIsDisplayed()
    }
}
