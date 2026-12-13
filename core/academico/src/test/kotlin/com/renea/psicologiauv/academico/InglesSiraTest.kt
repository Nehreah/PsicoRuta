package com.renea.psicologiauv.academico

import com.renea.psicologiauv.academico.sira.*
import com.renea.psicologiauv.model.*
import org.junit.Assert.*
import org.junit.Test

class InglesSiraTest {
    private fun perfil() = Estudiante(asignaturas = listOf(ReglaIngles.vacio(1), ReglaIngles.vacio(2),
        Asignatura("Materia", "402010M", 4, 3, "No", "Básica", "Formación profesional")))
    private fun importar(texto: String, original: Estudiante = perfil()): Estudiante =
        requireNotNull(prepararImportacionSira(texto, ProgramaM(estudiante = original), emptyList(), emptyList()))
            .also { assertTrue(it.sinCoincidencia.isEmpty()) }.aplicar(emptyMap(), emptyMap())
    @Test fun catalogoReconoceDosCodigosPorNivel() {
        assertEquals(8, ReglaIngles.catalogoBase.size)
        assertEquals(listOf(2, 2, 2, 2), ReglaIngles.catalogoBase.groupBy { it.nivel }.values.map { it.size })
    }
    @Test fun importaNombreCodigoCreditosYExencion() {
        val resultado = importar("PERIODO: MARZO/2026\n204025C 01 01 INGLÉS CON FINES GENERALES Y ACADÉMICOS I 00 N AB 2 4.2\n204357M 01 01 INGLÉS CON FINES GENERALES Y ACADÉMICOS II 00 N AB 3 E.X")
        val i = resultado.asignaturas.first { it.nivelIdiomaReal() == 1 }
        val ii = resultado.asignaturas.first { it.nivelIdiomaReal() == 2 }
        assertEquals("Inglés Con Fines Generales Y Académicos I", i.nombre)
        assertEquals("204025C", i.codigo)
        assertEquals(2, i.creditos)
        assertEquals(0, ii.creditos)
        assertTrue(ProgramaM(estudiante = resultado).requisitoInglesCumplido())
    }
    @Test fun nivelesExtraNoReemplazanLosObligatorios() {
        val resultado = importar("PERIODO: MARZO/2026\n204027C 01 01 INGLÉS III 00 N AB 2 4.5\n204368M 01 01 INGLÉS IV 00 N AB 3 4.1")
        assertEquals(4, resultado.asignaturas.count { it.esIdioma() })
        assertEquals(false, ProgramaM(estudiante = resultado).requisitoInglesCumplido())
        assertEquals("", resultado.asignaturas.first { it.nivelIdiomaReal() == 1 }.codigo)
    }
    @Test fun semestreDoceSeConserva() {
        val texto = (1..12).joinToString("\n") { "PERIODO: $it/2026" } + "\n402010M MATERIA GR 01 3 4.5"
        val resultado = importar(texto)
        assertEquals(12, resultado.asignaturas.first { it.codigo == "402010M" }.semestre)
        assertEquals((1..12).toList(), ProgramaM(estudiante = resultado).semestresDelPlan())
    }
    @Test fun perfilVacioTieneDiezSemestresYGuion() {
        assertEquals((1..10).toList(), ProgramaM(estudiante = perfil()).semestresDelPlan())
        assertEquals("-", ReglaIngles.vacio(1).textoSemestre())
        assertEquals("-", ReglaIngles.vacio(1).copy(semestre = 99).textoSemestre())
    }
    @Test fun migracionConservaNotaYElimina99() {
        val viejo = ReglaIngles.vacio(1).copy(nivelIdioma = null, codigo = "204355M", semestre = 99, creditos = 2, nota = 4.1f)
        val nuevo = ReglaIngles.normalizar(Estudiante(asignaturas = listOf(viejo))).asignaturas.single()
        assertEquals(-1, nuevo.semestre)
        assertEquals(4.1f, nuevo.nota)
        assertEquals("204355M", nuevo.codigo)
    }
}
