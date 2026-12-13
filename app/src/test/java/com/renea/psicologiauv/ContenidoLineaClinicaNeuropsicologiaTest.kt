package com.renea.psicologiauv

import com.renea.psicologiauv.gui.*
import org.junit.Assert.*
import org.junit.Test

class ContenidoLineaClinicaNeuropsicologiaTest {
    @Test fun contenidoCompletoYModalidadesDiferenciadas() {
        val contenido = contenidoLineaClinicaNeuropsicologia()
        assertEquals(contenido, contenidoLineaProfesional(LineaInformativaPracticas.CLINICA_NEUROPSICOLOGIA))
        assertEquals("Psicología Clínica y Neuropsicología", contenido.titulo)
        assertTrue(listOf(contenido.descripcion, contenido.campos, contenido.competencias, contenido.actividades, contenido.contextos, contenido.formacion).all { it.isNotBlank() })
        assertEquals(listOf("Psicología Clínica", "Neuropsicología"), contenido.apartados.map { it.titulo })
        assertTrue(contenido.apartados.all { it.texto.isNotBlank() })
    }

    @Test fun actividadesYFormacionAclaranSuAlcance() {
        val contenido = contenidoLineaClinicaNeuropsicologia()
        assertTrue(contenido.actividades.contains("supervisión profesional"))
        assertTrue(contenido.actividades.contains("no implican diagnóstico ni intervención autónomos"))
        assertTrue(contenido.formacion.contains("no un listado oficial"))
        assertTrue(contenido.contextos.contains("convenios del programa"))
    }
}
