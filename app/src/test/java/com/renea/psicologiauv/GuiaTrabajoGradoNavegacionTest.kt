package com.renea.psicologiauv

import com.renea.psicologiauv.gui.NavegacionAcademica as Nav
import com.renea.psicologiauv.gui.PantallasApp as P
import org.junit.Assert.*
import org.junit.Test

class GuiaTrabajoGradoNavegacionTest {
    @Test fun guiaEsDetalleYConservaOrigen() {
        val tg = Nav.abrir(Nav.inicio(), P.TRABAJO_GRADO)
        val guia = Nav.abrir(tg, P.GUIA_TRABAJO_GRADO)
        assertFalse(Nav.mostrarBarra(P.GUIA_TRABAJO_GRADO))
        assertEquals(P.GUIA_TRABAJO_GRADO.name, guia.last())
        assertEquals(tg, Nav.volver(guia))
        assertEquals(guia, Nav.abrir(guia, P.GUIA_TRABAJO_GRADO))
        assertEquals(Nav.inicio(), Nav.abrir(guia, P.USUARIO))
    }
}
