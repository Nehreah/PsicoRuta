package com.renea.psicologiauv.aplicacion

import android.util.Log
import com.renea.psicologiauv.model.Tarea
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal interface AlmacenTareas {
    fun leer(): List<Tarea>
    fun guardar(tareas: List<Tarea>)
    fun cambiarPerfil(codigoEstudiante: Int) {}
    fun tieneAgendaHeredada(): Boolean = false
    fun vincularAgendaHeredada(): List<Tarea> = leer()
}

internal sealed interface EstadoTareas {
    data object Cargando : EstadoTareas
    data object NoDisponible : EstadoTareas
    data class Disponible(val tareas: List<Tarea>) : EstadoTareas
}

internal class AgendaLocal(private val almacen: AlmacenTareas) {
    private val cambios = Mutex()
    private val estadoMutable = MutableStateFlow<EstadoTareas>(EstadoTareas.Cargando)
    val estado = estadoMutable.asStateFlow()

    suspend fun cargar() = cambios.withLock {
        estadoMutable.value = EstadoTareas.Cargando
        try {
            estadoMutable.value = EstadoTareas.Disponible(withContext(Dispatchers.IO) { almacen.leer() })
        } catch (cancelacion: CancellationException) {
            throw cancelacion
        } catch (error: Exception) {
            Log.w("PsicoRuta", "No se pudo leer la agenda local", error)
            estadoMutable.value = EstadoTareas.NoDisponible
        }
    }

    suspend fun guardar(tarea: Tarea, original: Tarea?) {
        require(tarea.nombre.isNotBlank() && fechaValida(tarea.fecha)) { "Revisa el nombre y la fecha de entrega." }
        actualizar { lista ->
            if (original == null) {
                require(lista.none { it.id == tarea.id })
                lista + tarea
            } else {
                require(original in lista && tarea.id == original.id) { "La tarea cambió. Vuelve a abrirla." }
                lista.map { if (it.id == tarea.id) tarea else it }
            }
        }
    }

    suspend fun eliminar(tarea: Tarea) = actualizar { actual ->
        require(tarea in actual) { "La tarea ya no existe o cambió." }
        actual - tarea
    }

    suspend fun cambiarPerfil(codigoEstudiante: Int) {
        almacen.cambiarPerfil(codigoEstudiante)
        cargar()
    }

    fun tieneAgendaHeredada(): Boolean = almacen.tieneAgendaHeredada()

    suspend fun vincularAgendaHeredada() = cambios.withLock {
        val vinculadas = withContext(Dispatchers.IO) { almacen.vincularAgendaHeredada() }
        estadoMutable.value = EstadoTareas.Disponible(vinculadas)
    }

    private suspend fun actualizar(transformar: (List<Tarea>) -> List<Tarea>) = cambios.withLock {
        val actual = (estado.value as? EstadoTareas.Disponible)?.tareas
            ?: error("No se puede editar una agenda que no se ha cargado.")
        val nueva = transformar(actual)
        withContext(NonCancellable + Dispatchers.IO) {
            almacen.guardar(nueva)
            estadoMutable.value = EstadoTareas.Disponible(nueva)
        }
    }
}

internal fun fechaIso(fecha: Date = Date()): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(fecha)

internal fun fechaValida(texto: String): Boolean = runCatching {
    val formato = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
    val fecha = formato.parse(texto)
    fecha != null && formato.format(fecha) == texto
}.getOrDefault(false)
