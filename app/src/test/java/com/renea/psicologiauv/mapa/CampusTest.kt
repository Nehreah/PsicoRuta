package com.renea.psicologiauv.mapa

import com.renea.psicologiauv.model.AsignaturaHorario
import java.io.File
import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.*
import org.junit.Test

class CampusTest {
    private val mapa = Campus(File("src/main/assets/mapa/melendez.tsv").reader())
    private val lunes = AsignaturaHorario(diaClase="LUN",horaInicio=10,horaFin=12,espacio="E26-2003")
    private fun hora(h: Int, m: Int) = Calendar.getInstance(TimeZone.getTimeZone("America/Bogota")).apply {
        clear()
        set(2026,11,21,h,m,0)
    }.timeInMillis

    @Test fun ventana() {
        fun cita(h: Int, m: Int) = proximas(listOf(lunes),hora(h,m)).single()
        assertFalse(cita(9,29).previa)
        assertTrue(cita(9,30).previa)
        assertEquals(13,cita(9,47).minutos)
        assertEquals(7*24*60,cita(10,0).minutos)
    }

    @Test fun sesiones() {
        val l = listOf(lunes,lunes.copy(espacio="B23-1003"),lunes.copy(diaClase="—"),lunes.copy(horaFin=9))
        assertEquals(2,proximas(l,hora(9,45)).size)
        assertTrue(proximas(emptyList(),hora(9,30)).isEmpty())
        val martes = lunes.copy(diaClase="MAR",horaInicio=0,horaFin=1)
        assertEquals(15,proximas(listOf(martes),hora(23,45)).single().minutos)
    }

    @Test fun claseEnCursoSinPerderLaSiguiente() {
        assertTrue(enCurso(listOf(lunes), hora(9,59)).isEmpty())
        assertEquals(listOf(lunes), enCurso(listOf(lunes), hora(10,0)))
        assertTrue(enCurso(listOf(lunes), hora(12,0)).isEmpty())
    }

    @Test fun directorio() {
        assertEquals("E19",mapa.buscar("biblioteca").first().id)
        assertEquals("E26",mapa.buscar("e 26").first().id)
        assertEquals("E26",mapa.buscar("E26-2003").first().id)
        assertEquals("E23",codigo("E23-SALA 2"))
        assertEquals("B23",codigo("B23-1003"))
        assertEquals("D8",mapa.buscar("psicologia").first().id)
        assertNull(codigo("Sin espacio"))
        assertNull(codigo("—"))
        assertTrue(mapa.buscar("ZZZZ").isEmpty())
    }

    @Test fun cobertura() {
        val sira = File("src/main/assets/data/Horarios SIRA.json").readText()
        val ids = Regex(""""Espacio"\s*:\s*"([^"]*)"""").findAll(sira)
            .mapNotNull { codigo(it.groupValues[1]) }.toList()
        assertEquals(37,ids.size)
        assertEquals(7,ids.distinct().size)
        assertTrue(mapa.edificios.keys.containsAll(ids))
    }

    @Test fun todasLasRutas() {
        assertEquals(70,mapa.edificios.size)
        assertEquals(5,mapa.puertas.size)
        for (puerta in mapa.puertas) for (e in mapa.edificios.values) {
            val ruta = requireNotNull(mapa.ruta(puerta.nodo,e.nodo))
            assertEquals(mapa.puntos[puerta.nodo],ruta.puntos.first())
            assertEquals(mapa.puntos[e.nodo],ruta.puntos.last())
            assertTrue(ruta.metros in 1..3000)
        }
        assertNull(mapa.ruta(-1,0))
    }

    @Test fun perimetro() {
        val e = mapa.edificios.getValue("E26")
        assertTrue(mapa.dentro(e.centro))
        assertFalse(mapa.dentro(Punto.gps(3.45,-76.53)))
        assertNull(mapa.ajustar(Punto.gps(3.45,-76.53)))
        assertNotNull(mapa.ajustar(mapa.puntos[e.nodo]))
    }
}
