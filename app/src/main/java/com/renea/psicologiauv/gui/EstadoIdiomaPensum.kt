package com.renea.psicologiauv.gui

internal enum class EstadoIdiomaPensum(val etiqueta: String) {
    COMPLETADO("Completado"), EN_CURSO("En curso"), PENDIENTE("Pendiente")
}

// Conserva la interpretación académica de las fases anteriores.
internal fun estadoIdiomaPensum(aprobado: Boolean, sinNota: Boolean, grupo: String): EstadoIdiomaPensum = when {
    aprobado -> EstadoIdiomaPensum.COMPLETADO
    sinNota && grupo.isNotBlank() -> EstadoIdiomaPensum.EN_CURSO
    else -> EstadoIdiomaPensum.PENDIENTE
}
