package com.renea.psicologiauv

import com.renea.psicologiauv.aplicacion.AgendaLocal
import com.renea.psicologiauv.aplicacion.AlmacenTareas
import com.renea.psicologiauv.aplicacion.EstadoTareas
import com.renea.psicologiauv.data.RepositorioHorarios
import com.renea.psicologiauv.model.Tarea
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Fase3IntegridadTest {

    @Test
    fun catalogoClasificaPendientesSinHoraYDescartaRangosInvalidos() {
        val json = """
            [
              {"Código":"402101M","Asignatura":"Válida","Grupo":"01","Día":"Lunes","Hora":"7-9","Espacio":"E23"},
              {"Código":"990001C","Asignatura":"Pendiente","Grupo":"19","Día":"—","Hora":"—","Espacio":""},
              {"Código":"402102M","Asignatura":"Invertida","Grupo":"01","Día":"Martes","Hora":"10-7","Espacio":""},
              {"Código":"402103M","Asignatura":"Triple","Grupo":"01","Día":"Miércoles","Hora":"7-9-11","Espacio":""}
            ]
        """.trimIndent()
        val resultado = RepositorioHorarios.interpretarCatalogo(json)
        assertTrue(resultado.legible)
        assertEquals(1, resultado.sesiones.size)
        assertEquals("402101M", resultado.sesiones.single().codigo)
        assertEquals(1, resultado.pendientes.size)
        assertEquals("990001C", resultado.pendientes.single().codigo)
        assertEquals(2, resultado.invalidos)
    }

    @Test
    fun eliminarTareaInexistenteFallaEnLugarDeAnunciarExito() = runBlocking {
        val t1 = Tarea("1", "402101M", "Psico", "Ensayo", "", "2026-10-10", "", "")
        val almacen = AlmacenTareasMemoria(mutableMapOf(0 to listOf(t1)))
        val agenda = AgendaLocal(almacen)
        agenda.cargar()

        val fallo = runCatching { agenda.eliminar(t1.copy(nombre = "Modificada")) }
        assertTrue(fallo.isFailure)
        assertEquals(1, (agenda.estado.value as EstadoTareas.Disponible).tareas.size)
    }

    @Test
    fun agendaAislaPerfilesYPermiteVincularHeredadasExplicitamente() = runBlocking {
        val heredada = Tarea("h1", "402101M", "Psico", "Heredada", "", "2026-10-10", "", "")
        val almacen = AlmacenTareasMemoria(mutableMapOf(0 to listOf(heredada)))
        val agenda = AgendaLocal(almacen)
        agenda.cargar()

        agenda.cambiarPerfil(2026123)
        assertTrue((agenda.estado.value as EstadoTareas.Disponible).tareas.isEmpty())
        assertTrue(agenda.tieneAgendaHeredada())

        agenda.vincularAgendaHeredada()
        assertEquals(listOf(heredada), (agenda.estado.value as EstadoTareas.Disponible).tareas)
    }

    private class AlmacenTareasMemoria(
        private val porPerfil: MutableMap<Int, List<Tarea>>
    ) : AlmacenTareas {
        private var codigoActual = 0
        override fun leer(): List<Tarea> = porPerfil[codigoActual].orEmpty()
        override fun guardar(tareas: List<Tarea>) {
            porPerfil[codigoActual] = tareas
        }
        override fun cambiarPerfil(codigoEstudiante: Int) {
            codigoActual = codigoEstudiante
        }
        override fun tieneAgendaHeredada(): Boolean =
            codigoActual > 0 && codigoActual !in porPerfil && !porPerfil[0].isNullOrEmpty()
        override fun vincularAgendaHeredada(): List<Tarea> {
            val heredadas = porPerfil[0].orEmpty()
            porPerfil[codigoActual] = heredadas
            return heredadas
        }
    }
}
