package com.renea.psicologiauv.model

object HorarioAcademico {
    val dias = listOf("LUN", "MAR", "MIE", "JUE", "VIE", "SAB", "DOM")

    fun gruposVigentes(estudiante: Estudiante, semestreAcademico: Int): Map<String, String> =
        estudiante.matriculaSira ?: estudiante.asignaturas
            .filter { it.semestre == semestreAcademico && !it.aprobo() && it.grupo.isNotBlank() }
            .associate { it.codigo.trim().uppercase() to it.grupo }

    fun resolver(
        estudiante: Estudiante,
        semestreAcademico: Int,
        catalogo: List<AsignaturaHorario>
    ): List<AsignaturaHorario> {
        val codigos = estudiante.asignaturas.map { it.codigo.trim().uppercase() }.toSet()
        val grupos = gruposVigentes(estudiante, semestreAcademico)
            .mapKeys { it.key.trim().uppercase() }
            .mapValues { normalizarGrupo(it.value) }
        return catalogo.filter { sesion ->
            val codigo = sesion.codigo.trim().uppercase()
            val grupo = normalizarGrupo(sesion.grupo)
            codigo in codigos && grupo.isNotEmpty() && grupos[codigo] == grupo
        }.sortedWith(
            compareBy<AsignaturaHorario> { dias.indexOf(it.diaClase).takeIf { indice -> indice >= 0 } ?: dias.size }
                .thenBy { it.horaInicio }
                .thenBy { it.horaFin }
                .thenBy { it.nombreAsignatura }
        )
    }

    private fun normalizarGrupo(grupo: String): String {
        val limpio = grupo.trim().uppercase().removePrefix("GR").trim()
        return limpio.toIntOrNull()?.toString() ?: limpio
    }
}
