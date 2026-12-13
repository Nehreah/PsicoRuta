package com.renea.psicologiauv.gui

import org.junit.Assert.assertEquals
import org.junit.Test

class EstadoIdiomaPensumTest {
    @Test fun aprobadoTienePrioridad() {
        assertEquals(EstadoIdiomaPensum.COMPLETADO, estadoIdiomaPensum(true, false, ""))
    }
    @Test fun matriculaSinNotaEstaEnCurso() {
        assertEquals(EstadoIdiomaPensum.EN_CURSO, estadoIdiomaPensum(false, true, "01"))
    }
    @Test fun sinMatriculaEstaPendiente() {
        assertEquals(EstadoIdiomaPensum.PENDIENTE, estadoIdiomaPensum(false, true, " "))
    }
    @Test fun reprobadoNoSeMarcaEnCurso() {
        assertEquals(EstadoIdiomaPensum.PENDIENTE, estadoIdiomaPensum(false, false, "01"))
    }
}
