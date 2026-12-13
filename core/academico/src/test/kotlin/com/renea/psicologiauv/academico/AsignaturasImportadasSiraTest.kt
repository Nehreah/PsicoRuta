package com.renea.psicologiauv.academico

import com.renea.psicologiauv.academico.sira.AnalizadorNotas
import com.renea.psicologiauv.academico.sira.DecisionComplementaria
import com.renea.psicologiauv.academico.sira.prepararImportacionSira
import com.renea.psicologiauv.model.*
import org.junit.Assert.*
import org.junit.Test

class AsignaturasImportadasSiraTest {
    @Test fun normalizaNombreYLeeCreditosDeColumna() {
        val texto = "PERIODO: AGOSTO/2026\n509888M 01 01 PSICOLOGÍA DEL NIÑO II 00 N AB 4 4.5"
        val item = AnalizadorNotas.extraerNoSincronizadas(texto, emptyList()).single()
        assertEquals("Psicología Del Niño II", item.nombre)
        assertEquals(4, item.creditos)
        assertTrue(item.creditosConfirmados)
    }
    @Test fun materiaEnCursoConCeroCreditos() {
        val texto = "PERIODO: AGOSTO/2026\n509888M 01 01 ACTIVIDAD ACADÉMICA 00 N AB 0"
        val item = AnalizadorNotas.extraerNoSincronizadas(texto, emptyList()).single()
        assertEquals("Actividad Académica", item.nombre)
        assertEquals(0, item.creditos)
        assertTrue(item.creditosConfirmados)
        assertNull(item.nota)
    }
    @Test fun nombreConGuionYVariacionDeMayusculas() {
        val item = AnalizadorNotas.extraerNoSincronizadas("509888M 01 01 tEORÍA SOCIO-CULTURAL 00 N AB 1 A.P", emptyList()).single()
        assertEquals("Teoría Socio-Cultural", item.nombre)
        assertEquals(1, item.creditos)
    }
    @Test fun creditosAusentesSonProvisionales() {
        val item = AnalizadorNotas.extraerNoSincronizadas("509888M MATERIA ADICIONAL 4.5", emptyList()).single()
        assertEquals("Materia Adicional", item.nombre)
        assertEquals(3, item.creditos)
        assertEquals(false, item.creditosConfirmados)
    }
    @Test fun grupoNoEsCredito() {
        val item = AnalizadorNotas.extraerNoSincronizadas("PERIODO: AGOSTO/2026\n509888M MATERIA ADICIONAL GR 2", emptyList()).single()
        assertEquals(false, item.creditosConfirmados)
        assertEquals("Materia Adicional", item.nombre)
    }
    @Test fun noTomaCreditosDeSiguienteFila() {
        val items = AnalizadorNotas.extraerNoSincronizadas("509888M MATERIA ADICIONAL 4.5\n509889M 01 01 OTRA MATERIA 00 N AB 2 4.0", emptyList())
        assertEquals(false, items[0].creditosConfirmados)
        assertEquals(2, items[1].creditos)
    }
    @Test fun conservaNombreYCreditosAlConfirmar() {
        val estudiante = Estudiante(asignaturas = listOf(Asignatura("Electiva", "1", 1, 3, "No", "Electiva complementaria", "Formación profesional")))
        val texto = "PERIODO: AGOSTO/2026\n509888M MATERIA ADICIONAL GR 02 4 5.0\n509889M OTRA MATERIA GR 03 2 4.0"
        val propuesta = requireNotNull(prepararImportacionSira(texto, ProgramaM(estudiante = estudiante), emptyList(), emptyList()))
        val resultado = propuesta.aplicar(mapOf("509888M" to DecisionComplementaria("Materia Adicional", 0)), emptyMap())
        assertEquals("Materia Adicional", resultado.asignaturas.first { it.codigo == "509888M" }.nombre)
        assertEquals(4, resultado.asignaturas.first { it.codigo == "509888M" }.creditos)
        assertEquals("Otra Materia", resultado.asignaturas.first { it.codigo == "509889M" }.nombre)
        assertEquals(2, resultado.asignaturas.first { it.codigo == "509889M" }.creditos)
    }
}
