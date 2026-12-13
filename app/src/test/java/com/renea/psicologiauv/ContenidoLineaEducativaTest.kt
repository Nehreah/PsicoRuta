package com.renea.psicologiauv

import com.renea.psicologiauv.gui.*
import org.junit.Assert.*
import org.junit.Test

class ContenidoLineaEducativaTest {
    @Test fun contenidoEducativaEsIndependienteYCompleto() {
        val contenido = contenidoLineaEducativa()
        assertEquals(contenido, contenidoLineaProfesional(LineaInformativaPracticas.EDUCATIVA))
        assertEquals("Psicología Educativa", contenido.titulo)
        assertTrue(listOf(contenido.descripcion, contenido.campos, contenido.competencias, contenido.actividades, contenido.contextos, contenido.formacion).all { it.isNotBlank() })
        assertEquals(listOf("Enfoque de trabajo"), contenido.apartados.map { it.titulo })
    }

    @Test fun actividadesYFormacionAclaranSuAlcance() {
        val contenido = contenidoLineaEducativa()
        assertTrue(contenido.actividades.contains("supervisión profesional"))
        assertTrue(contenido.formacion.contains("no un listado oficial"))
        assertTrue(contenido.contextos.contains("convenios del programa"))
    }
}
