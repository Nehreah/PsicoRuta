package com.renea.psicologiauv.academico

import com.renea.psicologiauv.academico.sira.DecisionComplementaria
import com.renea.psicologiauv.academico.sira.prepararImportacionSira
import com.renea.psicologiauv.model.*
import org.junit.Assert.*
import org.junit.Test

class ImportacionSiraTest {
    @Test
    fun preparaSinModificarYAplicaCreditosYRevisionDeMaterias() {
        val estudiante = Estudiante(asignaturas = listOf(
            materia("3", "Electiva profesional"),
            materia("1", "Electiva complementaria"),
            materia("2", "Electiva complementaria")
        ))
        val pdf = """
            PERIODO: AGOSTO/2026 - DICIEMBRE/2026
            408777M ELECTIVA REAL GR 01 2 4.2
            509888M MATERIA ADICIONAL GR 02 4 5.0
            Resumen de Finalización por periodo
        """.trimIndent()
        val catalogo = listOf(ElectivaProfesionalCatalogo("Electiva real", "408777M", 3))
        val propuesta = requireNotNull(prepararImportacionSira(pdf, ProgramaM(estudiante = estudiante), catalogo, emptyList()))
        assertSame(estudiante, propuesta.original)
        assertEquals(listOf("3", "1", "2"), estudiante.asignaturas.map { it.codigo })
        assertEquals(listOf("509888M"), propuesta.sinCoincidencia.map { it.codigo })

        val actualizado = propuesta.aplicar(
            mapOf("509888M" to DecisionComplementaria("Nombre revisado", 0)), emptyMap()
        )
        assertEquals(2, actualizado.asignaturas.first { it.codigo == "408777M" }.creditos)
        val complementaria = actualizado.asignaturas.first { it.codigo == "509888M" }
        assertEquals("Electiva complementaria", complementaria.componente)
        assertEquals("Nombre revisado", complementaria.nombre)
        assertEquals("02", complementaria.grupo)
        assertEquals(2, propuesta.resumir(actualizado).nuevas)
    }

    @Test
    fun registraExtracurricularSinDuplicarlaCuandoSeRepiteElPdf() {
        val pdf = "PERIODO: AGOSTO/2026\n509888M MATERIA ADICIONAL GR 02 4 5.0"
        val programa = ProgramaM(estudiante = Estudiante(asignaturas = emptyList()))
        val primera = requireNotNull(prepararImportacionSira(pdf, programa, emptyList(), emptyList()))
        val guardado = primera.aplicar(emptyMap(), emptyMap())
        assertEquals("Extracurricular", guardado.asignaturas.single().componente)
        val segunda = requireNotNull(prepararImportacionSira(pdf, programa.cambiarEstudiante(guardado), emptyList(), emptyList()))
        val repetido = segunda.aplicar(emptyMap(), emptyMap())
        assertEquals(guardado, repetido)
        assertEquals(0, segunda.resumir(repetido).nuevas)
    }

    @Test
    fun matriculaDelUltimoPeriodoNoDependeDelSemestreCalculado() {
        val pdf = """
            PERIODO: MARZO/2026
            402010M MATERIA REPETIDA GR 01 3 2.2
            PERIODO: AGOSTO/2026
            402010M MATERIA REPETIDA GR 03 3
            402020M CLASE CANCELADA GR 02 3 CANCELACIÓN: 2026-10-10
            Resumen de Finalización por periodo
        """.trimIndent()
        val programa = ProgramaM(estudiante = Estudiante(asignaturas = listOf(materia("402010M"), materia("402020M"))))
        val propuesta = requireNotNull(prepararImportacionSira(pdf, programa, emptyList(), emptyList()))
        val guardado = propuesta.aplicar(emptyMap(), emptyMap())
        assertEquals(mapOf("402010M" to "03"), guardado.matriculaSira)
        val catalogo = listOf(
            AsignaturaHorario("402010M", "Materia repetida", "GR 03", "LUN", "8-10", 8, 10, "101"),
            AsignaturaHorario("402010M", "Materia repetida", "01", "MAR", "8-10", 8, 10, "102")
        )
        assertEquals(listOf(catalogo.first()), HorarioAcademico.resolver(guardado, 1, catalogo))
    }

    private fun materia(codigo: String, componente: String = "Básica") =
        Asignatura(codigo, codigo, 1, 3, "No", componente, "Formación profesional")
}
