package com.renea.psicologiauv.gui

import com.renea.psicologiauv.model.AsignaturaHorario
import com.renea.psicologiauv.model.HorarioAcademico
import java.util.Locale

internal data class DiaHorarioGui(val codigo: String, val sesiones: List<AsignaturaHorario>) {
    val nombreCorto: String get() = when (codigo) {
        "LUN" -> "Lun"
        "MAR" -> "Mar"
        "MIE" -> "Mié"
        "JUE" -> "Jue"
        "VIE" -> "Vie"
        "SAB" -> "Sáb"
        "DOM" -> "Dom"
        else -> codigo.ifBlank { "Sin día" }
    }
    val nombreCompleto: String get() = when (codigo) {
        "LUN" -> "Lunes"
        "MAR" -> "Martes"
        "MIE" -> "Miércoles"
        "JUE" -> "Jueves"
        "VIE" -> "Viernes"
        "SAB" -> "Sábado"
        "DOM" -> "Domingo"
        else -> codigo.ifBlank { "Día sin definir" }
    }
    val etiquetaSesiones: String get() = "${sesiones.size} ${if (sesiones.size == 1) "sesión" else "sesiones"}"
}

/** Agrupación exclusivamente visual: no elimina sesiones ni cambia la matrícula. */
internal fun agruparHorarioGui(horario: List<AsignaturaHorario>): List<DiaHorarioGui> {
    val dias = HorarioAcademico.dias
    return horario.groupBy { it.diaClase }.entries
        .sortedWith(compareBy<Map.Entry<String, List<AsignaturaHorario>>> {
            dias.indexOf(it.key).takeIf { indice -> indice >= 0 } ?: dias.size
        }.thenBy { it.key })
        .map { (dia, sesiones) ->
            DiaHorarioGui(dia, sesiones.sortedWith(compareBy<AsignaturaHorario> { it.horaInicio }
                .thenBy { it.horaFin }.thenBy { it.nombreAsignatura }))
        }
}

internal fun horaHorarioGui(hora: Int): String = String.format(Locale.ROOT, "%02d:00", hora)
