package com.renea.psicologiauv.academico

import com.renea.psicologiauv.academico.sira.*
import com.renea.psicologiauv.model.*
import org.junit.Assert.*
import org.junit.Test

class ConstitucionSiraTest {
    private fun perfil() = Estudiante(asignaturas = listOf(
        Asignatura("Constitución Política", "403063M", 3, 3, "No", "Obligatoria de ley", "Fundamentación Disciplinar e Interdisciplinar"),
        Asignatura("I. Electiva complementaria", "1", 2, 3, "No", "Electiva complementaria", "Fundamentación Disciplinar e Interdisciplinar"),
        Asignatura("II. Electiva complementaria", "2", 4, 3, "No", "Electiva complementaria", "Fundamentación Disciplinar e Interdisciplinar")))
    private val alias = AsignaturaConstitucionCatalogo("Constitución Política", "403999M")
    private fun preparar(filas: String, e: Estudiante = perfil(), catalogo: List<AsignaturaConstitucionCatalogo> = ReglaConstitucion.catalogoBase) =
        requireNotNull(prepararImportacionSira("PERIODO: MARZO/2026\n$filas", ProgramaM(estudiante = e), emptyList(), emptyList(), catalogoConstitucion = catalogo))
    private fun aplicar(p: PropuestaSira) = p.aplicar(emptyMap(), emptyMap())
    @Test fun codigoOriginalActualizaObligatoria() {
        val p = preparar("403063M 01 01 CONSTITUCIÓN POLÍTICA 00 N AB 3 4.6")
        assertTrue(p.sinCoincidencia.isEmpty())
        val m = aplicar(p).asignaturas.single { it.componente == "Obligatoria de ley" }
        assertEquals("403063M", m.codigo); assertEquals(4.6f, m.nota); assertEquals(1, m.semestre)
    }
    @Test fun aliasJsonReemplazaSinDuplicar() {
        val p = preparar("403999M 01 01 CONSTITUCIÓN POLÍTICA 00 N AB 2 4.5", catalogo = listOf(alias))
        val e = aplicar(p)
        val m = e.asignaturas.single { it.componente == "Obligatoria de ley" }
        assertEquals("403999M", m.codigo); assertEquals(2, m.creditos); assertEquals(4.5f, m.nota)
        assertTrue(p.sinCoincidencia.isEmpty()); assertTrue(e.asignaturas.none { it.codigo == "403063M" })
        assertEquals(1, aplicar(preparar("403999M 01 01 CONSTITUCIÓN POLÍTICA 00 N AB 2 4.5", e, listOf(alias))).asignaturas.count { it.codigo == "403999M" })
    }
    @Test fun tituloDesconocidoNoOcupaElectivaNiCumpleObligatoria() {
        val p = preparar("403111M 01 01 SEMINARIO DE CONSTITUCION POLITICA COLOMBIANA 00 N AB 2 4.7\n990999M 01 01 TEATRO 00 N AB 2 4.4")
        assertEquals(listOf("990999M"), p.sinCoincidencia.map { it.codigo })
        val e = aplicar(p)
        val m = e.asignaturas.single { it.codigo == "403111M" }
        assertEquals("Extracurricular", m.componente); assertEquals(2, m.creditos); assertEquals(4.7f, m.nota)
        assertTrue(e.asignaturas.single { it.codigo == "403063M" }.sinNota())
        assertEquals(0, ProgramaM(estudiante = e).creditoselectivasComplementarias())
    }
    @Test fun tituloConTildesEspaciosYMayusculas() {
        assertTrue(ReglaConstitucion.esNombre("Seminario de CONSTitución   política colombiana"))
        assertTrue(ReglaConstitucion.esNombre("CONSTITUCION POLITICA"))
        assertTrue(!ReglaConstitucion.esNombre("Economía Política"))
    }
    @Test fun recuperaElectivaPreviaConSuNota() {
        val base = perfil()
        val anterior = base.copy(asignaturas = base.asignaturas.map { if (it.codigo == "1") it.copy(codigo = "403111M", nombre = "Constitución Política Colombiana", nota = 4.1f, creditos = 2) else it })
        assertEquals(0, ProgramaM(estudiante = anterior).creditoselectivasComplementarias())
        val e = aplicar(preparar("990999M 01 01 TEATRO 00 N AB 2 4.4", anterior))
        assertEquals(listOf("1", "2"), ProgramaM(estudiante = e).electivasComplementarias().map { it.codigo })
        assertEquals(4.1f, e.asignaturas.single { it.codigo == "403111M" }.nota)
    }
    @Test fun noSePuedeAsignarPorNombreNiRenombrandoEnRevision() {
        assertTrue(runCatching { perfil().asignarElectivaComplementaria(0, "403111M", "Constitución Política", NotaImportada.Numerica(4f)) }.isFailure)
        val p = preparar("990999M 01 01 TEATRO 00 N AB 2 4.4")
        assertTrue(runCatching { p.aplicar(mapOf("990999M" to DecisionComplementaria("Constitución Política", 0)), emptyMap()) }.isFailure)
        val e = perfil(); val m = e.asignaturas.single { it.codigo == "1" }
        assertTrue(runCatching { e.editarMateria(m, EdicionMateria("Constitucion Politica", "403111M", 2, 3, NotaImportada.Numerica(4f))) }.isFailure)
    }
    @Test fun dosEquivalenciasConservanUnaPlazaAprobada() {
        val e = aplicar(preparar("403063M 01 01 CONSTITUCIÓN POLÍTICA 00 N AB 3 4.2\n403999M 01 01 CONSTITUCIÓN POLÍTICA 00 N AB 2 2.0", catalogo = listOf(alias)))
        assertEquals("403063M", e.asignaturas.single { it.componente == "Obligatoria de ley" }.codigo)
        assertTrue(e.asignaturas.none { it.codigo == "403999M" })
    }
    @Test fun cursoDesconocidoEnCursoYReprobadoSeConserva() {
        val e = aplicar(preparar("403111M 01 01 CONSTITUCIÓN POLÍTICA COLOMBIANA 00 N AB 2 1.5\n403222M 02 01 CONSTITUCIÓN POLÍTICA COMPARADA 00 N AB 3"))
        assertEquals(1.5f, e.asignaturas.single { it.codigo == "403111M" }.nota)
        val actual = e.asignaturas.single { it.codigo == "403222M" }
        assertEquals("02", actual.grupo); assertEquals(3, actual.creditos)
    }
}
