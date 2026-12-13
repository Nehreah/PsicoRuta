package com.renea.psicologiauv.gui

import com.renea.psicologiauv.model.Asignatura
import com.renea.psicologiauv.model.Estudiante
import com.renea.psicologiauv.model.ProgramaM
import org.junit.Assert.*
import org.junit.Test

class MateriasPracticasGuiTest {
    private fun materia(codigo: String, componente: String, linea: String = "No", nota: Float = 4f) =
        Asignatura("Materia $codigo", codigo, 8, 3, linea, componente, "FPCA", nota)
    private fun programa(vararg materias: Asignatura) = ProgramaM(estudiante = Estudiante(asignaturas = materias.toList()))

    @Test fun profesionalUnoAusenteNoDesplazaOtrasElectivas() {
        val p = programa(materia("REAL2", "Electiva profesional"), materia("REAL3", "Electiva profesional"))
        assertEquals(listOf(null, null, null, "REAL2", "REAL3", null), materiasElectivasPracticas(p).map { it?.codigo })
        assertEquals(p.estadosElectivasPensum(), materiasElectivasPracticas(p).map { it?.aprobo() == true })
    }
    @Test fun profesionalUnoFueraDeOrdenConservaSuPosicion() {
        val p = programa(materia("REAL2", "Electiva profesional"), materia("402197M", "Electiva profesional", nota = 0f), materia("C1", "Electiva complementaria"))
        assertEquals(listOf("C1", null, "402197M", "REAL2", null, null), materiasElectivasPracticas(p).map { it?.codigo })
        assertEquals(p.estadosElectivasPensum(), materiasElectivasPracticas(p).map { it?.aprobo() == true })
    }
    @Test fun profesionalizacionCoincideConElModeloAcademico() {
        val profesional = materia("P1", "Asignatura profesional", "Social")
        val pendiente = materia("P2", "Asignatura profesional", "Educativa", 0f)
        val p = programa(profesional, pendiente, materia("B1", "Básica"))
        assertEquals(listOf(profesional, pendiente), materiasProfesionalizacionGui(p))
        assertEquals(p.creditosDeProfesionalizacion(), materiasProfesionalizacionGui(p).filter { it.aprobo() }.sumOf { it.creditos })
    }
}
