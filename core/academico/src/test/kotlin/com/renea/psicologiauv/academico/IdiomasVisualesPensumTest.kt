package com.renea.psicologiauv.academico
import com.renea.psicologiauv.academico.sira.*
import com.renea.psicologiauv.model.*
import org.junit.Assert.*
import org.junit.Test

class IdiomasVisualesPensumTest {
    private val base = Estudiante(asignaturas = listOf(ReglaIngles.vacio(1), ReglaIngles.vacio(2)))
    private val pdf = """
        PERIODO: MARZO/2025
        204025C INGLES I GR 01 2 2.4
        Resumen de Finalización
        PERIODO: AGOSTO/2025
        204355M INGLES I GR 02 3 4.3
        204026C INGLES II GR 01 2 E.X
        Resumen de Finalización
        PERIODO: MARZO/2026
        204027C INGLES III GR 01 2 4.2
        509888M FRANCES I GR 01 2 4.5
        Resumen de Finalización
        PERIODO: AGOSTO/2026
        204368M INGLES IV GR 01 3
        509889M ALEMAN I GR 01 2 CANCELACIÓN: 2026-10-10
        Resumen de Finalización
    """.trimIndent()
    private fun importar(texto: String = pdf, previo: Estudiante = base) =
        requireNotNull(prepararImportacionSira(texto, ProgramaM(estudiante = previo), emptyList(), emptyList()))
            .also { assertTrue(it.sinCoincidencia.isEmpty()) }.aplicar(emptyMap(), emptyMap())
    @Test fun todosLosIdiomasEnSuPeriodo() {
        val p = ProgramaM(estudiante = importar())
        val filas = p.asignaturasVisualesPensum("Idiomas")
        assertEquals(setOf(1 to "204025C", 2 to "204355M", 2 to "204026C", 3 to "204027C", 3 to "509888M", 4 to "204368M"), filas.map { it.semestre to it.codigo }.toSet())
        assertEquals(6, filas.size)
        assertEquals(2.4f, filas.first { it.codigo == "204025C" }.nota)
        assertEquals(0, filas.first { it.codigo == "204026C" }.creditos)
        assertTrue(filas.first { it.codigo == "204368M" }.sinNota())
        assertEquals(0, ProgramaM(estudiante = base).asignaturasVisualesPensum().size)
        assertTrue(p.esIdiomaHistoricoPensum(filas.first { it.codigo == "204025C" }))
        assertEquals(false, p.esIdiomaHistoricoPensum(filas.first { it.codigo == "204355M" }))
    }
    @Test fun historialNoAlteraCalculos() {
        val e = importar()
        val con = ProgramaM(estudiante = e)
        val sin = ProgramaM(estudiante = e.copy(historialIdiomasSira = emptyList()))
        assertEquals(sin.promedioGeneral(), con.promedioGeneral())
        assertEquals(sin.creditosQueSirvenParaCarrera(), con.creditosQueSirvenParaCarrera())
        assertEquals(sin.requisitoInglesCumplido(), con.requisitoInglesCumplido())
        for (s in 1..10) {
            assertEquals(sin.promedioSemestre(s), con.promedioSemestre(s))
            assertEquals(sin.creditosEncabezadoSemestre(s), con.creditosEncabezadoSemestre(s))
            assertEquals(sin.semestreCompletado(s), con.semestreCompletado(s))
        }
    }
    @Test fun reimportarNoDuplicaYRespetaFiltros() {
        val e = importar()
        val otra = importar(previo = e)
        assertEquals(e.historialIdiomasSira, otra.historialIdiomasSira)
        val p = ProgramaM(estudiante = otra)
        assertEquals(6, p.asignaturasVisualesPensum("Idiomas").size)
        assertEquals(4, p.asignaturasVisualesPensum("Idiomas", true).size)
        assertEquals(2, p.asignaturasVisualesPensum("Idiomas", false).size)
    }
    @Test fun repeticionMismoCodigoNoRepiteNotaAnterior() {
        val e = importar("PERIODO: MARZO/2026\n204355M INGLES I GR 01 3 2.3\nResumen de Finalización\nPERIODO: AGOSTO/2026\n204355M INGLES I GR 02 3")
        val p = ProgramaM(estudiante = e)
        val filas = p.asignaturasVisualesPensum("Idiomas").sortedBy { it.semestre }
        assertEquals(listOf(1, 2), filas.map { it.semestre })
        assertEquals(2.3f, filas.first().nota)
        assertTrue(filas.last().sinNota())
        assertEquals(1, e.asignaturas.count { it.codigo == "204355M" })
        assertEquals(3, p.creditosEncabezadoSemestre(1))
        assertEquals(3, p.creditosEncabezadoSemestre(2))
    }
    @Test fun idiomaEnSemestreDoceVisibleSinContarComoObligatoria() {
        val idioma = ReglaIngles.vacio(1).copy(codigo = "204355M", semestre = 12, creditos = 3, nota = 4.2f)
        val p = ProgramaM(estudiante = base.copy(asignaturas = listOf(idioma)))
        assertEquals(12, p.semestresDelPlan().last())
        assertEquals(listOf(idioma), p.asignaturasVisualesPensum())
        assertEquals(false, p.semestreCompletadoAutomatico(12))
    }
}
