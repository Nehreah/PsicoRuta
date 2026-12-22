package com.renea.psicologiauv

import com.renea.psicologiauv.diseno.GeometriaOndas
import com.renea.psicologiauv.diseno.PaletaInstitucional
import com.renea.psicologiauv.diseno.PaletaOrganizacional
import com.renea.psicologiauv.ui.theme.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OndasTematicasTest {
    @Test fun curvasNormalizadasYCompletas() {
        for (puntos in listOf(GeometriaOndas.posterior, GeometriaOndas.anterior, GeometriaOndas.encabezado)) {
            assertEquals(0, (puntos.size - 2) % 6)
            assertEquals(0f, puntos.first(), 0f)
            assertEquals(1f, puntos[puntos.lastIndex - 1], 0f)
            assertTrue(puntos.all { it in 0f..1f })
            assertTrue(puntos.filterIndexed { i, _ -> i % 2 == 0 }.zipWithNext().all { (a,b) -> a <= b })
        }
    }

    @Test fun alturaAdaptableConLimite() {
        assertEquals(116f, GeometriaOndas.altoInferior(400f, 260f), .001f)
        assertEquals(260f, GeometriaOndas.altoInferior(1200f, 260f), .001f)
    }

    @Test fun dimensionesInvalidasNoGeneranOndas() {
        assertEquals(0f, GeometriaOndas.altoInferior(0f, 260f), 0f)
        assertEquals(0f, GeometriaOndas.altoInferior(Float.NaN, 260f), 0f)
        assertEquals(0f, GeometriaOndas.altoInferior(400f, -1f), 0f)
        assertEquals(0f, GeometriaOndas.altoInferior(400f, Float.POSITIVE_INFINITY), 0f)
    }

    @Test fun seisPaletasEnAmbosModos() {
        val tipos = TipoLinea.values()
        assertEquals(6, tipos.size)
        for (oscuro in listOf(false, true)) {
            val colores = tipos.map { colorOndaTematica(it, oscuro) }
            assertEquals(6, colores.distinct().size)
            assertTrue(colores.all { it.alpha == 1f })
        }
        assertEquals(PaletaOrganizacional.ondaOscura, colorOndaTematica(TipoLinea.ORGANIZACIONAL, true))
        assertEquals(PaletaInstitucional.ondaClara, colorOndaTematica(TipoLinea.NINGUNA, false))
    }
}
