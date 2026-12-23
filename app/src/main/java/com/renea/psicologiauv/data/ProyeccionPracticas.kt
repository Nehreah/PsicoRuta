package com.renea.psicologiauv.data

import com.renea.psicologiauv.model.Asignatura
import com.renea.psicologiauv.model.HorarioAcademico
import com.renea.psicologiauv.model.ProgramaM

internal val practicasSupervisadas = listOf("402222M", "402224M")

internal data class EstadoPracticasPDF(
    val titulo: String,
    val detalle: String,
    val enCurso: List<Asignatura>,
    val mostrarGrado: Boolean
)

internal fun proyectarPracticas(p: ProgramaM): EstadoPracticasPDF {
    val e = checkNotNull(p.estudiante)
    val matricula = HorarioAcademico.gruposVigentes(e, p.semestreEnCurso())
        .keys.map { it.trim().uppercase() }.filter { it.isNotBlank() }.toSet()
    // El SIRA puede conservar una nota de un intento anterior en una materia rematriculada.
    val actuales = e.asignaturas.filter {
        it.codigo.trim().uppercase() in matricula && (e.matriculaSira != null || it.sinNota())
    }
    val practica = actuales.filter { it.codigo.trim().uppercase() in practicasSupervisadas }
    if (practica.isNotEmpty()) return EstadoPracticasPDF(
        "En prácticas", practica.joinToString(" · ") { it.nombre }, actuales, true
    )
    val inicio = e.asignaturas.any { it.codigo.trim() == practicasSupervisadas.first() && it.aprobo() }
    if (p.requisitoPracticasProfesionalesCumplido()) return EstadoPracticasPDF(
        "Prácticas aprobadas", "Ambas prácticas supervisadas están aprobadas.", actuales, true
    )
    if (p.requisitosInicioPracticasCompletos()) return EstadoPracticasPDF(
        "Apto para prácticas: Sí", "Cumple los requisitos con las asignaturas aprobadas.", actuales, inicio
    )

    // Solo la copia temporal recibe la nota mínima aprobatoria.
    val escenario = p.copy(estudiante = e.copy(asignaturas = e.asignaturas.map {
        if (it in actuales && !it.aprobo()) it.cambiarNota(3f) else it
    }))
    if (actuales.isNotEmpty() && escenario.requisitosInicioPracticasCompletos()) {
        return EstadoPracticasPDF("Candidato si aprueba el semestre",
            "Cumplirá los requisitos de prácticas si aprueba todas las asignaturas en curso.", actuales, inicio)
    }
    val pendientes = with(escenario) {
        buildList {
            if (!requisitosPracticasEtica()) add("Ética")
            if (!requisitosPracticasDiagnostico()) add("Evaluación y Diagnóstico")
            if (!requisitosPracticasFundamentacionI()) add("Fundamentación I")
            if (!requisitosPracticasFundamentacionII()) add("Fundamentación II")
            if (avanceLineasProfundizacion().size < 4) add("cubrir las cuatro líneas")
            if (!nivelesCompletosLineaSeleccionada()) add(
                if (e.linea in listOf("", "No", "Ninguna")) "elegir línea" else "completar la línea ${e.linea}"
            )
            if (creditosDeProfesionalizacion() < 27) add("alcanzar 27 créditos de profesionalización")
            if (estadosElectivasPensum().count { it } < 4) add("aprobar al menos cuatro electivas")
        }
    }
    val texto = if (actuales.isEmpty()) "Sin matrícula vigente identificada. Pendiente"
        else "Incluso si aprueba el semestre, quedaría pendiente"
    return EstadoPracticasPDF("Apto para prácticas: No", "$texto: ${pendientes.joinToString(", ")}.", actuales, inicio)
}
