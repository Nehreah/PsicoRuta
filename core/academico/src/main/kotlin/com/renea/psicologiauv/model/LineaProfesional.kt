package com.renea.psicologiauv.model

enum class LineaProfesional(val nombre: String, val etiqueta: String = nombre) {
    CLINICA("Clínica"),
    ORGANIZACIONAL("Organizacional"),
    SOCIAL("Social"),
    NEUROCLINICA("NeuroClínica", "Neuroclínica"),
    EDUCATIVA("Educativa"),
    NINGUNA("Ninguna", "Sin línea");

    companion object {
        val opciones = listOf(EDUCATIVA, SOCIAL, ORGANIZACIONAL, CLINICA, NEUROCLINICA)

        fun desde(nombre: String?): LineaProfesional {
            val texto = nombre.orEmpty().trim().lowercase()
            return when {
                "neuro" in texto -> NEUROCLINICA
                "clínica" in texto || "clinica" in texto -> CLINICA
                "organizacional" in texto -> ORGANIZACIONAL
                "social" in texto -> SOCIAL
                "educativa" in texto -> EDUCATIVA
                else -> NINGUNA
            }
        }
    }
}
