package com.renea.psicologiauv.gui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.renea.psicologiauv.model.Asignatura
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class RequisitosPensumGuiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun electivasConservanSeisPosicionesYAcciones() {
        var codigo = ""
        compose.setContent { MaterialTheme { BarrasElectivasPensum(listOf(true), listOf(true), {}, { codigo = it }) } }
        listOf("Comp. I", "Comp. II", "Prof. I", "Prof. II", "Prof. III", "Prof. IV").forEach {
            compose.onNodeWithText(it).assertExists()
        }
        compose.onNodeWithText("Prof. IV").performClick()
        compose.runOnIdle { assertEquals("5", codigo) }
    }

    @Test fun idiomasMuestranEstadosIndependientes() {
        val materia = Asignatura("Idioma", "1", 1, 0, "", "Idioma", "", notaEspecial = "A.P")
        compose.setContent { MaterialTheme { BarrasIdiomasPensum(materia, materia.copy(notaEspecial = null, grupo = "01"), {}, {}) } }
        listOf("Idiomas I", "Idiomas II", "Completado", "En curso").forEach {
            compose.onNodeWithText(it, useUnmergedTree = true).assertExists()
        }
    }

    @Test fun creditoYContadorConservanAcciones() {
        var indice = -1
        var info = false
        compose.setContent { MaterialTheme { BarraProgresoComplementariosPensum(2, 5, { info = true }, { indice = it }) } }
        compose.onNodeWithContentDescription("Crédito complementario 3").performClick()
        compose.onNodeWithContentDescription("Información sobre créditos complementarios").performClick()
        compose.runOnIdle { assertEquals(2, indice); assertEquals(true, info) }
    }
}
