package com.renea.psicologiauv

import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.renea.psicologiauv.gui.VarianteTarjetaGui
import com.renea.psicologiauv.gui.aparienciaTarjetaGui
import com.renea.psicologiauv.ui.theme.TipoLinea
import com.renea.psicologiauv.ui.theme.TokensVisuales
import com.renea.psicologiauv.ui.theme.esquemaPorLinea
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TarjetasTematicasTest {
    @Test fun superficiesOpacasYTematicas() {
        for (tipo in TipoLinea.values()) for (oscuro in listOf(false, true)) {
            val scheme = esquemaPorLinea(tipo, oscuro)
            for (variante in VarianteTarjetaGui.values()) {
                val a = aparienciaTarjetaGui(scheme, variante)
                assertEquals(1f, a.inicio.alpha, 0.001f)
                assertEquals(1f, a.fin.alpha, 0.001f)
                assertEquals(scheme.surfaceContainerLow, a.fin)
                assertEquals(scheme.onSurface, a.contenido)
            }
        }
    }

    @Test fun contrasteDeTextoEnLosDegradados() {
        for (tipo in TipoLinea.values()) for (oscuro in listOf(false, true)) {
            val scheme = esquemaPorLinea(tipo, oscuro)
            for (variante in VarianteTarjetaGui.values()) {
                val a = aparienciaTarjetaGui(scheme, variante)
                for (paso in 0..10) {
                    val fondo = lerp(a.inicio, a.fin, paso / 10f).luminance()
                    for (texto in listOf(a.contenido, scheme.onSurfaceVariant)) {
                        val l = texto.luminance()
                        val contraste = (maxOf(l, fondo) + .05f) / (minOf(l, fondo) + .05f)
                        assertTrue("$tipo / $oscuro / $variante / $paso: $contraste", contraste >= 4.5f)
                    }
                }
            }
        }
    }

    @Test fun dimensionesIndependientesDelTema() {
        for (tipo in TipoLinea.values()) for (oscuro in listOf(false, true)) {
            val scheme = esquemaPorLinea(tipo, oscuro)
            val principal = aparienciaTarjetaGui(scheme, VarianteTarjetaGui.PRINCIPAL)
            val interna = aparienciaTarjetaGui(scheme, VarianteTarjetaGui.INTERNA)
            val destacada = aparienciaTarjetaGui(scheme, VarianteTarjetaGui.DESTACADA)
            assertEquals(TokensVisuales.formaTarjeta, principal.forma)
            assertEquals(TokensVisuales.formaTarjetaInterna, interna.forma)
            assertEquals(principal.forma, destacada.forma)
            assertEquals(TokensVisuales.bordeNormal, principal.grosorBorde)
            assertEquals(TokensVisuales.bordeSutil, interna.grosorBorde)
            assertEquals(TokensVisuales.elevacionPlana, interna.sombra)
        }
    }

    @Test fun bordeDestacadoDerivaDelAcentoActivo() {
        for (tipo in TipoLinea.values()) for (oscuro in listOf(false, true)) {
            val scheme = esquemaPorLinea(tipo, oscuro)
            assertEquals(scheme.outlineVariant, aparienciaTarjetaGui(scheme, VarianteTarjetaGui.PRINCIPAL).borde)
            assertEquals(lerp(scheme.outlineVariant, scheme.primary, .30f),
                aparienciaTarjetaGui(scheme, VarianteTarjetaGui.DESTACADA).borde)
        }
    }
}
