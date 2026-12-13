package com.renea.psicologiauv.academico

import com.renea.psicologiauv.academico.sira.*
import org.junit.Assert.*
import org.junit.Test

class FormatoRealSiraTest {
    @Test fun encabezadoConDobleGuionDespuesDeLasFilas() {
        val texto = "PERIODO: MARZO/2023\n402000M 01 00 MATERIA N AB SOC 3 4.5\nEstudiante : 202300001 -- PÉREZ MUÑOZ ANA\nDocumento: C.C. 999999999"
        val identidad = AnalizadorIdentidadSira.extraer(texto)
        assertEquals("Pérez Muñoz Ana", identidad.nombre)
        assertEquals(202300001, identidad.codigo)
    }
    @Test fun columnasRealesYExencion() {
        val texto = "204355M 00 00 INGLÉS CON FINES GENERALES Y ACADÉM. I EX AB LCO 0 E.X\n204001M 00 00 ESPAÑOL EX   0 E.X\n402000M 01 00 MÉTODOS II N AB SOC 4\n403000M 01 00 OTRA ASIGNATURA N AB SOC 3 4.5"
        assertEquals("Inglés Con Fines Generales Y Académ. I", AnalizadorNotas.nombreAsignatura(texto, "204355M"))
        assertEquals("Español", AnalizadorNotas.nombreAsignatura(texto, "204001M"))
        assertEquals("Métodos II", AnalizadorNotas.nombreAsignatura(texto, "402000M"))
        assertEquals(4, AnalizadorNotas.creditosAsignatura(texto, "402000M"))
        assertEquals(0, AnalizadorNotas.creditosAsignatura(texto, "204001M"))
    }
    @Test fun reconstruyeNombrePartidoSinColumnasVecinas() {
        val glifos = mutableListOf<GlifoSira>()
        fun escribir(texto: String, x: Float, y: Float) {
            texto.forEachIndexed { i, c -> glifos.add(GlifoSira(c.toString(), x+i*4f, y, 4f)) }
        }
        escribir("CÓDIGO", 7f, 20f); escribir("GR", 56f, 20f)
        escribir("SDE", 79f, 20f); escribir("ASIGNATURA", 105f, 20f); escribir("TM", 273f, 20f)
        escribir("402000M", 7f, 40f); escribir("01", 60f, 40f); escribir("00", 85f, 40f)
        escribir("EVALUACIÓN Y", 105f, 35f); escribir("DIAGNÓSTICO II", 105f, 45f)
        escribir("N", 279f, 40f); escribir("AB", 298f, 40f); escribir("SOC", 317f, 40f)
        escribir("402001M", 7f, 62f); escribir("OTRA MATERIA", 105f, 62f)
        val filas = NombresSiraPorPosicion.extraerPagina(glifos)
        assertEquals(listOf(NombresSiraPorPosicion.Fila("402000M", "EVALUACIÓN Y DIAGNÓSTICO II"), NombresSiraPorPosicion.Fila("402001M", "OTRA MATERIA")), filas)
        val raw = "402000M 01 00 EVALUACIÓN YDIAGNÓSTICO II N AB SOC 4 4.5\n402001M 01 00 OTRA MATERIA N AB SOC 3"
        val corregido = NombresSiraPorPosicion.corregirTexto(raw, filas)
        assertEquals("402000M 01 00 EVALUACIÓN Y DIAGNÓSTICO II N AB SOC 4 4.5\n402001M 01 00 OTRA MATERIA N AB SOC 3", corregido)
    }
    @Test fun noMezclaNombreDeIntentosSiFaltaUnaFila() {
        val texto = "402000M 01 00 MATERIA N AB SOC 3 4.0\n402000M 02 00 MATERIA N AB SOC 3 4.8"
        assertEquals(texto, NombresSiraPorPosicion.corregirTexto(texto, listOf(NombresSiraPorPosicion.Fila("402000M", "OTRO NOMBRE"))))
    }
}
