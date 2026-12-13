package com.renea.psicologiauv.academico

import com.renea.psicologiauv.model.Asignatura
import java.text.Normalizer
import java.util.Locale

/** Busca sobre las filas visibles del pénsum, sin modificar sus registros. */
object BusquedaPensum {
    private val marcas = Regex("\\p{M}+")
    private val separadores = Regex("[^\\p{L}\\p{N}]+")

    private fun normalizar(texto: String): String = separadores.replace(
        marcas.replace(Normalizer.normalize(texto, Normalizer.Form.NFD), "")
            .lowercase(Locale.ROOT), " "
    ).trim()

    fun buscar(materias: List<Asignatura>, consulta: String): List<Asignatura> {
        val palabras = normalizar(consulta).split(' ').filter { it.isNotEmpty() }
        if (palabras.isEmpty()) return emptyList()
        return materias.asSequence().filter { materia ->
            val nombre = normalizar(materia.nombre)
            val codigo = normalizar(materia.codigo).replace(" ", "")
            palabras.all { it in nombre || it in codigo }
        }.sortedBy { it.semestre }.toList()
    }
}
