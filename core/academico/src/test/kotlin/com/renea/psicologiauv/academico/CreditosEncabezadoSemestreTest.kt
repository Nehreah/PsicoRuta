package com.renea.psicologiauv.academico

import com.renea.psicologiauv.academico.sira.AnalizadorNotas
import com.renea.psicologiauv.academico.sira.prepararImportacionSira
import com.renea.psicologiauv.model.*
import org.junit.Assert.assertEquals
import org.junit.Test

class CreditosEncabezadoSemestreTest {
    private fun materia(codigo: String, semestre: Int, creditos: Int, nota: Float = 0f, grupo: String = "") =
        Asignatura(codigo, codigo, semestre, creditos, "No", "Básica", "Básica", nota = nota, grupo = grupo)

    @Test fun planFuturo() {
        val p = ProgramaM(estudiante = Estudiante(asignaturas = listOf(materia("402001M", 1, 3), materia("402002M", 1, 4))))
        assertEquals(7, p.creditosEncabezadoSemestre(1))
    }
    @Test fun perfilAnterior() {
        val p = ProgramaM(estudiante = Estudiante(asignaturas = listOf(materia("402001M", 1, 3, 2.2f), materia("402002M", 1, 4, grupo = "02"), materia("402003M", 1, 5), materia("402004M", 2, 6))))
        assertEquals(7, p.creditosEncabezadoSemestre(1))
        assertEquals(6, p.creditosEncabezadoSemestre(2))
    }
    @Test fun historialRecursadasCanceladas() {
        val pdf = """
            PERIODO: MARZO/2026
            402001M MATERIA REPETIDA GR 01 3 2.2
            402002M MATERIA APROBADA GR 02 4 4.5
            509888M MATERIA NO SINCRONIZADA GR 04 2 1.0
            Resumen de Finalización por periodo
            PERIODO: AGOSTO/2026
            402001M MATERIA REPETIDA GR 03 3
            204357M INGLES II GR 02 2
            402003M CLASE CANCELADA GR 01 5 CANCELACIÓN: 2026-10-10
            Resumen de Finalización por periodo
        """.trimIndent()
        assertEquals(mapOf(1 to 9, 2 to 5), AnalizadorNotas.extraerCreditosMatriculadosPorSemestre(pdf))
        val p = ProgramaM(estudiante = Estudiante(asignaturas = listOf(materia("402001M", 1, 3), materia("402002M", 1, 4), materia("402003M", 2, 5), materia("402004M", 3, 6))))
        val actualizado = requireNotNull(prepararImportacionSira(pdf, p, emptyList(), emptyList())).aplicar(emptyMap(), emptyMap())
        val resultado = p.cambiarEstudiante(actualizado)
        assertEquals(9, resultado.creditosEncabezadoSemestre(1))
        assertEquals(5, resultado.creditosEncabezadoSemestre(2))
        assertEquals(6, resultado.creditosEncabezadoSemestre(3))
    }
    @Test fun totalCero() {
        val p = ProgramaM(estudiante = Estudiante(asignaturas = listOf(materia("402001M", 1, 3)), creditosMatriculadosSira = mapOf(1 to 0)))
        assertEquals(0, p.creditosEncabezadoSemestre(1))
        assertEquals(mapOf(1 to 0), AnalizadorNotas.extraerCreditosMatriculadosPorSemestre("PERIODO: MARZO/2026\n204355M INGLES I GR 01 2 E.X"))
    }
    @Test fun creditosDesconocidos() {
        val pdf = "PERIODO: MARZO/2026\n509888M MATERIA GR 01 4.5"
        assertEquals(emptyMap<Int, Int>(), AnalizadorNotas.extraerCreditosMatriculadosPorSemestre(pdf))
        assertEquals(mapOf(1 to 2), AnalizadorNotas.extraerCreditosMatriculadosPorSemestre(pdf, mapOf("509888M" to 2)))
    }
    @Test fun ceroNumerico() {
        val pdf = "PERIODO: MARZO/2026\n402001M MATERIA GR 01 3 0.0\n402002M DEPORTE GR 02 0 4.2"
        assertEquals(mapOf(1 to 3), AnalizadorNotas.extraerCreditosMatriculadosPorSemestre(pdf))
    }
}
