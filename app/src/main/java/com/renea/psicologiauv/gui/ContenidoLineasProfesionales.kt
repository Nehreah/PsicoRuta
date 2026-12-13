package com.renea.psicologiauv.gui

/** Texto editorial provisional: independiente de los requisitos y del catálogo oficial. */
internal data class SeccionLineaProfesional(val titulo: String, val texto: String)

internal data class ContenidoLineaProfesional(
    val titulo: String,
    val descripcion: String,
    val campos: String,
    val competencias: String,
    val actividades: String,
    val contextos: String,
    val formacion: String,
    val apartados: List<SeccionLineaProfesional> = emptyList()
)

internal fun contenidoLineaProfesional(linea: LineaInformativaPracticas): ContenidoLineaProfesional = when (linea) {
    LineaInformativaPracticas.SOCIAL -> contenidoLineaSocial()
    LineaInformativaPracticas.ORGANIZACIONAL -> contenidoLineaOrganizacional()
    LineaInformativaPracticas.EDUCATIVA -> contenidoLineaEducativa()
    LineaInformativaPracticas.CLINICA_NEUROPSICOLOGIA -> contenidoLineaClinicaNeuropsicologia()
}
