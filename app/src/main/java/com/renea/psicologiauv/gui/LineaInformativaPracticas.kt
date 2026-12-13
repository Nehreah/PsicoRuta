package com.renea.psicologiauv.gui

/** Cuatro destinos informativos, independientes de TipoLinea y de la selección del estudiante. */
enum class LineaInformativaPracticas(val titulo: String) {
    SOCIAL("Social"),
    ORGANIZACIONAL("Organizacional"),
    EDUCATIVA("Educativa"),
    CLINICA_NEUROPSICOLOGIA("Clínica o Neuropsicología")
}

/** El destino no representa una selección de modalidad ni modifica el perfil. */
internal fun LineaInformativaPracticas.destinoInformativo(): PantallasApp = when (this) {
    LineaInformativaPracticas.SOCIAL -> PantallasApp.LINEA_SOCIAL
    LineaInformativaPracticas.ORGANIZACIONAL -> PantallasApp.LINEA_ORGANIZACIONAL
    LineaInformativaPracticas.EDUCATIVA -> PantallasApp.LINEA_EDUCATIVA
    LineaInformativaPracticas.CLINICA_NEUROPSICOLOGIA -> PantallasApp.LINEA_CLINICA_NEURO
}
