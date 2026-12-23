package com.renea.psicologiauv.mapa

import java.io.File
import org.junit.Assert.*
import org.junit.Test

class NavegacionCampusTest {
    private val campus = Campus(File("src/main/assets/mapa/melendez.tsv").reader())
    @Test fun la86ParticipaEnLaComparacion() {
        val puerta = campus.puertas.single { it.nombre == "Carrera 86" }
        val opciones = campus.edificios.values.map { campus.accesos(it.nodo) }
        assertTrue(opciones.all { it.size == 5 && it.any { acceso -> acceso.puerta == puerta } })
        assertTrue(opciones.all { it.first().camino.metros == it.minOf { acceso -> acceso.camino.metros } })
        assertTrue(opciones.any { it.first().puerta == puerta })
        assertTrue(campus.accesos(-1).isEmpty())
    }
    @Test fun orientacionDelSiguienteTramo() {
        val p = Punto(0.0,0.0)
        assertNull(giroCamino(listOf(p)))
        assertEquals(0f, giroCamino(listOf(p,Punto(0.0,-20.0)))!!,.01f)
        assertEquals(-90f, giroCamino(listOf(p,Punto(20.0,0.0)))!!,.01f)
        assertEquals(90f, giroCamino(listOf(p,Punto(-20.0,0.0)))!!,.01f)
        assertEquals(181f,giroCorto(179f,-179f),.01f)
        assertEquals(-181f,giroCorto(-179f,179f),.01f)
    }
    @Test fun mostrarUnaLecturaAproximadaNoAutorizaEnrutamiento() {
        val p = campus.puntos[53]
        val l = Lectura(p,48f,12000)
        assertTrue(lecturaValida(l,null,13000))
        assertFalse(Seguimiento(campus).registrar(p,l.precision,l.instante,13000))
        assertFalse(lecturaValida(l,l.copy(precision=6f,instante=11000),13000))
        assertFalse(lecturaValida(l,null,28000))
        assertFalse(lecturaValida(l.copy(precision=Float.NaN),null,13000))
        assertFalse(lecturaValida(l,l,13000))
    }
}
