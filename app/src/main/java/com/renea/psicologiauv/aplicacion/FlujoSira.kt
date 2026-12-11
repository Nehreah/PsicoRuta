package com.renea.psicologiauv.aplicacion

import android.net.Uri
import android.util.Log
import com.renea.psicologiauv.academico.sira.DecisionComplementaria
import com.renea.psicologiauv.academico.sira.PropuestaSira
import com.renea.psicologiauv.academico.sira.ResumenImportacion
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal sealed interface EstadoSira {
    data object Inicial : EstadoSira
    data object Leyendo : EstadoSira
    data object Guardando : EstadoSira
    data class Revision(
        val propuesta: PropuestaSira,
        val destinos: Map<String, DecisionComplementaria> = emptyMap(),
        val semestres: Map<String, Int> = emptyMap(),
        val error: String? = null
    ) : EstadoSira
    data class Aplicado(val resumen: ResumenImportacion) : EstadoSira
    data class Error(val mensaje: String) : EstadoSira
}

internal class FlujoSira(
    private val documentos: DocumentosAcademicos,
    private val perfil: PerfilAcademico,
    private val scope: CoroutineScope
) {
    private val mutable = MutableStateFlow<EstadoSira>(EstadoSira.Inicial)
    val estado = mutable.asStateFlow()
    private var lectura: Job? = null

    fun seleccionar(uri: Uri) {
        val programa = perfil.disponible()?.programa ?: return
        if (estado.value == EstadoSira.Guardando) return
        lectura?.cancel()
        mutable.value = EstadoSira.Leyendo
        lectura = scope.launch {
            try {
                val propuesta = documentos.leerTabulado(uri, programa)
                if (propuesta == null) {
                    mutable.value = EstadoSira.Error("El PDF no contiene asignaturas que se puedan importar.")
                } else {
                    val revision = EstadoSira.Revision(propuesta)
                    if (propuesta.sinCoincidencia.isEmpty() && propuesta.electivasPorUbicar.isEmpty()) {
                        aplicar(revision)
                    } else {
                        mutable.value = revision
                    }
                }
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (error: Exception) {
                Log.w("PsicoRuta", "No se pudo leer el tabulado", error)
                mutable.value = EstadoSira.Error("No se pudo leer el PDF. Selecciona el tabulado descargado de SIRA.")
            }
        }
    }

    fun elegirDestino(codigo: String, nombre: String, posicion: Int?) {
        val revision = estado.value as? EstadoSira.Revision ?: return
        val destinos = revision.destinos.mapValues { (clave, anterior) ->
            if (clave != codigo && posicion != null && anterior.posicion == posicion) {
                anterior.copy(posicion = null)
            } else anterior
        } + (codigo to DecisionComplementaria(nombre, posicion))
        mutable.value = revision.copy(destinos = destinos, error = null)
    }

    fun elegirSemestre(codigo: String, semestre: Int) {
        val revision = estado.value as? EstadoSira.Revision ?: return
        mutable.value = revision.copy(semestres = revision.semestres + (codigo to semestre), error = null)
    }

    fun confirmar() {
        val revision = estado.value as? EstadoSira.Revision ?: return
        mutable.value = EstadoSira.Guardando
        scope.launch { aplicar(revision) }
    }

    fun cerrar(): Boolean {
        if (estado.value == EstadoSira.Guardando) return false
        lectura?.cancel()
        mutable.value = EstadoSira.Inicial
        return true
    }

    private suspend fun aplicar(revision: EstadoSira.Revision) {
        mutable.value = EstadoSira.Guardando
        try {
            val resumen = perfil.aplicarSira(revision.propuesta, revision.destinos, revision.semestres)
            mutable.value = EstadoSira.Aplicado(resumen)
        } catch (cancelacion: CancellationException) {
            throw cancelacion
        } catch (error: IllegalArgumentException) {
            mutable.value = revision.copy(error = error.message ?: "Revisa las decisiones de importación.")
        } catch (error: Exception) {
            Log.w("PsicoRuta", "No se pudo guardar el tabulado", error)
            mutable.value = revision.copy(error = "No se pudo guardar. Tu perfil anterior sigue disponible.")
        }
    }
}
