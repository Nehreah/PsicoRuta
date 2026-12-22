package com.renea.psicologiauv

import com.renea.psicologiauv.aplicacion.AgendaLocal
import com.renea.psicologiauv.aplicacion.AlmacenTareas
import com.renea.psicologiauv.aplicacion.EstadoTareas
import com.renea.psicologiauv.gui.agenda.AgendaViewModel
import com.renea.psicologiauv.model.Tarea
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class AgendaViewModelTest {

    @Test
    fun doblePulsacionEnGuardarSoloEjecutaUnaEscrituraYEmiteUnCierre() = runBlocking {
        val almacen = AlmacenLento()
        val agenda = AgendaLocal(almacen)
        agenda.cargar()

        val vm = AgendaViewModel(agenda, scope = this)
        val tarea = Tarea("t1", "402101M", "Psico", "Lectura", "", "2026-10-22", "", "")

        vm.guardar(tarea, null)
        assertTrue(vm.estadoEditor.value.guardando)
        vm.guardar(tarea, null)

        kotlinx.coroutines.withTimeout(2000) {
            while (vm.estadoEditor.value.guardando) kotlinx.coroutines.delay(10)
        }

        assertEquals(1, almacen.escrituras)
        assertFalse(vm.estadoEditor.value.guardando)
        assertTrue(vm.estadoEditor.value.cerrarPendiente)
        vm.consumirCierre()
        assertFalse(vm.estadoEditor.value.cerrarPendiente)
    }

    @Test
    fun falloAlGuardarConservaListaConfirmadaYMuestraErrorParaReintentar() = runBlocking {
        val almacen = AlmacenLento().apply { fallar = true }
        val agenda = AgendaLocal(almacen)
        agenda.cargar()

        val vm = AgendaViewModel(agenda, scope = this)
        val tarea = Tarea("t1", "402101M", "Psico", "Lectura", "", "2026-10-22", "", "")

        vm.guardar(tarea, null)
        kotlinx.coroutines.withTimeout(2000) {
            while (vm.estadoEditor.value.guardando) kotlinx.coroutines.delay(10)
        }

        assertFalse(vm.estadoEditor.value.guardando)
        assertFalse(vm.estadoEditor.value.cerrarPendiente)
        assertNotNull(vm.estadoEditor.value.error)
        assertTrue((vm.estadoTareas.value as EstadoTareas.Disponible).tareas.isEmpty())

        almacen.fallar = false
        vm.guardar(tarea, null)
        kotlinx.coroutines.withTimeout(2000) {
            while (vm.estadoEditor.value.guardando) kotlinx.coroutines.delay(10)
        }

        assertNull(vm.estadoEditor.value.error)
        assertTrue(vm.estadoEditor.value.cerrarPendiente)
        assertEquals(listOf(tarea), (vm.estadoTareas.value as EstadoTareas.Disponible).tareas)
    }

    private class AlmacenLento : AlmacenTareas {
        var fallar = false
        var escrituras = 0
        private var lista = emptyList<Tarea>()

        override fun leer(): List<Tarea> = lista

        override fun guardar(tareas: List<Tarea>) {
            if (fallar) throw IOException("Error simulado")
            escrituras++
            lista = tareas
        }
    }
}
