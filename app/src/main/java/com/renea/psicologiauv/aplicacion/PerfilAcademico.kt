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
import kotlinx.serialization.Serializable

@Serializable
internal data class PerfilLocalVersionado(
    val versionEsquema: Int = 1,
    val versionRevision: Long = 0L,
    val estudiante: Estudiante,
    val pdfSira: ReferenciaPdfSira? = null
)

internal interface AlmacenPerfil {
    /** null indica ausencia de archivo; un perfil ilegible se comunica como un error. */
    fun leer(): Estudiante?
    fun plantilla(): Estudiante
    fun guardar(estudiante: Estudiante)
    fun leerVersionado(): PerfilLocalVersionado? =
        leer()?.let { PerfilLocalVersionado(estudiante = it) }
    fun guardarVersionado(perfil: PerfilLocalVersionado) {
        guardar(perfil.estudiante)
    }
}

internal sealed interface EstadoPerfil {
    data object Cargando : EstadoPerfil
    data object NoDisponible : EstadoPerfil
    data class Disponible(
        val programa: ProgramaM,
        val estudiante: Estudiante,
        val pdfSira: ReferenciaPdfSira? = null,
        val versionRevision: Long = 0L,
        val catalogoHorarioLegible: Boolean = true,
        val sesionesPendientesHorario: List<AsignaturaHorario> = emptyList()
    ) : EstadoPerfil
}

internal class PerfilAcademico(
    private val almacen: AlmacenPerfil,
    private val resolverHorario: (Estudiante, Int) -> List<AsignaturaHorario>?
) {
    private var almacenPdf: AlmacenPdfSira? = null
    private var resolverPendientes: (Estudiante, Int) -> List<AsignaturaHorario> = { _, _ -> emptyList() }

    constructor(
        almacen: AlmacenPerfil,
        almacenPdf: AlmacenPdfSira?,
        resolverPendientes: (Estudiante, Int) -> List<AsignaturaHorario> = { _, _ -> emptyList() },
        resolverHorario: (Estudiante, Int) -> List<AsignaturaHorario>?
    ) : this(almacen, resolverHorario) {
        this.almacenPdf = almacenPdf
        this.resolverPendientes = resolverPendientes
    }

    private val cambios = Mutex()
    private val estadoMutable = MutableStateFlow<EstadoPerfil>(EstadoPerfil.Cargando)
    val estado = estadoMutable.asStateFlow()

    fun disponible(): EstadoPerfil.Disponible? = estado.value as? EstadoPerfil.Disponible

    suspend fun cargar() = cambios.withLock {
        estadoMutable.value = EstadoPerfil.Cargando
        try {
            val estadoLeido = withContext(Dispatchers.IO) {
                val anterior = almacen.leerVersionado()
                val pdfValido = anterior?.pdfSira?.takeIf { ref ->
                    almacenPdf?.existeConfirmado(ref.idArchivo) ?: true
                }
                val estadoInicial = calcularEstado(
                    estudiante = anterior?.estudiante ?: almacen.plantilla(),
                    pdfSira = pdfValido,
                    versionRevision = anterior?.versionRevision ?: 0L
                )
                if (anterior == null) {
                    almacen.guardarVersionado(
                        PerfilLocalVersionado(
                            versionRevision = estadoInicial.versionRevision,
                            estudiante = estadoInicial.estudiante,
                            pdfSira = null
                        )
                    )
                }
                almacenPdf?.limpiarHuerfanos(pdfValido?.idArchivo)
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
        val previo = checkNotNull(disponible())
        guardar(transformar(previo.estudiante), previo.pdfSira)
    }

    suspend fun restaurar(estudiante: Estudiante): Unit = cambios.withLock {
        guardar(estudiante, nuevoPdfSira = null)
    }

    suspend fun restablecer(): Unit = cambios.withLock {
        val plantilla = withContext(Dispatchers.IO) { almacen.plantilla() }
        guardar(plantilla, nuevoPdfSira = null)
    }

    suspend fun eliminarPdfSira(): Unit = cambios.withLock {
        val previo = checkNotNull(disponible())
        if (previo.pdfSira == null) return@withLock
        guardar(previo.estudiante, nuevoPdfSira = null)
    }

    suspend fun aplicarSira(
        propuesta: PropuestaSira,
        destinos: Map<String, DecisionComplementaria>,
        semestres: Map<String, Int>,
        temporalPdfId: String? = null
    ): ResumenImportacion = cambios.withLock {
        val previo = disponible()
        require(previo?.estudiante === propuesta.original) {
            "El perfil cambió mientras revisabas el PDF. Selecciónalo de nuevo."
        }
        val definitivo = withContext(Dispatchers.Default) { propuesta.aplicar(destinos, semestres) }
        val nuevaRef = if (temporalPdfId != null && almacenPdf != null) {
            withContext(Dispatchers.IO) { almacenPdf!!.confirmarTemporal(temporalPdfId, periodo = null) }
        } else {
            previo.pdfSira
        }
        try {
            guardar(definitivo, nuevaRef)
        } catch (error: Exception) {
            if (nuevaRef != null && nuevaRef.idArchivo != previo.pdfSira?.idArchivo) {
                almacenPdf?.eliminarConfirmado(nuevaRef.idArchivo)
            }
            throw error
        }
        propuesta.resumir(definitivo)
    }

    private fun calcularEstado(
        estudiante: Estudiante,
        pdfSira: ReferenciaPdfSira? = null,
        versionRevision: Long = 0L
    ): EstadoPerfil.Disponible {
        val sincronizado = com.renea.psicologiauv.academico.sira.ReglaIngles.normalizar(estudiante).sincronizarComplementarias()
        val programa = ProgramaM(estudiante = sincronizado)
        val semestreActual = programa.semestreEnCurso()
        val horarioResuelto = resolverHorario(sincronizado, semestreActual)
        val horario = horarioResuelto ?: sincronizado.horario
        val pendientes = if (horarioResuelto != null) resolverPendientes(sincronizado, semestreActual) else emptyList()
        val conHorario = sincronizado.copy(horario = horario)
        return EstadoPerfil.Disponible(
            programa = programa.cambiarEstudiante(conHorario),
            estudiante = conHorario,
            pdfSira = pdfSira,
            versionRevision = versionRevision,
            catalogoHorarioLegible = horarioResuelto != null,
            sesionesPendientesHorario = pendientes
        )
    }

    private suspend fun guardar(estudiante: Estudiante, nuevoPdfSira: ReferenciaPdfSira?) {
        // La escritura confirmada y su publicación son una sola operación, aunque se cierre la pantalla.
        withContext(NonCancellable + Dispatchers.IO) {
            val previo = disponible()
            val nuevo = calcularEstado(
                estudiante = estudiante,
                pdfSira = nuevoPdfSira,
                versionRevision = (previo?.versionRevision ?: 0L) + 1L
            )
            val cambioEstudiante = nuevo.estudiante != previo?.estudiante
            val cambioPdf = nuevo.pdfSira != previo?.pdfSira
            if (cambioEstudiante || cambioPdf) {
                almacen.guardarVersionado(
                    PerfilLocalVersionado(
                        versionRevision = nuevo.versionRevision,
                        estudiante = nuevo.estudiante,
                        pdfSira = nuevo.pdfSira
                    )
                )
                estadoMutable.value = nuevo
                val pdfAnterior = previo?.pdfSira
                if (pdfAnterior != null && pdfAnterior.idArchivo != nuevo.pdfSira?.idArchivo) {
                    almacenPdf?.eliminarConfirmado(pdfAnterior.idArchivo)
                }
            }
        }
    }
}
