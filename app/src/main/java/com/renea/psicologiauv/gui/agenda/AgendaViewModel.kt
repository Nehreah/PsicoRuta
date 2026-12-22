package com.renea.psicologiauv.gui.agenda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.renea.psicologiauv.aplicacion.AgendaLocal
import com.renea.psicologiauv.aplicacion.EstadoTareas
import com.renea.psicologiauv.model.Tarea
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal data class EstadoEditorAgenda(
    val guardando: Boolean = false,
    val error: String? = null,
    val cerrarPendiente: Boolean = false
)

internal class AgendaViewModel(
    private val agenda: AgendaLocal,
    scope: CoroutineScope? = null
) : ViewModel() {
    private val alcance: CoroutineScope = scope ?: viewModelScope
    val estadoTareas: StateFlow<EstadoTareas> = agenda.estado

    private val estadoEditorMutable = MutableStateFlow(EstadoEditorAgenda())
    val estadoEditor: StateFlow<EstadoEditorAgenda> = estadoEditorMutable.asStateFlow()

    fun guardar(tarea: Tarea, original: Tarea?, alConfirmar: () -> Unit = {}) {
        if (estadoEditorMutable.value.guardando) return
        estadoEditorMutable.update { it.copy(guardando = true, error = null) }
        alcance.launch {
            try {
                agenda.guardar(tarea, original)
                alConfirmar()
                estadoEditorMutable.update { it.copy(guardando = false, error = null, cerrarPendiente = true) }
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (error: IllegalArgumentException) {
                estadoEditorMutable.update {
                    it.copy(guardando = false, error = error.message ?: "Revisa los datos de la tarea.")
                }
            } catch (_: Exception) {
                estadoEditorMutable.update {
                    it.copy(guardando = false, error = "No se pudo guardar la tarea. Tu borrador se conserva.")
                }
            }
        }
    }

    fun eliminar(tarea: Tarea, alConfirmar: () -> Unit = {}) {
        if (estadoEditorMutable.value.guardando) return
        estadoEditorMutable.update { it.copy(guardando = true, error = null) }
        alcance.launch {
            try {
                agenda.eliminar(tarea)
                alConfirmar()
                estadoEditorMutable.update { it.copy(guardando = false, error = null, cerrarPendiente = true) }
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (error: IllegalArgumentException) {
                estadoEditorMutable.update {
                    it.copy(guardando = false, error = error.message ?: "No se pudo eliminar la tarea.")
                }
            } catch (_: Exception) {
                estadoEditorMutable.update {
                    it.copy(guardando = false, error = "No se pudo eliminar la tarea.")
                }
            }
        }
    }

    fun limpiarError() {
        estadoEditorMutable.update { it.copy(error = null) }
    }

    fun consumirCierre() {
        estadoEditorMutable.update { it.copy(cerrarPendiente = false) }
    }
}
