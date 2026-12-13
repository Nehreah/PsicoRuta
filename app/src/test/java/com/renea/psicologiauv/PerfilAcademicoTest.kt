package com.renea.psicologiauv

import com.renea.psicologiauv.academico.sira.prepararImportacionSira
import com.renea.psicologiauv.aplicacion.AlmacenPerfil
import com.renea.psicologiauv.aplicacion.PerfilAcademico
import com.renea.psicologiauv.model.Estudiante
import com.renea.psicologiauv.model.Asignatura
import com.renea.psicologiauv.model.AsignaturaHorario
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException

class PerfilAcademicoTest {
    @Test
    fun unFalloDeEscrituraMantieneElPerfilConfirmadoYPermiteReintentar() = runBlocking {
        val almacen = Almacen(Estudiante(nombre = "Perfil anterior", asignaturas = emptyList()))
        val perfil = PerfilAcademico(almacen) { _, _ -> emptyList() }
        perfil.cargar()
        val previo = perfil.disponible()
        almacen.fallar = true
        val fallo = runCatching {
            perfil.editar { it.copy(nombre = "Nombre nuevo", codigo = 123, linea = "Social") }
        }
        assertTrue(fallo.exceptionOrNull() is IOException)
        assertSame(previo, perfil.disponible())
        assertEquals("Perfil anterior", almacen.actual.nombre)

        almacen.fallar = false
        perfil.editar { it.copy(nombre = "Nombre nuevo", codigo = 123, linea = "Social") }
        assertEquals(1, almacen.escrituras)
        assertEquals(almacen.actual, perfil.disponible()?.estudiante)
    }

    @Test
    fun cambiosSimultaneosSeAplicanAlUltimoPerfilConfirmado() = runBlocking {
        val almacen = Almacen(Estudiante(asignaturas = emptyList()))
        val perfil = PerfilAcademico(almacen) { _, _ -> emptyList() }
        perfil.cargar()
        val nombre = async { perfil.editar { it.cambiarNombre("Nombre nuevo") } }
        val linea = async { perfil.editar { it.cambiarLinea("Educativa") } }
        nombre.await()
        linea.await()
        assertEquals("Nombre nuevo", almacen.actual.nombre)
        assertEquals("Educativa", almacen.actual.linea)
        assertEquals(2, almacen.escrituras)
    }

    @Test
    fun importaIdentidadYHorarioEnUnaSolaEscritura() = runBlocking {
        val materia = Asignatura("Materia", "402010M", 1, 3, "No", "Básica", "Formación profesional")
        val clase = AsignaturaHorario("402010M", "Materia", "03", "LUN", "8-10", 8, 10, "101")
        val almacen = Almacen(Estudiante(nombre = "Nombre anterior", codigo = 1111111, asignaturas = listOf(materia)))
        val perfil = PerfilAcademico(almacen) { estudiante, _ ->
            if (estudiante.matriculaSira?.get("402010M") == "03") listOf(clase) else emptyList()
        }
        perfil.cargar()
        val previo = requireNotNull(perfil.disponible())
        val pdf = "Nombre: ANA MARÍA LÓPEZ\nCódigo: 2345678\nPERIODO: AGOSTO/2026\n402010M MATERIA GR 03 3"
        val propuesta = requireNotNull(prepararImportacionSira(pdf, previo.programa, emptyList(), emptyList()))
        almacen.fallar = true
        assertTrue(runCatching { perfil.aplicarSira(propuesta, emptyMap(), emptyMap()) }.exceptionOrNull() is IOException)
        assertSame(previo, perfil.disponible())
        assertEquals("Nombre anterior", almacen.actual.nombre)
        almacen.fallar = false
        val resumen = perfil.aplicarSira(propuesta, emptyMap(), emptyMap())
        assertTrue(resumen.nombreActualizado && resumen.codigoActualizado)
        assertEquals(1, almacen.escrituras)
        assertEquals("Ana María López", almacen.actual.nombre)
        assertEquals(2345678, almacen.actual.codigo)
        assertEquals(listOf(clase), almacen.actual.horario)
        assertEquals(almacen.actual, perfil.disponible()?.estudiante)
        perfil.cargar()
        assertEquals(almacen.actual, perfil.disponible()?.estudiante)
    }

    private class Almacen(var actual: Estudiante) : AlmacenPerfil {
        var fallar = false
        var escrituras = 0
        override fun leer(): Estudiante = actual
        override fun plantilla() = Estudiante(asignaturas = emptyList())
        override fun guardar(estudiante: Estudiante) {
            if (fallar) throw IOException("Fallo de escritura simulado")
            actual = estudiante
            escrituras++
        }
    }
}
