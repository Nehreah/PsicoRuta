package com.renea.psicologiauv.gui

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.State
import androidx.lifecycle.viewModelScope
import com.renea.psicologiauv.aplicacion.EstadoPerfil
import com.renea.psicologiauv.aplicacion.SesionApp
import com.renea.psicologiauv.model.Asignatura
import com.renea.psicologiauv.model.EdicionMateria
import com.renea.psicologiauv.model.NotaImportada
import com.renea.psicologiauv.model.ProgramaM
import com.renea.psicologiauv.model.agregarComplemento
import com.renea.psicologiauv.model.editarMateria
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Acciones de la interfaz clásica sobre la sesión y el perfil confirmados. */
class ControlV internal constructor(
    internal val sesion: SesionApp,
    private val perfil: State<EstadoPerfil>,
    private val contexto: Context
) {
    private val operaciones = mutableMapOf<String, Job>()
    val programa: ProgramaM get() = (perfil.value as? EstadoPerfil.Disponible)?.programa ?: ProgramaM()

    internal fun ejecutar(mensajeError: String, clave: String = "general", trabajo: suspend () -> Unit) {
        if (operaciones[clave]?.isActive == true) {
            avisar("Espera a que termine la operación actual.")
            return
        }
        operaciones[clave] = sesion.viewModelScope.launch {
            try {
                trabajo()
            } catch (e: CancellationException) {
                throw e
            } catch (e: IllegalArgumentException) {
                avisar(e.message ?: mensajeError)
            } catch (e: Exception) {
                android.util.Log.w("PsicoRuta", mensajeError, e)
                avisar(mensajeError)
            } finally {
                operaciones.remove(clave)
            }
        }
    }

    internal fun avisar(mensaje: String) {
        Toast.makeText(contexto, mensaje, Toast.LENGTH_LONG).show()
    }

    internal fun guardarPerfil(nombre: String, codigo: Int?, linea: String, onGuardado: () -> Unit) =
        ejecutar("No se pudo guardar el perfil.") {
            sesion.perfil.editar { it.copy(nombre = nombre, codigo = codigo ?: it.codigo, linea = linea) }
            onGuardado()
        }

    internal fun cambiarLineaEstudiante(linea: String) = ejecutar("No se pudo guardar la línea.") {
        sesion.perfil.editar { it.cambiarLinea(linea) }
    }

    internal fun cambiarEstadoSemestre(semestre: Int, completado: Boolean?) =
        ejecutar("No se pudo guardar el semestre.") {
            sesion.perfil.editar { it.cambiarEstadoSemestre(semestre, completado) }
        }

    internal fun editarMateria(
        materia: Asignatura,
        semestre: Int = materia.semestre,
        nota: Float = materia.nota,
        marca: String? = materia.notaEspecial,
        nombre: String = materia.nombre,
        codigo: String = materia.codigo,
        creditos: Int = materia.creditos,
        onGuardado: () -> Unit
    ) = ejecutar("No se pudo guardar la asignatura.") {
        val calificacion = if (marca == null) NotaImportada.Numerica(nota) else NotaImportada.Especial(marca)
        val edicion = EdicionMateria(nombre, codigo, semestre, creditos, calificacion)
        sesion.perfil.editar { it.editarMateria(materia, edicion) }
        onGuardado()
    }

    internal fun agregarComplemento(
        nombre: String,
        creditos: Int,
        codigo: String? = null,
        semestre: Int = 0,
        nota: NotaImportada = NotaImportada.Especial("A.P"),
        onGuardado: () -> Unit
    ) = ejecutar("No se pudo agregar el complemento.") {
        sesion.perfil.editar { it.agregarComplemento(nombre, creditos, codigo, semestre, nota) }
        onGuardado()
    }

    internal fun eliminarComplemento(materia: Asignatura, onEliminado: () -> Unit) =
        ejecutar("No se pudo eliminar el complemento.") {
            sesion.perfil.editar {
                val actualizado = it.eliminarComplemento(materia)
                require(actualizado !== it) { "El complemento cambió. Vuelve a abrirlo antes de eliminar." }
                actualizado
            }
            onEliminado()
        }

    internal fun restablecerPerfil(onRestablecido: () -> Unit) =
        ejecutar("No se pudo restablecer el perfil.") {
            sesion.perfil.restablecer()
            onRestablecido()
        }
}
