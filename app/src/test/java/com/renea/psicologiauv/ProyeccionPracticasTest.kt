package com.renea.psicologiauv

import com.renea.psicologiauv.data.proyectarPracticas
import com.renea.psicologiauv.model.Estudiante
import com.renea.psicologiauv.model.ProgramaM
import org.junit.Assert.*
import org.junit.Test

class ProyeccionPracticasTest {
    private val base = jsonDePrueba.decodeFromString(Estudiante.serializer(), leerAssetDeDatos("estudiante.json"))
    private fun perfil(vararg cursos: String) = base.copy(linea = "Social",
        matriculaSira = cursos.associateWith { "01" },
        asignaturas = base.asignaturas.map {
            it.cambiarNota(if (it.codigo in cursos || it.codigo in listOf("402222M", "402224M")) 0f else 4f)
        })
    private fun estado(e: Estudiante) = proyectarPracticas(ProgramaM(estudiante = e)).titulo

    @Test fun cumpleHoy() = assertEquals("Apto para prácticas: Sí", estado(perfil()))
    @Test fun simulaSoloMatriculadas() {
        val e = perfil("402204M", "402214M")
        assertEquals("Candidato si aprueba el semestre", estado(e))
        assertTrue(e.asignaturas.first { it.codigo == "402204M" }.sinNota())
        assertEquals("Apto para prácticas: No", estado(e.copy(matriculaSira = mapOf("402214M" to "01"))))
        assertEquals("Apto para prácticas: No", estado(e.copy(matriculaSira = emptyMap())))
        assertEquals("Apto para prácticas: No", estado(e.copy(linea = "Ninguna")))
    }
    @Test fun rematriculaConNotaAnterior() {
        val e = perfil("402204M")
        val repeticion = e.copy(asignaturas = e.asignaturas.map {
            if (it.codigo == "402204M") it.cambiarNota(2f) else it
        })
        assertEquals("Candidato si aprueba el semestre", estado(repeticion))
        assertEquals(2f, repeticion.asignaturas.first { it.codigo == "402204M" }.nota, 0f)
        assertEquals("Apto para prácticas: No", estado(repeticion.copy(matriculaSira = emptyMap())))
    }
    @Test fun practicasFinalizadas() {
        val e = perfil().copy(asignaturas = base.asignaturas.map { it.cambiarNota(4f) })
        assertEquals("Prácticas aprobadas", estado(e))
    }
    @Test fun prioridadMatricula() {
        for (codigo in listOf("402222M", "402224M")) {
            assertEquals("En prácticas", estado(perfil(codigo)))
            assertEquals("En prácticas", estado(perfil(codigo, "402204M")))
        }
        assertEquals("Candidato si aprueba el semestre", estado(perfil("402221M")))
    }
}
