package com.renea.psicologiauv.gui

/** Posiciones visuales fijas; no modifica los cálculos del programa. */
internal val etiquetasNivelesPracticas = listOf("Nivel I", "Nivel II", "Nivel III")

private val sufijoNivelPracticas = Regex("\\s+(III|II|I)$", RegexOption.IGNORE_CASE)

/** No desplaza los niveles si falta una materia ni presupone el orden de la lista.
 * Si hay más de una coincidencia para un nivel, no asigna una materia arbitrariamente.
 */
internal fun <T : Any> nivelesPracticasPorNombre(materias: List<T>, nombre: (T) -> String): List<T?> {
    val grupos = materias.groupBy { materia ->
        sufijoNivelPracticas.find(nombre(materia).trim())?.groupValues?.get(1)?.uppercase()
    }
    return listOf("I", "II", "III").map { grupos[it]?.singleOrNull() }
}
