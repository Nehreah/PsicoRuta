package com.renea.psicologiauv.academico

import com.renea.psicologiauv.model.NotaImportada
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InterpreteNotaTest {

    @Test
    fun comaYPuntoProducenElMismoValor() {
        val conComa = interpretarEntradaNota("4,5", null)
        val conPunto = interpretarEntradaNota("4.5", null)
        assertEquals(NotaImportada.Numerica(4.5f), (conComa as ResultadoNotaEntrada.Valida).calificacion)
        assertEquals(NotaImportada.Numerica(4.5f), (conPunto as ResultadoNotaEntrada.Valida).calificacion)
    }

    @Test
    fun marcasEspecialesSeNormalizanConYSinPuntos() {
        assertEquals("C.U", interpretarMarcaEspecial("cu"))
        assertEquals("C.U", interpretarMarcaEspecial(" C.U "))
        assertEquals("E.X", interpretarMarcaEspecial("ex"))
        assertEquals("A.P", interpretarMarcaEspecial("a.p"))
    }

    @Test
    fun entradasInvalidasSeRechazanSinRevertirSilenciosamente() {
        listOf("4,5.0", "abc", "NaN", "Infinity", "-0.1", "5.1").forEach { entrada ->
            val resultado = interpretarEntradaNota(entrada, null)
            assertTrue("Debió rechazarse '$entrada'", resultado is ResultadoNotaEntrada.Invalida)
        }
    }

    @Test
    fun entradaVaciaSinMarcaEsVaciaYConMarcaEsValida() {
        assertTrue(interpretarEntradaNota("", null) is ResultadoNotaEntrada.Vacia)
        val conMarca = interpretarEntradaNota("", "E.X")
        assertEquals(NotaImportada.Especial("E.X"), (conMarca as ResultadoNotaEntrada.Valida).calificacion)
    }
}
