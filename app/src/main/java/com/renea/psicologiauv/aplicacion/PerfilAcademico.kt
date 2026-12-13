package com.renea.psicologiauv.aplicacion

import android.util.Log
import com.renea.psicologiauv.academico.sira.DecisionComplementaria
import com.renea.psicologiauv.academico.sira.PropuestaSira
import com.renea.psicologiauv.academico.sira.ResumenImportacion
import com.renea.psicologiauv.model.AsignaturaHorario
import com.renea.psicologiauv.model.Estudiante
import com.renea.psicologiauv.model.ProgramaM
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal interface AlmacenPerfil {
    /** null indica ausencia de archivo; un perfil ilegible se comunica como un error. */
    fun leer(): Estudiante?
    fun plantilla(): Estudiante
    fun guardar(estudiante: Estudiante)
}

internal sealed interface EstadoPerfil {
    data object Cargando : EstadoPerfil
    data object NoDisponible : EstadoPerfil
    data class Disponible(val programa: ProgramaM, val estudiante: Estudiante) : EstadoPerfil
}

internal class PerfilAcademico(
    private val almacen: AlmacenPerfil,
    private val resolverHorario: (Estudiante, Int) -> List<AsignaturaHorario>?
) {
    private val cambios = Mutex()
    private val estadoMutable = MutableStateFlow<EstadoPerfil>(EstadoPerfil.Cargando)
    val estado = estadoMutable.asStateFlow()

    fun disponible(): EstadoPerfil.Disponible? = estado.value as? EstadoPerfil.Disponible

    suspend fun cargar() = cambios.withLock {
        estadoMutable.value = EstadoPerfil.Cargando
        try {
            val estadoLeido = withContext(Dispatchers.IO) {
                val anterior = almacen.leer()
                val estadoInicial = calcularEstado(anterior ?: almacen.plantilla())
                if (anterior == null) almacen.guardar(estadoInicial.estudiante)
                estadoInicial
            }
            estadoMutable.value = estadoLeido
        } catch (cancelacion: CancellationException) {
            throw cancelacion
        } catch (error: Exception) {
            Log.w("PsicoRuta", "No se pudo leer el perfil local", error)
            estadoMutable.value = EstadoPerfil.NoDisponible
        }
    }

    suspend fun editar(transformar: (Estudiante) -> Estudiante): Unit = cambios.withLock {
        val previo = checkNotNull(disponible()).estudiante
        guardar(transformar(previo))
    }

    suspend fun restaurar(estudiante: Estudiante): Unit = cambios.withLock {
        guardar(estudiante)
    }

    suspend fun restablecer(): Unit = cambios.withLock {
        val plantilla = withContext(Dispatchers.IO) { almacen.plantilla() }
        guardar(plantilla)
    }

    suspend fun aplicarSira(
        propuesta: PropuestaSira,
        destinos: Map<String, DecisionComplementaria>,
        semestres: Map<String, Int>
    ): ResumenImportacion = cambios.withLock {
        require(disponible()?.estudiante === propuesta.original) {
            "El perfil cambió mientras revisabas el PDF. Selecciónalo de nuevo."
        }
        val definitivo = withContext(Dispatchers.Default) { propuesta.aplicar(destinos, semestres) }
        guardar(definitivo)
        propuesta.resumir(definitivo)
    }

    private fun calcularEstado(estudiante: Estudiante): EstadoPerfil.Disponible {
        val sincronizado = com.renea.psicologiauv.academico.sira.ReglaIngles.normalizar(estudiante).sincronizarComplementarias()
        val programa = ProgramaM(estudiante = sincronizado)
        val horario = resolverHorario(sincronizado, programa.semestreEnCurso()) ?: sincronizado.horario
        val conHorario = sincronizado.copy(horario = horario)
        return EstadoPerfil.Disponible(programa.cambiarEstudiante(conHorario), conHorario)
    }

    private suspend fun guardar(estudiante: Estudiante) {
        // La escritura confirmada y su publicación son una sola operación, aunque se cierre la pantalla.
        withContext(NonCancellable + Dispatchers.IO) {
            val nuevo = calcularEstado(estudiante)
            if (nuevo.estudiante != disponible()?.estudiante) {
                almacen.guardar(nuevo.estudiante)
                estadoMutable.value = nuevo
            }
        }
    }
}
