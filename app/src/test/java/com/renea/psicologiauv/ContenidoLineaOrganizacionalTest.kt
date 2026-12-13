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
        assertTrue(contenido.formacion.contains("criterios de desempeño"))
        assertTrue(contenido.contextos.contains("convenios del programa"))
    }
    @Test fun conservaEstructuraYEnfoque() {
        val c = contenidoLineaOrganizacional()
        val textos = listOf(c.descripcion, c.campos, c.competencias, c.actividades, c.contextos, c.formacion, c.apartados.single().texto)
        assertTrue(textos.all { it.length < 500 })
        assertTrue(c.descripcion.contains("vida personal y colectiva"))
        assertTrue(c.competencias.contains("competencias cardinales y específicas"))
        assertTrue(listOf("perfiles", "niveles de dominio", "indicadores conductuales").all { c.formacion.contains(it) })
        assertTrue(c.apartados.single().texto.contains("diversas perspectivas"))
        assertFalse(c.apartados.single().texto.contains("cinco niveles de análisis"))
    }
}
