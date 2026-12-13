package com.renea.psicologiauv

import com.renea.psicologiauv.gui.*
import org.junit.Assert.*
import org.junit.Test

class ContenidoLineaOrganizacionalTest {
    @Test fun contenidoOrganizacionalEsIndependienteYCompleto() {
        val contenido = contenidoLineaOrganizacional()
        assertEquals(contenido, contenidoLineaProfesional(LineaInformativaPracticas.ORGANIZACIONAL))
        assertEquals("Psicología Organizacional", contenido.titulo)
        assertTrue(listOf(contenido.descripcion, contenido.campos, contenido.competencias, contenido.actividades, contenido.contextos, contenido.formacion).all { it.isNotBlank() })
        assertEquals(listOf("Enfoque de trabajo"), contenido.apartados.map { it.titulo })
    }

    @Test fun actividadesYFormacionAclaranSuAlcance() {
        val contenido = contenidoLineaOrganizacional()
        assertTrue(contenido.actividades.contains("supervisión profesional"))
        assertTrue(contenido.formacion.contains("no un listado oficial"))
        assertTrue(contenido.contextos.contains("convenios del programa"))
    }
}
