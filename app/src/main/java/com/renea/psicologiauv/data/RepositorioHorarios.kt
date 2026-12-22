package com.renea.psicologiauv.data

import android.content.Context
import android.util.Log
import com.renea.psicologiauv.model.AsignaturaHorario
import com.renea.psicologiauv.model.Estudiante
import com.renea.psicologiauv.model.HorarioAcademico
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
private data class RegistroHorarioSira(
    val Código: String = "",
    val Asignatura: String = "",
    val Grupo: String = "",
    val Día: String = "",
    val Hora: String = "",
    val Espacio: String = ""
)

internal data class CatalogoHorarioResultado(
    val sesiones: List<AsignaturaHorario>,
    val pendientes: List<AsignaturaHorario> = emptyList(),
    val invalidos: Int = 0,
    val legible: Boolean = true
)

object RepositorioHorarios {
    private val json = Json { ignoreUnknownKeys = true }

    fun cargarCatalogo(context: Context): List<AsignaturaHorario>? {
        val resultado = cargarCatalogoDetallado(context)
        return if (resultado.legible) resultado.sesiones else null
    }

    internal fun cargarCatalogoDetallado(context: Context): CatalogoHorarioResultado = try {
        val texto = context.assets.open("data/Horarios SIRA.json")
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
        interpretarCatalogo(texto)
    } catch (e: Exception) {
        Log.e("RepositorioHorarios", "No se pudo cargar Horarios SIRA.json", e)
        CatalogoHorarioResultado(sesiones = emptyList(), legible = false)
    }

    internal fun interpretarCatalogo(texto: String): CatalogoHorarioResultado {
        val registros = json.decodeFromString<List<RegistroHorarioSira>>(texto)
        val sesiones = mutableListOf<AsignaturaHorario>()
        val pendientes = mutableListOf<AsignaturaHorario>()
        var invalidos = 0
        for (registro in registros) {
            val horaCruda = registro.Hora.trim()
            val diaCrudo = registro.Día.trim()
            if (esMarcaPendiente(horaCruda) || (horaCruda.isEmpty() && esMarcaPendiente(diaCrudo))) {
                pendientes += AsignaturaHorario(
                    codigo = registro.Código.trim(),
                    nombreAsignatura = registro.Asignatura.trim(),
                    grupo = registro.Grupo.trim(),
                    diaClase = normalizarDia(diaCrudo),
                    horasClase = horaCruda.ifEmpty { "—" },
                    horaInicio = 0,
                    horaFin = 0,
                    espacio = registro.Espacio.trim().ifBlank { "Sin espacio" }
                )
                continue
            }
            val rango = horaCruda.replace('–', '-').replace('—', '-').replace('−', '-')
                .split('-').map { it.trim() }
            if (rango.size != 2) {
                invalidos++
                continue
            }
            val inicio = rango[0].toIntOrNull()
            val fin = rango[1].toIntOrNull()
            if (inicio == null || fin == null || inicio !in 0..23 || fin !in 1..24 || inicio >= fin) {
                invalidos++
                continue
            }
            sesiones += AsignaturaHorario(
                codigo = registro.Código.trim(),
                nombreAsignatura = registro.Asignatura.trim(),
                grupo = registro.Grupo.trim(),
                diaClase = normalizarDia(diaCrudo),
                horasClase = horaCruda,
                horaInicio = inicio,
                horaFin = fin,
                espacio = registro.Espacio.trim().ifBlank { "Sin espacio" }
            )
        }
        return CatalogoHorarioResultado(
            sesiones = sesiones,
            pendientes = pendientes,
            invalidos = invalidos,
            legible = true
        )
    }

    private fun esMarcaPendiente(valor: String): Boolean =
        valor == "—" || valor == "-" || valor == "–" || valor.equals("Por definir", ignoreCase = true)

    /** Devuelve las sesiones del catálogo cuyos códigos y grupos coinciden con las asignaturas matriculadas del semestre actual. */
    fun horarioDelSemestre(
        estudiante: Estudiante, semestreActual: Int, catalogo: List<AsignaturaHorario>
    ): List<AsignaturaHorario> = HorarioAcademico.resolver(estudiante, semestreActual, catalogo)

    private fun normalizarDia(dia: String): String = when (dia.trim().uppercase()) {
        "LUN", "LUNES" -> "LUN"
        "MAR", "MARTES" -> "MAR"
        "MIE", "MIÉ", "MIERCOLES", "MIÉRCOLES" -> "MIE"
        "JUE", "JUEVES" -> "JUE"
        "VIE", "VIERNES" -> "VIE"
        "SAB", "SÁB", "SABADO", "SÁBADO" -> "SAB"
        "DOM", "DOMINGO" -> "DOM"
        else -> dia.trim().uppercase()
    }

}
