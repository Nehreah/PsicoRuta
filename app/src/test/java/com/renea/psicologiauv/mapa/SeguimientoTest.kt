package com.renea.psicologiauv.mapa

import java.io.File
import org.junit.Assert.*
import org.junit.Test

class SeguimientoTest {
    private val campus = Campus(File("src/main/assets/mapa/melendez.tsv").reader())
    private val control = Seguimiento(campus)
    private val objetivo = campus.puntos[campus.edificios.getValue("E26").nodo]
    private val lejos = Punto.gps(3.4100,-76.54)

    @Test fun fueraYDespuesDentro() {
        assertTrue(control.registrar(lejos,8f,1000,1100))
        assertEquals(120000L,control.pausaExterior())
        assertTrue(control.registrar(objetivo,5f,122000,122100))
        assertEquals(0L,control.pausaExterior())
    }

    @Test fun rechazaDatosImprecisosAntiguosYFueraDeOrden() {
        assertFalse(control.registrar(lejos,26f,100,100))
        assertFalse(control.registrar(lejos,Float.NaN,200,200))
        assertFalse(control.registrar(lejos,5f,300,20000))
        assertFalse(control.registrar(lejos,5f,20100,20000))
        assertNull(control.punto)
        assertTrue(control.registrar(objetivo,7f,21000,21001))
        assertFalse(control.registrar(lejos,7f,20999,21002))
        assertEquals(objetivo,control.punto)
    }

    @Test fun noSaltaDeOrigenPorUnaLectura() {
        control.registrar(objetivo,8f,100,100)
        assertFalse(control.registrar(lejos,8f,5100,5100))
        assertEquals(objetivo,control.punto)
        assertTrue(control.registrar(lejos,7f,10100,10100))
        assertEquals(lejos,control.punto)
    }

    @Test fun llegadaNecesitaDosLecturasRecientesPrecisas() {
        control.registrar(objetivo,5f,100,100)
        assertFalse(control.llegada(objetivo,5f,100))
        control.registrar(objetivo,18f,5100,5100)
        assertFalse(control.llegada(objetivo,18f,5100))
        control.registrar(objetivo,6f,10100,10100)
        assertFalse(control.llegada(objetivo,6f,10100))
        control.registrar(objetivo,6f,50100,50100)
        assertFalse(control.llegada(objetivo,6f,50100))
        control.registrar(objetivo,5f,55100,55100)
        assertTrue(control.llegada(objetivo,5f,55100))
    }
}
