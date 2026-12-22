package com.renea.psicologiauv

import com.renea.psicologiauv.data.ImprimirPDF
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ImprimirPdfAjusteTest {

    @Test
    fun nombresLargosConPrefijoIdenticoSePartenSinTruncarConPuntosSuspensivos() {
        val nombre1 = "Seminario de Investigación Aplicada en Psicología Organizacional I"
        val nombre2 = "Seminario de Investigación Aplicada en Psicología Organizacional II"

        val lineas1 = ImprimirPDF.partirLineasPorAncho(nombre1, 270f) { it.length * 6f }
        val lineas2 = ImprimirPDF.partirLineasPorAncho(nombre2, 270f) { it.length * 6f }

        assertTrue(lineas1.size >= 2)
        assertTrue(lineas2.size >= 2)
        assertFalse(lineas1.joinToString(" ").contains("..."))
        assertEquals(nombre1, lineas1.joinToString(" "))
        assertEquals(nombre2, lineas2.joinToString(" "))
    }
}
