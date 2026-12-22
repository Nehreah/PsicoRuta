package com.renea.psicologiauv.academico

import com.renea.psicologiauv.model.Asignatura
import com.renea.psicologiauv.model.Estudiante
import com.renea.psicologiauv.model.ProgramaM
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class CalculoPromediosTest {

    private fun asignatura(
        codigo: String,
        semestre: Int = 1,
        creditos: Int = 3,
        nota: Float = 0f,
        notaEspecial: String? = null,
        area: String = "Fundamentación Disciplinar e Interdisciplinar"
    ) = Asignatura(
        codigo = codigo,
        nombre = "Materia $codigo",
        semestre = semestre,
        creditos = creditos,
        nota = nota,
        notaEspecial = notaEspecial,
        lineaProfesional = "Ninguna",
        componente = "Básica",
        area = area
    )

    @Test
    fun promedioPonderado4Con3CreditosY5Con2CreditosEs4Coma4() {
        val materias = listOf(
            asignatura("A", creditos = 3, nota = 4.0f),
            asignatura("B", creditos = 2, nota = 5.0f)
        )
        assertEquals(4.4f, calcularPromedioPonderado(materias), 0.0001f)
    }

    @Test
    fun marcasEspecialesNoAlteranElPromedioYCeroCreditosRetornaCero() {
        val materias = listOf(
            asignatura("A", creditos = 3, nota = 4.0f),
            asignatura("B", creditos = 2, nota = 5.0f),
            asignatura("C", creditos = 4, nota = 0f, notaEspecial = "C.U"),
            asignatura("D", semestre = 2, creditos = 3, nota = 0f, notaEspecial = "E.X")
        )
        assertEquals(4.4f, calcularPromedioPonderado(materias), 0.0001f)
        assertEquals(0f, calcularPromedioPonderado(emptyList()), 0f)
        assertEquals(0f, calcularPromedioPonderado(listOf(asignatura("Z", creditos = 0, nota = 5.0f))), 0f)
    }

    @Test
    fun resumenAvanceCoincideConProgramaMYNoConfundeCreditosConGrado() {
        val estudiante = Estudiante(
            asignaturas = listOf(asignatura("FDI1", creditos = 10, nota = 4.2f))
        )
        val programa = ProgramaM(estudiante = estudiante)
        val resumen = programa.resumenAvance()
        assertEquals(programa.creditosQueSirvenParaCarrera(), resumen.creditosAprobados)
        assertEquals(programa.creditosFaltantesCarrera(), resumen.creditosFaltantes)
        assertEquals(programa.avanceCarrera(), resumen.porcentajeCarrera, 0.0001f)
        assertEquals(programa.promedioGeneral(), resumen.promedioGeneral, 0.0001f)
        assertEquals(programa.avanceAreas(), resumen.avancePorArea)
        assertFalse(resumen.cumpleGrado)
    }
}
