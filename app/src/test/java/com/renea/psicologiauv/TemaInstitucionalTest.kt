package com.renea.psicologiauv

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.renea.psicologiauv.ui.theme.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TemaInstitucionalTest {
    private fun contraste(a: Color, b: Color): Float {
        val x = a.luminance()
        val y = b.luminance()
        return (maxOf(x, y) + .05f) / (minOf(x, y) + .05f)
    }

    @Test fun fondosInstitucionalesSeConservan() {
        val config = obtenerTemaLinea(null)
        assertEquals(TipoLinea.NINGUNA, config.tipo)
        assertEquals(Color(0xFFFFFFFF), config.fondoClaro)
        assertEquals(Color(0xFF0F0F12), config.fondoOscuro)
    }

    @Test fun contrasteInstitucionalEnAmbosModos() {
        for (oscuro in listOf(false, true)) {
            val c = esquemaPorLinea(TipoLinea.NINGUNA, oscuro)
            val pares = listOf(c.primary to c.onPrimary, c.primary to c.background,
                c.background to c.onBackground, c.surface to c.onSurface,
                c.surfaceVariant to c.onSurfaceVariant,
                c.primaryContainer to c.onPrimaryContainer,
                c.secondaryContainer to c.onSecondaryContainer,
                c.secondary to c.onSecondary)
            for ((a, b) in pares) assertTrue("Contraste insuficiente: $a / $b", contraste(a, b) >= 4.5f)
        }
    }

    @Test fun doceVariantesCoincidenConSuConfiguracion() {
        for (tipo in TipoLinea.values()) {
            val config = obtenerTemaLinea(tipo.nombre)
            assertEquals(tipo, config.tipo)
            assertEquals(config.fondoClaro, esquemaPorLinea(tipo, false).background)
            assertEquals(config.fondoOscuro, esquemaPorLinea(tipo, true).background)
        }
    }

    @Test fun estadosSemanticosSeConservanEnTodasLasVariantes() {
        for (tipo in TipoLinea.values()) {
            val claro = esquemaPorLinea(tipo, false)
            val oscuro = esquemaPorLinea(tipo, true)
            assertEquals(SuccessLight, claro.tertiary)
            assertEquals(SuccessDark, oscuro.tertiary)
            assertEquals(ErrorLight, claro.error)
            assertEquals(ErrorDark, oscuro.error)
        }
    }
}
