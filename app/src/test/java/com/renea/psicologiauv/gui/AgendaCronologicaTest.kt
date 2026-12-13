package com.renea.psicologiauv.gui

import com.renea.psicologiauv.aplicacion.fechaValida
import org.junit.Assert.*
import org.junit.Test

class AgendaCronologicaTest {
    private data class Registro(val id: Int, val fecha: String)
    private val registros = listOf(Registro(1,"2026-12-15"), Registro(2,"2026-12-12"),
        Registro(3,"2026-12-13"), Registro(4,"2026-12-15"), Registro(5,"2026-02-30"), Registro(6,""))
    private fun grupos(incluir: Boolean, entrada: List<Registro> = registros) =
        agruparAgendaGui(entrada,"2026-12-13",incluir,{ it.fecha },::fechaValida)

    @Test fun proximasOrdenadasIncluyenHoy() {
        assertEquals(listOf("2026-12-13","2026-12-15",null), grupos(false).map { it.fecha })
        assertEquals(listOf(3,1,4,5,6), grupos(false).flatMap { it.elementos }.map { it.id })
    }
    @Test fun mostrarVencidasNoPierdeRegistros() {
        assertEquals(listOf("2026-12-12","2026-12-13","2026-12-15",null), grupos(true).map { it.fecha })
        assertEquals(registros.toSet(), grupos(true).flatMap { it.elementos }.toSet())
    }
    @Test fun conservaDuplicadosYFechasInvalidas() {
        val entrada = registros + registros.first()
        assertEquals(entrada.groupingBy { it }.eachCount(), grupos(true,entrada).flatMap { it.elementos }.groupingBy { it }.eachCount())
        assertEquals(listOf(5,6), grupos(true).last().elementos.map { it.id })
    }
    @Test fun listaVacia() { assertTrue(grupos(false, emptyList()).isEmpty()) }
}
