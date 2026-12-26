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
        assertTrue(opciones.all { it.first().camino.costeMm == it.minOf { acceso -> acceso.camino.costeMm } })
        assertTrue(opciones.any { it.first().puerta == puerta })
        assertTrue(campus.accesos(-1).isEmpty())
    }
    @Test fun contrastaConDijkstraEnAmbosModos() {
        val lineas = File("src/test/resources/rutas_melendez.csv").readLines().drop(1)
        assertEquals(350, lineas.size)
        for (linea in lineas) {
            val f = linea.split(',')
            val desde = campus.puertas[f[0].toInt()].nodo
            val fin = campus.edificios.getValue(f[1]).nodo
            val normal = requireNotNull(campus.ruta(desde,fin))
            val corta = requireNotNull(campus.ruta(desde,fin,false))
            assertEquals(f[8].toLong(), normal.costeMm)
            assertEquals(f[9].toLong(), corta.costeMm)
            assertTrue(corta.metros <= normal.metros + 1)
            assertTrue(Campus.nodosEnRevision.none { campus.puntos[it] in normal.puntos || campus.puntos[it] in corta.puntos })
        }
        assertNull(campus.ruta(2187,2188))
        assertNull(campus.ruta(53,370) { true })
        val ajuste = requireNotNull(campus.ajustar(campus.puntos[370]))
        val r = requireNotNull(campus.desdeSendero(ajuste, 179, true))
        assertTrue(r.puntos.first().distancia(campus.puntos[370]) < .01)
        assertEquals(campus.puntos[179], r.puntos.last())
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
