package com.renea.psicologiauv.gui

/** Fecha nula: registro legado sin fecha válida. Se conserva y se muestra al final. */
internal data class GrupoAgendaGui<T>(val fecha: String?, val elementos: List<T>)

internal fun <T> agruparAgendaGui(
    elementos: List<T>, hoy: String, incluirVencidas: Boolean,
    fechaDe: (T) -> String, fechaValida: (String) -> Boolean
): List<GrupoAgendaGui<T>> {
    val grupos = elementos.groupBy { elemento -> fechaDe(elemento).takeIf(fechaValida) }
    return grupos.entries
        .filter { (fecha, _) -> incluirVencidas || fecha == null || fecha >= hoy }
        .sortedWith(compareBy({ it.key == null }, { it.key.orEmpty() }))
        .map { (fecha, registros) -> GrupoAgendaGui(fecha, registros) }
}
