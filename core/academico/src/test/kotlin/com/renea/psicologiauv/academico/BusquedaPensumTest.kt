package com.renea.psicologiauv.academico

import com.renea.psicologiauv.model.*
import org.junit.Assert.*
import org.junit.Test

class BusquedaPensumTest {
    private val neuro = Asignatura("Neuroanatomía", "402256M", 2, 3, "", "", "", 4.8f)
    private val clinica = neuro.copy(nombre = "Fundamentos de Psicología Clínica", codigo = "402182M", nota = 4.7f)
    private val idioma = neuro.copy(nombre = "Inglés IV", codigo = "204368M", semestre = 12, componente = "Idioma", nivelIdioma = 4)
    private val anterior = idioma.copy(semestre = 5, nota = 2.0f)
    private val filas = listOf(idioma, neuro, clinica, anterior)

    @Test fun buscaNombreParcialSinTildesNiMayusculas() {
        assertEquals(listOf(neuro), BusquedaPensum.buscar(filas, "  NEUROANATOMIA "))
        assertEquals(listOf(clinica), BusquedaPensum.buscar(filas, "clinica psicologia"))
    }
    @Test fun buscaCodigoParcialOCompleto() {
        assertEquals(listOf(neuro), BusquedaPensum.buscar(filas, "402256m"))
        assertEquals(listOf(clinica), BusquedaPensum.buscar(filas, "2182"))
    }
    @Test fun permiteCombinarNombreYCodigo() {
        assertEquals(listOf(clinica), BusquedaPensum.buscar(filas, "psicologia 402182"))
    }
    @Test fun conservaIntentosDeDistintosSemestres() {
        assertEquals(listOf(anterior, idioma), BusquedaPensum.buscar(filas, "ingles iv"))
        assertEquals(listOf(anterior, idioma), BusquedaPensum.buscar(filas, "204368M"))
    }
    @Test fun consultasVaciasONoEncontradas() {
        for (q in listOf("", "   ", "...", "astronomia")) assertTrue(BusquedaPensum.buscar(filas, q).isEmpty())
    }
    @Test fun devuelveMismasFilasSinCambiarCreditosNiNotas() {
        val hallada = BusquedaPensum.buscar(filas, "neuro").single()
        assertSame(neuro, hallada)
        assertEquals(3, hallada.creditos)
        assertEquals(4.8f, hallada.nota)
        assertEquals(listOf(idioma, neuro, clinica, anterior), filas)
    }
    @Test fun consultaProyeccionRealSinDuplicarIdiomas() {
        val p = ProgramaM(estudiante = Estudiante(asignaturas = listOf(neuro, idioma), historialIdiomasSira = listOf(anterior, idioma)))
        val antes = p.estudiante
        val resultados = BusquedaPensum.buscar(p.asignaturasVisualesPensum(), "ingles")
        assertEquals(listOf(5, 12), resultados.map { it.semestre })
        assertEquals(12, p.semestresDelPlan().last())
        assertEquals(antes, p.estudiante)
        assertTrue(p.esIdiomaHistoricoPensum(resultados.first()))
    }
}
