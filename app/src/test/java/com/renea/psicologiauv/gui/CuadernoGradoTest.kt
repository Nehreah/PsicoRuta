package com.renea.psicologiauv.gui

import org.junit.Assert.*
import org.junit.Test

class CuadernoGradoTest {
    @Test fun pideTemaYContexto() {
        assertNull(sugerirPregunta(" ", "Cali"))
        assertNull(sugerirPregunta("la memoria", ""))
    }

    @Test fun enfoquesDiferentes() {
        val preguntas = listOf("Describir","Explorar","Revisar estudios").map {
            sugerirPregunta(" la ansiedad ", "universitarios.", it)
        }
        assertEquals(3, preguntas.distinct().size)
        assertEquals("¿Cómo se manifiesta la ansiedad en universitarios?", preguntas.first())
        assertTrue(preguntas.all { it!!.endsWith("universitarios?") })
    }

    @Test fun resumenRespetaTextoYOmiteControles() {
        val datos = mapOf("pregunta" to "Mi pregunta", "tema" to "Mi tema", "paso" to "4",
            "rev1" to "1", "objetivo" to "  ", "enfoque" to "Explorar")
        assertEquals("Tema\nMi tema\n\nPregunta\nMi pregunta", resumenGrado(datos))
        assertEquals("",resumenGrado(emptyMap()))
    }

    @Test fun cincoModalidadesConAyuda() {
        assertEquals(5, tiposGrado.map { it.titulo }.distinct().size)
        assertTrue(tiposGrado.all { it.pista.isNotBlank() && it.interes.isNotBlank() })
    }
}
