package com.renea.psicologiauv

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.renea.psicologiauv.ui.theme.TipoLinea
import com.renea.psicologiauv.ui.theme.coloresIconoTematico
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IconografiaTematicaTest {
    @Test fun seisGradientesDiferentes() {
        assertEquals(6, TipoLinea.values().map(::coloresIconoTematico).toSet().size)
    }

    @Test fun extremosOpacosYContrasteNoTextual() {
        for (tipo in TipoLinea.values()) {
            val colores = coloresIconoTematico(tipo)
            assertEquals(Color.White, colores.contenido)
            for (fondo in listOf(colores.inicio, colores.fin)) {
                assertEquals(1f, fondo.alpha, 0f)
                assertTrue("Contraste de $tipo", 1.05f / (fondo.luminance() + .05f) >= 3f)
            }
        }
    }

    @Test fun gradienteDesciendeEnLosTresCanales() {
        for (tipo in TipoLinea.values()) {
            val (inicio, fin) = coloresIconoTematico(tipo)
            assertTrue(inicio.red >= fin.red && inicio.green >= fin.green && inicio.blue >= fin.blue)
        }
    }
}
