package com.renea.psicologiauv

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.renea.psicologiauv.gui.*
import com.renea.psicologiauv.ui.theme.TipoLinea
import com.renea.psicologiauv.ui.theme.esquemaPorLinea
import org.junit.Assert.*
import org.junit.Test

class IndicadoresProgresoTest {
    @Test fun valoresFueraDeRango() {
        assertEquals(0f, fraccionVisual(Float.NaN), 0f)
        assertEquals(0f, fraccionVisual(-.3f), 0f)
        assertEquals(1f, fraccionVisual(1.2f), 0f)
        assertEquals(.73f, fraccionVisual(.73f), 0f)
    }
    @Test fun segmentosCompletosYParciales() {
        assertEquals(List(8) { 1f } + 0f, (0..8).map { fraccionSegmento(24, it, 3) })
        assertEquals(1f / 3f, fraccionSegmento(25, 8, 3), .00001f)
        assertEquals(2f / 3f, fraccionSegmento(26, 8, 3), .00001f)
        assertEquals(0f, fraccionSegmento(25, 8, 0), 0f)
        assertEquals(0f, fraccionSegmento(25, -1, 3), 0f)
    }
    @Test fun arcosNoRecortados() {
        val circulo = geometriaArcoVisual(112f, 112f, 9f, false)!!
        assertEquals(4.5f, circulo.izquierda, .001f)
        assertEquals(103f, circulo.diametro, .001f)
        val semi = geometriaArcoVisual(72f, 58f, 6f, true)!!
        assertEquals(58f, semi.arriba + semi.diametro / 2f + 3f, .001f)
        assertTrue(semi.arriba - 3f >= 0f)
        assertNull(geometriaArcoVisual(2f, 2f, 9f, false))
    }
    @Test fun coloresTematicosYEstado() {
        for (tipo in TipoLinea.values()) for (oscuro in listOf(false, true)) {
            val scheme = esquemaPorLinea(tipo, oscuro)
            val c = coloresProgresoGui(tipo, oscuro, scheme)
            for (extremo in listOf(c.inicio, c.fin)) {
                val a = extremo.luminance(); val b = c.pista.luminance()
                assertTrue("$tipo $oscuro", (maxOf(a,b)+.05f)/(minOf(a,b)+.05f) >= 3f)
            }
            val estado = Color(0xFF2E7D32)
            val semantico = coloresProgresoGui(tipo, oscuro, scheme, estado)
            assertEquals(estado, semantico.inicio)
            assertEquals(estado, semantico.fin)
        }
    }
}
