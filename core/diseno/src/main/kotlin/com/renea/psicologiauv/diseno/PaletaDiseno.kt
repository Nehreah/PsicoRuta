package com.renea.psicologiauv.diseno

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color

enum class PaletaDiseno(
    val id: String,
    val etiqueta: String
) {
    CLINICA("clinica", "Clínica"),
    EDUCATIVA("educativa", "Educativa"),
    ORGANIZACIONAL("organizacional", "Organizacional"),
    SOCIAL("social", "Social"),
    NEUROCLINICA("neuroclinica", "Neuroclínica"),
    INSTITUCIONAL("institucional", "Institucional");

    fun esquema(oscuro: Boolean): ColorScheme = when (this) {
        CLINICA -> PaletaClinica.esquema(oscuro)
        EDUCATIVA -> PaletaEducativa.esquema(oscuro)
        ORGANIZACIONAL -> PaletaOrganizacional.esquema(oscuro)
        SOCIAL -> PaletaSocial.esquema(oscuro)
        NEUROCLINICA -> PaletaNeuroclinica.esquema(oscuro)
        INSTITUCIONAL -> PaletaInstitucional.esquema(oscuro)
    }

    fun marca(): Color = when (this) {
        CLINICA -> PaletaClinica.marca
        EDUCATIVA -> PaletaEducativa.marca
        ORGANIZACIONAL -> PaletaOrganizacional.marca
        SOCIAL -> PaletaSocial.marca
        NEUROCLINICA -> PaletaNeuroclinica.marca
        INSTITUCIONAL -> PaletaInstitucional.marca
    }

    fun marcaProfunda(): Color = when (this) {
        CLINICA -> PaletaClinica.marcaProfunda
        EDUCATIVA -> PaletaEducativa.marcaProfunda
        ORGANIZACIONAL -> PaletaOrganizacional.marcaProfunda
        SOCIAL -> PaletaSocial.marcaProfunda
        NEUROCLINICA -> PaletaNeuroclinica.marcaProfunda
        INSTITUCIONAL -> PaletaInstitucional.marcaProfunda
    }

    companion object {
        fun desdeId(id: String?): PaletaDiseno? =
            entries.firstOrNull { it.id.equals(id?.trim(), ignoreCase = true) }
    }
}
