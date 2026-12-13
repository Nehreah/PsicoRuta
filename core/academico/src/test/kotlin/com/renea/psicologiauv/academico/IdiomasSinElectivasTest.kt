package com.renea.psicologiauv.academico

import com.renea.psicologiauv.academico.sira.*
import com.renea.psicologiauv.model.*
import org.junit.Assert.*
import org.junit.Test

class IdiomasSinElectivasTest {
    private fun perfil() = Estudiante(asignaturas = listOf(ReglaIngles.vacio(1), ReglaIngles.vacio(2),
        Asignatura("I. Electiva complementaria", "1", 2, 3, "No", "Electiva complementaria", "Fundamentación Disciplinar e Interdisciplinar"),
        Asignatura("II. Electiva complementaria", "2", 4, 3, "No", "Electiva complementaria", "Fundamentación Disciplinar e Interdisciplinar")))
    private fun preparar(texto: String, perfil: Estudiante = perfil(), catalogo: List<AsignaturaInglesCatalogo> = ReglaIngles.catalogoBase) =
        requireNotNull(prepararImportacionSira("PERIODO: MARZO/2026\n$texto", ProgramaM(estudiante = perfil), emptyList(), emptyList(), catalogo))

    @Test fun inglesConCodigoNuevoSeSincronizaPorNivel() {
        val p = preparar("204999M 01 01 INGLÉS GENERAL II 00 N AB 4 4.5")
        assertTrue(p.sinCoincidencia.isEmpty())
        val m = p.aplicar(emptyMap(), emptyMap()).asignaturas.first { it.nivelIdiomaReal() == 2 }
        assertEquals("204999M", m.codigo)
        assertEquals("Inglés General II", m.nombre)
        assertEquals(4, m.creditos)
        assertEquals(4.5f, m.nota)
    }
    @Test fun otrosIdiomasNoOcupanElectivasNiApruebanIngles() {
        val p = preparar("205111M 01 01 FRANCÉS I 00 N AB 2 4.0\n205222M 02 01 ALEMÁN II 00 N AB 3\n205333M 01 01 ITALIANO I 00 N AB 2 2.0\n205444M 01 01 INGLÉS CONVERSACIONAL 00 N AB 1 4.3\n990999M 01 01 TEATRO 00 N AB 2 4.4")
        assertEquals(listOf("990999M"), p.sinCoincidencia.map { it.codigo })
        val e = p.aplicar(emptyMap(), emptyMap())
        val extras = e.asignaturas.filter { it.esIdioma() && it.nivelIdiomaReal() == null }
        assertEquals(setOf("205111M", "205222M", "205333M", "205444M"), extras.map { it.codigo }.toSet())
        assertEquals(2.0f, extras.first { it.codigo == "205333M" }.nota)
        assertEquals("02", extras.first { it.codigo == "205222M" }.grupo)
        assertEquals(listOf("1", "2"), ProgramaM(estudiante = e).electivasComplementarias().map { it.codigo })
        assertEquals(false, ProgramaM(estudiante = e).requisitoInglesCumplido())
        val repetido = preparar("205111M 01 01 FRANCÉS I 00 N AB 2 4.0", e).aplicar(emptyMap(), emptyMap())
        assertEquals(1, repetido.asignaturas.count { it.codigo == "205111M" })
    }
    @Test fun catalogoBaseInclusoSiJsonIncompletoYCodigoMinusculo() {
        val p = preparar("204025c 01 01 INGLÉS I 00 N AB 2 4.2", catalogo = emptyList())
        assertTrue(p.sinCoincidencia.isEmpty())
        assertEquals("204025C", p.previsto.asignaturas.first { it.nivelIdiomaReal() == 1 }.codigo)
    }
    @Test fun recuperaElectivaAntesOcupadaPorIdioma() {
        val original = perfil().asignarElectivaComplementaria(0, "205111M", "Francés I", NotaImportada.Numerica(4.2f), 2)
        val p = preparar("205111M 01 01 FRANCÉS I 00 N AB 2 4.2", original)
        assertTrue(p.sinCoincidencia.isEmpty())
        assertEquals(listOf("1", "2"), ProgramaM(estudiante = p.previsto).electivasComplementarias().map { it.codigo })
        assertTrue(p.previsto.asignaturas.single { it.codigo == "205111M" }.esIdioma())
    }
    @Test fun materiasSobreLenguajeNoSonCursosDeIdioma() {
        val p = preparar("205111M 01 01 PSICOLOGÍA DEL LENGUAJE 00 N AB 3 4.2\n205222M 01 01 DIDÁCTICA DEL INGLÉS 00 N AB 3 4.1")
        assertEquals(setOf("205111M", "205222M"), p.sinCoincidencia.map { it.codigo }.toSet())
    }
}
