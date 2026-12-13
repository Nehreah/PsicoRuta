package com.renea.psicologiauv

import com.renea.psicologiauv.gui.NavegacionAcademica as Nav
import com.renea.psicologiauv.gui.PantallasApp as P
import org.junit.Assert.*
import org.junit.Test

class NavegacionAcademicaHistorialTest {
    @Test fun soloRaicesTienenBarra() {
        assertEquals(setOf(P.CONSEJERIA, P.USUARIO, P.PENSUM, P.PRACTICAS_INTRO, P.TRABAJO_GRADO), P.entries.filter(Nav::mostrarBarra).toSet())
    }
    @Test fun inicioCentrado() {
        assertEquals(listOf(P.CONSEJERIA, P.PENSUM, P.USUARIO, P.PRACTICAS_INTRO, P.TRABAJO_GRADO), Nav.pestanas)
    }
    @Test fun pestanasNoAcumulanHistorial() {
        var h = Nav.inicio()
        repeat(10) {
            for (p in Nav.pestanas) {
                h = Nav.seleccionar(h, p)
                assertEquals(if (p == P.USUARIO) listOf(P.USUARIO.name) else listOf(P.USUARIO.name, p.name), h)
            }
        }
        assertEquals(Nav.inicio(), Nav.volver(h))
    }
    @Test fun inicioNoSeDuplica() {
        val tg = Nav.abrir(Nav.inicio(), P.TRABAJO_GRADO)
        assertEquals(Nav.inicio(), Nav.seleccionar(tg, P.USUARIO))
        assertEquals(Nav.inicio(), Nav.seleccionar(Nav.inicio(), P.USUARIO))
    }
    @Test fun consejoYReglamentoConservanOrigen() {
        val pensum = Nav.abrir(Nav.inicio(), P.PENSUM)
        val tg = Nav.abrir(pensum, P.TRABAJO_GRADO)
        val reglamento = Nav.abrir(tg, P.REGLAMENTO_TRABAJO_GRADO)
        assertEquals(tg, Nav.volver(reglamento))
        assertEquals(pensum, Nav.volver(tg))
        assertEquals(tg, Nav.seleccionar(tg, P.TRABAJO_GRADO))
    }
    @Test fun evaluarYVolverAIntroduccion() {
        val intro = Nav.abrir(Nav.inicio(), P.PRACTICAS_INTRO)
        val evaluar = Nav.abrir(intro, P.PRACTICAS)
        assertEquals(intro, Nav.volver(evaluar))
        assertEquals(evaluar, Nav.abrir(evaluar, P.PRACTICAS))
        assertEquals(Nav.inicio(), Nav.abrir(evaluar, P.USUARIO))
        assertEquals(Nav.inicio(), Nav.volver(Nav.inicio()))
    }
}
