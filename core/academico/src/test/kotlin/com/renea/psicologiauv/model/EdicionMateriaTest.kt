package com.renea.psicologiauv.model

import org.junit.Assert.*
import org.junit.Test

class EdicionMateriaTest {
    @Test
    fun eliminaSoloElComplementoSeleccionadoConCodigoDuplicado() {
        val obligatoria = Asignatura("Materia del plan", "402000M", 1, 3, "No", "Básica", "FDI")
        val complemento = obligatoria.copy(nombre = "Actividad", complementaria = true)
        val estudiante = Estudiante(asignaturas = listOf(obligatoria, complemento))
        assertEquals(listOf(obligatoria), estudiante.eliminarComplemento(complemento).asignaturas)
    }

    @Test
    fun exencionConservaElSemestreEstructuralYAplicaLaReglaDeCreditos() {
        val idioma = Asignatura("Idiomas I", "204355M", 99, 3, "No", "Idioma", "FDI")
        val estudiante = Estudiante(asignaturas = listOf(idioma))
        val edicion = EdicionMateria(idioma.nombre, idioma.codigo, 99, 3, NotaImportada.Especial("E.X"))
        val editada = estudiante.editarMateria(idioma, edicion).asignaturas.single()
        assertEquals(99, editada.semestre)
        assertEquals(0, editada.creditos)
        assertTrue(editada.aprobo())
        assertEquals(3, idioma.creditos)
    }

    @Test(expected = IllegalArgumentException::class)
    fun editarNoPermiteReutilizarElCodigoDeOtraAsignatura() {
        val basica = Asignatura("Básica", "402000M", 1, 3, "No", "Básica", "FDI")
        val electiva = basica.copy(codigo = "3", componente = "Electiva profesional")
        val estudiante = Estudiante(asignaturas = listOf(basica, electiva))
        estudiante.editarMateria(electiva, EdicionMateria(electiva.nombre, "402000m", 1, 3, NotaImportada.Numerica(0f)))
    }
}
