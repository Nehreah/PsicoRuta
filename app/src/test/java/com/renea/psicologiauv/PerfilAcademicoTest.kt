package com.renea.psicologiauv

import com.renea.psicologiauv.aplicacion.AlmacenPerfil
import com.renea.psicologiauv.aplicacion.PerfilAcademico
import com.renea.psicologiauv.model.Estudiante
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
