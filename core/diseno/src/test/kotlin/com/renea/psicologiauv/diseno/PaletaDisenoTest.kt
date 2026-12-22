package com.renea.psicologiauv.diseno

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class PaletaDisenoTest {

    @Test
    fun todasLasSeisPaletasTienenEsquemasClaroYOscuroDistintos() {
        assertEquals(6, PaletaDiseno.entries.size)
        PaletaDiseno.entries.forEach { paleta ->
            val claro = paleta.esquema(oscuro = false)
            val oscuro = paleta.esquema(oscuro = true)
            assertNotEquals(claro.background, oscuro.background)
            assertNotEquals(claro.primary, claro.onPrimary)
            assertNotEquals(oscuro.primary, oscuro.onPrimary)
            assertEquals(paleta, PaletaDiseno.desdeId(paleta.id))
        }
    }

    @Test
    fun institucionSustituyeANeutroConIdEstable() {
        val inst = PaletaDiseno.desdeId("institucional")
        assertNotNull(inst)
        assertEquals("Institucional", inst!!.etiqueta)
    }
}
