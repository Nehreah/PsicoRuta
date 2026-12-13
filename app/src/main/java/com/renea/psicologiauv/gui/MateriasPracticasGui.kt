package com.renea.psicologiauv.gui

import com.renea.psicologiauv.model.Asignatura
import com.renea.psicologiauv.model.ProgramaM

/** Mismas posiciones que estadosElectivasPensum, incluso si falta Profesional I. */
internal fun materiasElectivasPracticas(programa: ProgramaM): List<Asignatura?> {
    val complementarias = programa.electivasComplementarias()
    val profesionales = programa.electivasProfesionalesIIaIV()
    return List(2) { complementarias.getOrNull(it) } +
        listOf(programa.estudiante?.asignaturas?.firstOrNull { it.codigo.trim() == "402197M" }) +
        List(3) { profesionales.getOrNull(it) }
}

/** Mismo criterio de inclusión que creditosDeProfesionalizacion. */
internal fun materiasProfesionalizacionGui(programa: ProgramaM): List<Asignatura> =
    programa.estudiante?.asignaturas.orEmpty().filter { it.lineaProfesional != "No" }
