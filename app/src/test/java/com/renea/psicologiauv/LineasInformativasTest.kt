package com.renea.psicologiauv

import com.renea.psicologiauv.gui.*
import org.junit.Assert.*
import org.junit.Test

class LineasInformativasTest {
    @Test fun destinosDistintosYNoSonPestanas() {
        val destinos = LineaInformativaPracticas.entries.map { it.destinoInformativo() }
        assertEquals(4, destinos.toSet().size)
        assertTrue(destinos.none(NavegacionAcademica::mostrarBarra))
        assertFalse(PantallasApp.PRACTICAS in destinos)
    }

    @Test fun volverConservaOrigen() {
        val intro = NavegacionAcademica.abrir(NavegacionAcademica.inicio(), PantallasApp.PRACTICAS_INTRO)
        LineaInformativaPracticas.entries.forEach { linea ->
            val destino = linea.destinoInformativo()
            val detalle = NavegacionAcademica.abrir(intro, destino)
            assertEquals(destino.name, detalle.last())
            assertEquals(intro, NavegacionAcademica.volver(detalle))
            assertEquals(detalle, NavegacionAcademica.abrir(detalle, destino))
        }
    }

    @Test fun contenidoProvisionalCompletoYDiferenciado() {
        val contenidos = LineaInformativaPracticas.entries.map(::contenidoLineaProfesional)
        assertEquals(4, contenidos.map { it.titulo }.toSet().size)
        contenidos.forEach {
            assertTrue(listOf(it.descripcion, it.campos, it.competencias, it.actividades, it.contextos, it.formacion).all(String::isNotBlank))
        }
        assertEquals(listOf("Psicología Clínica", "Neuropsicología"), contenidos.last().apartados.map { it.titulo })
    }
}
