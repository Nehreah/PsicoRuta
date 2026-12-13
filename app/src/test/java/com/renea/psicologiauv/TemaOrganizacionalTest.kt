package com.renea.psicologiauv

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.renea.psicologiauv.ui.theme.PaletaOrganizacional
import com.renea.psicologiauv.ui.theme.obtenerTemaLinea
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TemaOrganizacionalTest {
    private fun contraste(a: Color, b: Color): Float {
        val x = a.luminance()
        val y = b.luminance()
        return (maxOf(x, y) + .05f) / (minOf(x, y) + .05f)
    }

    @Test fun fondosCoincidenConConfiguracion() {
        val config = obtenerTemaLinea("Organizacional")
        assertEquals(config.fondoOscuro, PaletaOrganizacional.esquema(true).background)
        assertEquals(config.fondoClaro, PaletaOrganizacional.esquema(false).background)
    }

    @Test fun contrasteDeTextoYAccionesEnAmbosModos() {
        for (oscuro in listOf(false, true)) {
            val c = PaletaOrganizacional.esquema(oscuro)
            val pares = listOf(c.primary to c.onPrimary, c.primary to c.background,
                c.background to c.onBackground, c.surface to c.onSurface,
                c.surfaceVariant to c.onSurfaceVariant,
                c.primaryContainer to c.onPrimaryContainer,
                c.secondaryContainer to c.onSecondaryContainer,
                c.secondary to c.onSecondary)
            for ((a, b) in pares) assertTrue("Contraste insuficiente: $a / $b", contraste(a, b) >= 4.5f)
        }
    }

    @Test fun otrasLineasConservanFondosOscuros() {
        assertEquals(Color(0xFF221217), obtenerTemaLinea("Clínica").fondoOscuro)
        assertEquals(Color(0xFF111E15), obtenerTemaLinea("Social").fondoOscuro)
        assertEquals(Color(0xFF0F1B2C), obtenerTemaLinea("Neuroclínica").fondoOscuro)
        assertEquals(Color(0xFF261C0F), obtenerTemaLinea("Educativa").fondoOscuro)
        assertEquals(Color(0xFF0F0F12), obtenerTemaLinea(null).fondoOscuro)
    }

    @Test fun estadosSemanticosNoDependenDeLaMarca() {
        val claro = PaletaOrganizacional.esquema(false)
        val oscuro = PaletaOrganizacional.esquema(true)
        assertEquals(com.renea.psicologiauv.ui.theme.SuccessLight, claro.tertiary)
        assertEquals(com.renea.psicologiauv.ui.theme.SuccessDark, oscuro.tertiary)
        assertEquals(com.renea.psicologiauv.ui.theme.ErrorLight, claro.error)
        assertEquals(com.renea.psicologiauv.ui.theme.ErrorDark, oscuro.error)
    }
}
