package com.renea.psicologiauv.gui

import org.junit.Assert.assertEquals
import org.junit.Test

class NivelesPracticasTest {
    @Test fun conservaOrdenRealAunqueLaListaEsteDesordenada() {
        assertEquals(listOf("Social I", "Social II", "Social III"),
            nivelesPracticasPorNombre(listOf("Social III", "Social I", "Social II")) { it })
    }
    @Test fun noDesplazaNivelesAusentes() {
        assertEquals(listOf(null, "Educativa II ", "Educativa III"),
            nivelesPracticasPorNombre(listOf("Educativa III", "Educativa II ")) { it })
    }
    @Test fun noInventaNivelesParaNombresAmbiguos() {
        assertEquals(listOf(null, null, "Clínica III"),
            nivelesPracticasPorNombre(listOf("Clínica I", "Otro I", "Sin nivel", "Clínica III")) { it })
    }
    @Test fun manejaListaVacia() {
        assertEquals(listOf(null, null, null), nivelesPracticasPorNombre(emptyList<String>()) { it })
    }
}
