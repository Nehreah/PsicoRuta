package com.renea.psicologiauv.academico

import com.renea.psicologiauv.model.Asignatura

/**
 * Calcula el promedio ponderado puro sobre asignaturas aprobadas con nota numérica real
 * (excluye marcas especiales como C.U, E.X y A.P).
 */
fun calcularPromedioPonderado(asignaturas: List<Asignatura>): Float {
    val elegibles = asignaturas.filter { it.aprobo() && it.notaEspecial == null }
    val sumaCreditos = elegibles.sumOf { it.creditos }
    if (sumaCreditos == 0) return 0f
    val sumaNotas = elegibles.sumOf { (it.creditos * it.nota).toDouble() }
    if (sumaNotas.toFloat() == 0f) return 0f
    return (sumaNotas / sumaCreditos).toFloat()
}

data class ResumenAvance(
    val creditosFDI: Int,
    val creditosFPCA: Int,
    val creditosFII: Int,
    val creditosAprobados: Int,
    val creditosCarrera: Int,
    val creditosFaltantes: Int,
    val porcentajeCarrera: Float,
    val avancePorArea: Map<String, Float>,
    val promedioGeneral: Float,
    val cumpleGrado: Boolean
)
