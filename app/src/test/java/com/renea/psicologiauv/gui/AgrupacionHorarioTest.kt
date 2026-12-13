package com.renea.psicologiauv.gui

import com.renea.psicologiauv.model.AsignaturaHorario
import org.junit.Assert.*
import org.junit.Test

class AgrupacionHorarioTest {
    private fun clase(dia: String, inicio: Int, fin: Int = inicio + 1, nombre: String = "Clase") =
        AsignaturaHorario(diaClase = dia, horaInicio = inicio, horaFin = fin, nombreAsignatura = nombre)

    @Test fun ordenCronologicoYDiasConSesiones() {
        val entrada = listOf(clase("MIE", 14), clase("LUN", 9), clase("MIE", 7), clase("DOM", 8))
        val grupos = agruparHorarioGui(entrada)
        assertEquals(listOf("LUN", "MIE", "DOM"), grupos.map { it.codigo })
        assertEquals(listOf(7, 14), grupos[1].sesiones.map { it.horaInicio })
        assertEquals("1 sesión", grupos[0].etiquetaSesiones)
        assertEquals("2 sesiones", grupos[1].etiquetaSesiones)
        assertEquals("Mié", grupos[1].nombreCorto)
    }

    @Test fun desempateConservaTodasLasSesiones() {
        val entrada = listOf(clase("MAR", 8, 10, "Z"), clase("MAR", 8, 9, "B"), clase("MAR", 8, 9, "A"))
        val duplicada = entrada + entrada.first()
        val salida = agruparHorarioGui(duplicada).single().sesiones
        assertEquals(listOf("A", "B", "Z", "Z"), salida.map { it.nombreAsignatura })
        assertEquals(duplicada.groupingBy { it }.eachCount(), salida.groupingBy { it }.eachCount())
    }

    @Test fun diaNoReconocidoNoPierdeDatos() {
        val entrada = listOf(clase("X", 8), clase("LUN", 9), clase("", 14))
        val salida = agruparHorarioGui(entrada)
        assertEquals(listOf("LUN", "", "X"), salida.map { it.codigo })
        assertEquals("Día sin definir", salida[1].nombreCompleto)
        assertEquals(entrada.size, salida.sumOf { it.sesiones.size })
    }

    @Test fun vacioYFormatoDeHora() {
        assertTrue(agruparHorarioGui(emptyList()).isEmpty())
        assertEquals("07:00", horaHorarioGui(7))
        assertEquals("17:00", horaHorarioGui(17))
    }
}
