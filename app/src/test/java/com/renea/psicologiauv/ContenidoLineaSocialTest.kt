package com.renea.psicologiauv

import com.renea.psicologiauv.gui.*
import org.junit.Assert.*
import org.junit.Test

class ContenidoLineaSocialTest {
    @Test fun contenidoSocialEsIndependienteYCompleto() {
        val social = contenidoLineaSocial()
        assertEquals(social, contenidoLineaProfesional(LineaInformativaPracticas.SOCIAL))
        assertEquals("Psicología Social", social.titulo)
        assertTrue(listOf(social.descripcion, social.campos, social.competencias, social.actividades, social.contextos, social.formacion).all { it.isNotBlank() })
        assertEquals(listOf("Enfoque de trabajo"), social.apartados.map { it.titulo })
    }

    @Test fun actividadesYFormacionAclaranSuAlcance() {
        val social = contenidoLineaSocial()
        assertTrue(social.actividades.contains("supervisión profesional"))
        assertTrue(social.formacion.contains("no un listado oficial"))
        assertTrue(social.contextos.contains("convenios del programa"))
    }
}
