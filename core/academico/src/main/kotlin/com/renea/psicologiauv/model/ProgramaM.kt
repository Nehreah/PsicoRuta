package com.renea.psicologiauv.model

import com.renea.psicologiauv.academico.sira.ReglaConstitucion

import com.renea.psicologiauv.academico.sira.ReglaEspanol

/**
 * Resultado de evaluar el avance de un estudiante en una línea de
 * profundización profesional.
 *
 * @property linea Nombre de la línea. Usa "Clínica/NeuroClínica" para
 *   agrupar esas dos, ya que son mutuamente excluyentes entre sí, pero
 *   cuentan como una sola línea.
 * @property opcion Cuál de las opciones de la línea fue la que se
 *   aprobó ("Clínica" o "NeuroClínica" en esa línea; igual a [linea] en
 *   las demás líneas, que no tienen opciones).
 * @property nivel Nivel más bajo que el estudiante ya aprobó en esa
 *   línea (I = 1, II = 2, III = 3).
 * @property asignatura Nombre de la asignatura aprobada que sustenta el
 *   nivel encontrado.
 */
data class AvanceLineaProfesional(
    val linea: String,
    val opcion: String,
    val nivel: Int,
    val asignatura: String
) {
    /**
     * Texto legible para mostrar en la UI: "Nivel I", "Nivel II", "Nivel III"
     * o "Nivel N" para valores fuera de rango.
     */
    fun textoNivel(): String = when (nivel) {
        1 -> "Nivel I"
        2 -> "Nivel II"
        3 -> "Nivel III"
        else -> "Nivel $nivel"
    }
}

/**
 * Datos derivados del estado de los idiomas del estudiante.
 * Se obtiene mediante [ProgramaM.datosIdiomas].
 */
data class DatosIdiomas(
    val idiomasICandidatas: List<Asignatura>,
    val idiomasIICandidatas: List<Asignatura>,
    val existeIdiomasI: Boolean,
    val existeIdiomasII: Boolean,
    val idiomasIAprobado: Boolean,
    val idiomasIIAprobado: Boolean
)

/**
 * Nombres de las asignaturas de idioma que cuentan para el requisito de
 * grado. La Universidad puede tener varios códigos distintos para un mismo
 * nivel (uno por cada idioma que el estudiante elija: inglés, francés,
 * etc.), así que en vez de mantener una lista fija de códigos, el
 * requisito se evalúa por el NOMBRE de la asignatura ("Idiomas I",
 * "Idiomas II"): basta con que exista, entre todas las asignaturas del
 * estudiante, alguna aprobada con ese nombre exacto, sin importar cuál
 * código tenga.
 */
val NOMBRES_IDIOMAS: Set<String> = setOf(
    "Idiomas I",
    "Idiomas II"
)


/** Consejo contextual que puede mostrar la interfaz del pensum. */
data class ConsejoPensum(
    val titulo: String,
    val texto: String
)

data class ProgramaM(
    val nombre: String = "Psicología",
    val codigo: Int = 3461,
    val facultad: String = "Psicología",
    val estudiante: Estudiante? = null,
    val ano: Int = 2026,
    val creditosFDI: Int = 74,
    val creditosFPCA: Int = 39,
    val creditosFII: Int = 55,
    val creditosCarrera: Int = 168,
    val creditosProfesionales: Int = 27,
    val creditosLinea: Int = 9,
    val creditosComplementarios: Int = 5
) {

    fun cambiarEstudiante(nuevoEstudiante: Estudiante): ProgramaM =
        copy(estudiante = nuevoEstudiante)

    // ========================================================================
    // PENSUM — ESTADO ACADÉMICO DERIVADO
    // ========================================================================

    /**
     * Créditos que pueden quedar pendientes para considerar completado cada
     * semestre. En el semestre 6 se permiten hasta 6 créditos pendientes;
     * en el 7 y el 8, hasta 9. En los demás no hay tolerancia.
     */
    private fun toleranciaCreditosSemestre(semestre: Int): Int = when (semestre) {
        6 -> 6
        7, 8 -> 9
        else -> 0
    }

    /**
     * Asignaturas que deben estar aprobadas obligatoriamente en los
     * semestres que tienen requisitos críticos, independientemente de la
     * tolerancia de créditos permitida en esos semestres.
     */
    private fun nombresAsignaturasObligatoriasSemestre(semestre: Int): Set<String> = when (semestre) {
        6 -> setOf(
            "Ética del Ejercicio Profesional"
        )
        7 -> setOf(
            "Psicopatología",
            "Práctica de Fundamentación Profesional I",
            "Seminario de Trabajo de Grado I"
        )
        8 -> setOf(
            "Evaluación y Diagnóstico",
            "Seminario de Trabajo de Grado II",
            "Práctica de Fundamentación Profesional II"
        )
        else -> emptySet()
    }

    /**
     * Normaliza nombres para que pequeñas diferencias de mayúsculas, tildes
     * o espacios no impidan reconocer una asignatura obligatoria.
     */
    private fun normalizarNombreAsignatura(nombre: String): String =
        java.text.Normalizer.normalize(nombre.trim(), java.text.Normalizer.Form.NFD)
            .replace("\\p{Mn}+".toRegex(), "")
            .replace(Regex("\\s+"), " ")
            .lowercase()

    /**
     * Comprueba que todas las asignaturas críticas del semestre estén
     * aprobadas. La tolerancia de créditos NO aplica a estas asignaturas.
     */
    private fun asignaturasObligatoriasAprobadas(semestre: Int): Boolean {
        val obligatorias = nombresAsignaturasObligatoriasSemestre(semestre)
            .map(::normalizarNombreAsignatura)
            .toSet()

        if (obligatorias.isEmpty()) return true

        val materiasDelSemestre = asignaturasPorSemestre()[semestre].orEmpty()
        return obligatorias.all { nombreObligatorio ->
            materiasDelSemestre.any { materia ->
                normalizarNombreAsignatura(materia.nombre) == nombreObligatorio && materia.aprobo()
            }
        }
    }

    /** Asignaturas del plan agrupadas por semestre. */
    fun asignaturasPorSemestre(): Map<Int, List<Asignatura>> =
        estudiante?.asignaturas
            .orEmpty()
            .filter { it.semestre > 0 && it.semestre != 99 && !it.esIdioma() }
            .groupBy { it.semestre }

    /** Semestres que realmente existen en los datos del estudiante. */
    fun semestresDelPlan(): List<Int> {
        val porSemestre = asignaturasPorSemestre()
        val ultimoIdioma = (estudiante?.asignaturas.orEmpty() + estudiante?.historialIdiomasSira.orEmpty())
            .filter { it.esIdioma() && it.semestre > 0 && it.semestre != 99 && it.codigo.isNotBlank() }
            .maxOfOrNull { it.semestre } ?: 0
        return (1..maxOf(10, porSemestre.keys.maxOrNull() ?: 0, estudiante?.semestreSiraMaximo ?: 0, ultimoIdioma)).toList()
    }

    /**
     * Asignaturas que realmente deben contar para determinar si un semestre
     * está completado. Las electivas complementarias y las extracurriculares
     * se excluyen; las electivas profesionales sí cuentan.
     */
    private fun asignaturasContablesDelSemestre(semestre: Int): List<Asignatura> =
        asignaturasPorSemestre()[semestre]
            .orEmpty()
            .filterNot {
                it.componente.contains("Electiva complementaria", ignoreCase = true) ||
                        it.componente.contains("Extracurricular", ignoreCase = true) ||
                        it.area.contains("Extracurricular", ignoreCase = true)
            }

    /**
     * Créditos pendientes de las asignaturas que sí cuentan para el estado
     * del semestre. Una asignatura pendiente aporta todos sus créditos.
     */
    fun creditosPendientesSemestre(semestre: Int): Int =
        asignaturasContablesDelSemestre(semestre)
            .filterNot { it.aprobo() }
            .sumOf { it.creditos }

    /**
     * Verdadero cuando el semestre cumple la regla académica definida para
     * el pensum:
     *
     * - Semestres 1-5, 9 y 10: deben estar aprobadas todas las asignaturas
     *   asignadas que cuentan (las electivas complementarias no cuentan).
     * - Semestre 6: se permiten hasta 6 créditos pendientes.
     * - Semestres 7 y 8: se permiten hasta 9 créditos pendientes.
     */
    fun semestreCompletadoAutomatico(semestre: Int): Boolean {
        val materias = asignaturasContablesDelSemestre(semestre)
        if (materias.isEmpty()) return false

        // Primero se deben cumplir siempre las asignaturas críticas de los
        // semestres 6, 7 y 8. La tolerancia de créditos no puede usarse para
        // omitir ninguna de ellas.
        if (!asignaturasObligatoriasAprobadas(semestre)) return false

        val creditosPendientes = materias
            .filterNot { it.aprobo() }
            .sumOf { it.creditos }

        return creditosPendientes <= toleranciaCreditosSemestre(semestre)
    }

    /** Corrección manual del estado del semestre (null = se usa el cálculo automático). */
    fun estadoSemestreManual(semestre: Int): Boolean? =
        estudiante?.semestresManuales?.get(semestre)

    /**
     * Estado final del semestre: si el estudiante lo corrigió a mano se
     * respeta esa decisión; si no, se aplica la regla automática.
     */
    fun semestreCompletado(semestre: Int): Boolean =
        estadoSemestreManual(semestre) ?: semestreCompletadoAutomatico(semestre)

    /** Total de asignaturas asignadas a un semestre. */
    fun totalAsignaturasSemestre(semestre: Int): Int =
        asignaturasPorSemestre()[semestre].orEmpty().size

    /** Asignaturas del semestre que ya tienen nota o marca especial. */
    fun asignaturasCursadasSemestre(semestre: Int): Int =
        asignaturasPorSemestre()[semestre].orEmpty()
            .count { it.nota > 0f || it.notaEspecial != null }

    /** Créditos totales del semestre. */
    fun creditosTotalesSemestre(semestre: Int): Int =
        asignaturasPorSemestre()[semestre].orEmpty().sumOf { it.creditos }

    /** Matrícula real si existe, total previsto si todavía no se ha cursado. */
    fun creditosEncabezadoSemestre(semestre: Int): Int {
        val perfil = estudiante ?: return 0
        perfil.creditosMatriculadosSira[semestre]?.let { return it }
        val materias = perfil.asignaturas.filter { it.semestre == semestre && semestre > 0 && semestre != 99 }
        val matricula = perfil.matriculaSira?.keys?.map { it.trim().uppercase() }?.toSet()
        val semestreMatricula = perfil.semestreSiraMaximo.takeIf { it > 0 } ?: semestreEnCurso()
        val registradas = materias.filter { materia ->
            !materia.sinNota() || if (matricula != null) {
                semestre == semestreMatricula && materia.codigo.trim().uppercase() in matricula
            } else materia.grupo.isNotBlank()
        }
        val iniciado = registradas.isNotEmpty() || semestre <= perfil.semestreSiraMaximo ||
            estadoSemestreManual(semestre) == true
        return (if (iniciado) registradas else materias).sumOf { it.creditos }
    }

    /** Créditos aprobados del semestre. */
    fun creditosAprobadosSemestre(semestre: Int): Int =
        asignaturasPorSemestre()[semestre].orEmpty().filter { it.aprobo() }.sumOf { it.creditos }

    /**
     * Semestre en el que se encuentra el estudiante: el inmediatamente
     * siguiente al ÚLTIMO semestre completado. Si no ha completado ninguno,
     * está en el semestre 1. Nunca supera el último semestre del plan (10, o
     * 11 si el estudiante tiene materias en ese semestre).
     *
     * Con este valor se abre la pantalla de Pensum y se elige el consejo que
     * se muestra en el inicio.
     */
    fun semestreEnCurso(): Int {
        val semestres = semestresDelPlan()
        val ultimoCompletado = semestres.lastOrNull { semestreCompletado(it) }
            ?: return semestres.firstOrNull() ?: 1
        return (ultimoCompletado + 1).coerceAtMost(semestres.lastOrNull() ?: ultimoCompletado)
    }

    /**
     * Requisitos para iniciar el proceso de Trabajo de Grado (Resolución
     * 60-2019, Art. 5): haber aprobado cinco asignaturas previas. Se
     * identifican por palabras clave del nombre, sin importar mayúsculas ni
     * tildes, para tolerar pequeñas diferencias en cómo vienen nombradas.
     * Devuelve pares (nombre a mostrar, aprobada).
     */
    fun requisitosInicioTrabajoGrado(): List<Pair<String, Boolean>> {
        val asignaturas = estudiante?.asignaturas.orEmpty()

        fun normalizar(texto: String): String =
            java.text.Normalizer.normalize(texto, java.text.Normalizer.Form.NFD)
                .replace(Regex("\\p{Mn}+"), "")
                .lowercase()

        fun aprobada(vararg claves: String): Boolean =
            asignaturas.any { asignatura ->
                val nombre = normalizar(asignatura.nombre)
                claves.all { nombre.contains(it) } && asignatura.aprobo()
            }

        return listOf(
            "Metodología de la Investigación I" to aprobada("metodolog", "cualitativ"),
            "Metodología de la Investigación II" to aprobada("metodolog", "cuantitativ"),
            "Estrategias de Análisis de Datos Cualitativos" to aprobada("estrategias", "datos"),
            "Estadística" to aprobada("estadistic"),
            "Diseño de Instrumentos de Medición en Psicología" to aprobada("instrumentos", "medicion")
        )
    }

    /** Consejo contextual para mostrar debajo del héroe del semestre. */
    fun consejoPensum(semestre: Int): ConsejoPensum = when (semestre) {
        1 -> ConsejoPensum(
            titulo = "Semestre 1:",
            texto = "Si no obtuviste buen puntaje en inglés durante el icfes debes cursar 2 niveles de idioma extranjero: Inglés, alemán, etc."
        )
        2 -> ConsejoPensum(
            titulo = "Semestre 2:",
            texto = "Lo mejor es ver Deporte Formativo y constitución política en tus primeros semestres."
        )
        3 -> ConsejoPensum(
            titulo = "Semestre 3:",
            texto = "Durante tus primeros semestres, matricula 2 electivas complementarias como baile, teatro, investigación, etc."
        )
        4 -> ConsejoPensum(
            titulo = "Semestre 4:",
            texto = "Los semilleros y grupos de investigación son una buena opción para ampliar tu formación profesional"
        )
        5 -> ConsejoPensum(
            titulo = "Semestre 5:",
            texto = "Matricula 2 electivas profesionales, una de ellas debe ser Problemas del Individuo en la Sociedad."
        )
        6 -> ConsejoPensum(
            titulo = "Semestre 6:",
            texto = "Lo mejor es que aproveches este semestre para ver el primer nivel de las 4 líneas profesionales."
        )
        7 -> ConsejoPensum(
            titulo = "Semestre 7:",
            texto = "Continua tu progreso en la línea que deseas hacer practicas profesionales y matricula al menos otras dos líneas."
        )
        8 -> ConsejoPensum(
            titulo = "Semestre 8:",
            texto = "Termina tu línea de prácticas y revisa tus requisitos faltantes para aplicar a las prácticas profesionales."
        )
        9 -> ConsejoPensum(
            titulo = "Semestre 9:",
            texto = "Elige un director de trabajo de grado e inicia tu ciclo de trabajo de grado, el cual dura mínimo un año y máximo 2-3. En caso de interrumpir un semestre, el ciclo se reinicia."
        )
        10 -> ConsejoPensum(
            titulo = "Semestre 10:",
            texto = "No lo olvides, cancelar trabajo de grado un semestre obliga a repetir el ciclo desde el principio."
        )
        else -> ConsejoPensum(
            titulo = "Semestre $semestre:",
            texto = "Si pierdes continuación de trabajo de grado I puedes matricular continuación de trabajo de grado II. Si interrumpes el ciclo, se reinicia tu proceso"
        )
    }

    // ========================================================================
    // PROMEDIOS
    // ========================================================================

    fun promedioSemestre(semestre: Int): Float =
        com.renea.psicologiauv.academico.calcularPromedioPonderado(
            estudiante?.asignaturas?.filter { it.semestre == semestre }.orEmpty()
        )

    fun promedioGeneral(): Float =
        com.renea.psicologiauv.academico.calcularPromedioPonderado(
            estudiante?.asignaturas.orEmpty()
        )


    // ========================================================================
    // CRÉDITOS POR ÁREA
    // ========================================================================

    /**
     * Devuelve la asignatura complementaria asociada al crédito visual
     * seleccionado en Pensum. Si una asignatura aporta varios créditos,
     * ocupa varios segmentos y todos abren la misma asignatura.
     * El código 402226M es un caso especial: si está aprobada completa
     * los cinco créditos, por lo que cualquiera de los cinco segmentos
     * apunta a ella.
     */
    fun asignaturaComplementariaParaCredito(indiceCredito: Int): Asignatura? {
        if (indiceCredito !in 0 until creditosComplementarios) return null

        val asigs = estudiante?.asignaturas.orEmpty()
        val especial = asigs.find { it.codigo.trim() == "402226M" }
        if (especial?.aprobo() == true) return especial

        var acumulado = 0
        asigs
            .filter {
                (it.area == "Complementario" || it.complementaria) &&
                        it.codigo.trim() != "402226M" &&
                        it.aprobo()
            }
            .forEach { materia ->
                val siguiente = acumulado + materia.creditos
                if (indiceCredito in acumulado until siguiente) return materia
                acumulado = siguiente
            }

        return null
    }

    fun creditosComplementariosAprobados(): Int {
        val asigs = estudiante?.asignaturas.orEmpty()
        val materia402226M = asigs.find { it.codigo.trim() == "402226M" }
        val manualesAprobados = asigs
            .filter { (it.area == "Complementario" || it.complementaria) && it.codigo.trim() != "402226M" && it.aprobo() }
            .sumOf { it.creditos }

        return when {
            materia402226M != null && materia402226M.aprobo() -> creditosComplementarios
            else -> manualesAprobados.coerceAtMost(creditosComplementarios)
        }
    }

    private fun esMateriaEspanol(asignatura: Asignatura): Boolean {
        val codigo = asignatura.codigo.trim()
        val nombre = asignatura.nombre.trim()
        return codigo.equals(ReglaEspanol.CODIGO_ESPANOL_SIRA, ignoreCase = true) ||
                codigo.equals(ReglaEspanol.CODIGO_CULTURA_ESCRITA, ignoreCase = true) ||
                nombre.equals(ReglaEspanol.NOMBRE_ESPANOL, ignoreCase = true) ||
                nombre.contains("Español", ignoreCase = true) ||
                nombre.contains("Cultura Escrita", ignoreCase = true)
    }

    fun creditosFDIAprobados(): Int =
        estudiante?.asignaturas
            ?.filter { it.area == "Fundamentación Disciplinar e Interdisciplinar" && it.aprobo() }
            .orEmpty()
            .sumOf {
                if (esMateriaEspanol(it)) maxOf(it.creditos, ReglaEspanol.CREDITOS_CULTURA_ESCRITA)
                else it.creditos
            }
            .coerceAtMost(creditosFDI)


    fun creditosFPCAAprobados(): Int =
        estudiante?.asignaturas
            ?.filter { it.area == "Formación Profesional en Campos de Aplicación" && it.aprobo() }
            .orEmpty()
            .sumOf { it.creditos }
            .coerceAtMost(creditosFPCA)

    fun creditosFIIAprobados(): Int {
        val regularFII = estudiante?.asignaturas
            ?.filter {
                it.area == "Formación en investigación e Intervención" &&
                        it.codigo.trim() != "402226M" &&
                        it.aprobo()
            }
            .orEmpty()
            .sumOf { it.creditos }

        val compCreditos = creditosComplementariosAprobados()
        return (regularFII + compCreditos).coerceAtMost(creditosFII)
    }

    /** Total de créditos que cuentan hacia los 168 de carrera. */
    fun creditosQueSirvenParaCarrera(): Int =
        (creditosFDIAprobados() + creditosFPCAAprobados() + creditosFIIAprobados())
            .coerceAtMost(creditosCarrera)

    /** Créditos que le faltan al estudiante para completar la carrera. */
    fun creditosFaltantesCarrera(): Int =
        (creditosCarrera - creditosQueSirvenParaCarrera()).coerceAtLeast(0)

    // ========================================================================
    // AVANCE
    // ========================================================================

    fun avanceAreas(): Map<String, Float> {
        val avanceAreas = mutableMapOf<String, Float>()
        avanceAreas["Fundamentación Disciplinar e Interdisciplinar"] =
            (creditosFDIAprobados().toFloat() / creditosFDI.toFloat() * 100f).coerceIn(0f, 100f)
        avanceAreas["Formación Profesional en Campos de Aplicación"] =
            (creditosFPCAAprobados().toFloat() / creditosFPCA.toFloat() * 100f).coerceIn(0f, 100f)
        avanceAreas["Formación en investigación e Intervención"] =
            (creditosFIIAprobados().toFloat() / creditosFII.toFloat() * 100f).coerceIn(0f, 100f)
        return avanceAreas
    }

    /** Porcentaje de avance total de la carrera (0–100). */
    fun avanceCarrera(): Float {
        return (creditosQueSirvenParaCarrera().toFloat() / creditosCarrera.toFloat() * 100f)
            .coerceIn(0f, 100f)
    }

    fun resumenAvance(): com.renea.psicologiauv.academico.ResumenAvance {
        val fdi = creditosFDIAprobados()
        val fpca = creditosFPCAAprobados()
        val fii = creditosFIIAprobados()
        val total = (fdi + fpca + fii).coerceAtMost(creditosCarrera)
        val faltantes = (creditosCarrera - total).coerceAtLeast(0)
        val porcentaje = (total.toFloat() / creditosCarrera.toFloat() * 100f).coerceIn(0f, 100f)
        val porArea = mapOf(
            "Fundamentación Disciplinar e Interdisciplinar" to (fdi.toFloat() / creditosFDI.toFloat() * 100f).coerceIn(0f, 100f),
            "Formación Profesional en Campos de Aplicación" to (fpca.toFloat() / creditosFPCA.toFloat() * 100f).coerceIn(0f, 100f),
            "Formación en investigación e Intervención" to (fii.toFloat() / creditosFII.toFloat() * 100f).coerceIn(0f, 100f)
        )
        return com.renea.psicologiauv.academico.ResumenAvance(
            creditosFDI = fdi,
            creditosFPCA = fpca,
            creditosFII = fii,
            creditosAprobados = total,
            creditosCarrera = creditosCarrera,
            creditosFaltantes = faltantes,
            porcentajeCarrera = porcentaje,
            avancePorArea = porArea,
            promedioGeneral = promedioGeneral(),
            cumpleGrado = cumpleRequisitosGrado()
        )
    }


    // ========================================================================
    // ASIGNATURAS — CONSULTAS GENÉRICAS
    // ========================================================================

    /**
     * Lista de áreas distintas que tiene el estudiante, ordenadas alfabéticamente.
     * Útil para construir filtros en la UI del pensum.
     */
    fun areasDelEstudiante(): List<String> =
        estudiante?.asignaturas
            .orEmpty()
            .map { it.area }
            .distinct()
            .sorted()

    /**
     * Asignaturas del estudiante filtradas por área y/o estado de aprobación.
     * - [filtroArea] null = sin filtro de área.
     * - [soloAprobadas] null = sin filtro; true = solo aprobadas; false = solo no aprobadas.
     */
    fun asignaturasFiltradas(
        filtroArea: String? = null,
        soloAprobadas: Boolean? = null
    ): List<Asignatura> =
        estudiante?.asignaturas.orEmpty().filter { materia ->
            val cumpleArea = filtroArea == null || materia.area == filtroArea
            val cumpleEstado = soloAprobadas == null || materia.aprobo() == soloAprobadas
            cumpleArea && cumpleEstado
        }


    /** Proyección de la matriz: no alimenta los cálculos ni modifica el perfil. */
    fun asignaturasVisualesPensum(filtroArea: String? = null, soloAprobadas: Boolean? = null): List<Asignatura> {
        val perfil = estudiante ?: return emptyList()
        fun clave(m: Asignatura) = m.semestre to m.codigo.trim().uppercase()
        fun visible(m: Asignatura) = m.semestre > 0 && m.semestre != 99 && (!m.esIdioma() || m.codigo.isNotBlank())
        val reales = perfil.asignaturas.filter(::visible)
        val historial = perfil.historialIdiomasSira.filter { it.esIdioma() && visible(it) }.distinctBy(::clave)
        val porClave = historial.associateBy(::clave)
        val cursos = reales.filter { it.esIdioma() }.distinctBy(::clave).map { materia ->
            val fila = porClave[clave(materia)]
            // Una repetición en curso puede conservar la nota de la tentativa anterior
            // en el registro académico. Para la matriz se muestra el intento de SIRA.
            if (fila != null && fila.sinNota() && !materia.sinNota() && historial.any {
                    it.codigo.equals(materia.codigo, true) && it.semestre < materia.semestre
                }) fila else materia
        }
        val clavesReales = cursos.map(::clave).toSet()
        val filas = reales.filterNot { it.esIdioma() } + cursos + historial.filter { clave(it) !in clavesReales }
        return filas.filter { (filtroArea == null || it.area == filtroArea) &&
            (soloAprobadas == null || it.aprobo() == soloAprobadas) }
    }

    /** Las filas de solo lectura no se editan por código: podrían ser intentos anteriores. */
    fun esIdiomaHistoricoPensum(materia: Asignatura): Boolean = materia.esIdioma() &&
        estudiante?.asignaturas.orEmpty().none { it === materia }

    // ========================================================================
    // IDIOMAS
    // ========================================================================

    /**
     * Devuelve toda la información derivada del estado de los idiomas del
     * estudiante. Centraliza la lógica que antes vivía en PantallaAvance.
     */
    fun datosIdiomas(): DatosIdiomas {
        val asignaturas = estudiante?.asignaturas.orEmpty()
        val candidatasI = asignaturas.filter { it.nivelIdiomaReal() == 1 }
        val candidatasII = asignaturas.filter { it.nivelIdiomaReal() == 2 }
        return DatosIdiomas(
            idiomasICandidatas = candidatasI,
            idiomasIICandidatas = candidatasII,
            existeIdiomasI = candidatasI.isNotEmpty(),
            existeIdiomasII = candidatasII.isNotEmpty(),
            idiomasIAprobado = candidatasI.any { it.aprobo() },
            idiomasIIAprobado = candidatasII.any { it.aprobo() }
        )
    }

    /**
     * De una lista de candidatas para un mismo nivel de idioma, elige la más
     * relevante para mostrar en la UI: primero la aprobada, luego la que tiene
     * alguna nota, luego cualquiera.
     */
    fun materiaIdiomaActiva(candidatas: List<Asignatura>): Asignatura? =
        candidatas.firstOrNull { it.aprobo() }
            ?: candidatas.firstOrNull { it.nota > 0f || it.notaEspecial != null }
            ?: candidatas.firstOrNull()

    fun cursosInglesAprobados(): Set<String> {
        val datos = datosIdiomas()
        return buildSet {
            if (datos.idiomasIAprobado) add("Idiomas I")
            if (datos.idiomasIIAprobado) add("Idiomas II")
        }
    }

    // ========================================================================
    // LÍNEAS PROFESIONALES
    // ========================================================================

    /**
     * Créditos aprobados en una línea profesional específica.
     */
    fun creditosLineaProfesional(linea: String): Int =
        estudiante?.asignaturas.orEmpty()
            .filter { it.lineaProfesional == linea && it.aprobo() }
            .sumOf { it.creditos }

    /**
     * Asignaturas que pertenecen a una línea profesional específica,
     * independientemente de si están aprobadas o no.
     */
    fun asignaturasDeLinea(linea: String?): List<Asignatura> =
        if (linea == null) emptyList()
        else estudiante?.asignaturas.orEmpty().filter { it.lineaProfesional == linea }

    fun creditosDeProfesionalizacion(): Int {
        val suma = estudiante?.asignaturas
            .orEmpty()
            .filter { it.lineaProfesional != "No" && it.aprobo() }
            .sumOf { it.creditos }
        return suma.coerceAtLeast(0)
    }

    /**
     * Líneas profesionales (Social, Organizacional, Educativa,
     * Clínica/NeuroClínica) en las que el estudiante NO ha aprobado
     * todavía ninguna asignatura.
     */
    fun lineasProfesionalesFaltantes(): List<String> {
        val estudiante = estudiante ?: return listOf("Social", "Organizacional", "Educativa", "Clínica/NeuroClínica")
        val gruposLinea = listOf("Social", "Organizacional", "Educativa", "Clínica/NeuroClínica")

        val lineasCursadas = estudiante.asignaturas
            .filter { it.aprobo() }
            .map { it.lineaProfesional }
            .distinct()
            .toMutableSet()

        // Clínica y NeuroClínica cuentan como una sola línea
        if (lineasCursadas.contains("Clínica") || lineasCursadas.contains("NeuroClínica")) {
            lineasCursadas.remove("Clínica")
            lineasCursadas.remove("NeuroClínica")
            lineasCursadas.add("Clínica/NeuroClínica")
        }

        return gruposLinea.filter { it !in lineasCursadas }
    }

    /** Verdadero si el estudiante cursó al menos un nivel de cada línea. */
    fun todasLasLineasCursadas(): Boolean = lineasProfesionalesFaltantes().isEmpty()

    /**
     * Evalúa, línea por línea de profundización profesional, si el
     * estudiante ya aprobó al menos un nivel (I, II o III).
     */
    fun avanceLineasProfundizacion(): Map<String, AvanceLineaProfesional> {
        val asignaturas = estudiante?.asignaturas.orEmpty()
        val lineas = listOf(
            "Clínica/NeuroClínica" to listOf("Clínica", "NeuroClínica"),
            "Social" to listOf("Social"),
            "Educativa" to listOf("Educativa"),
            "Organizacional" to listOf("Organizacional")
        )

        val resultado = mutableMapOf<String, AvanceLineaProfesional>()

        for ((nombreLinea, opciones) in lineas) {
            var encontrada = false
            for (nivel in 1..3) {
                if (encontrada) break
                for (opcion in opciones) {
                    val materia = asignaturas.firstOrNull {
                        it.lineaProfesional == opcion &&
                                it.aprobo() &&
                                nivelDeAsignatura(it.nombre) == nivel
                    }
                    if (materia != null) {
                        resultado[nombreLinea] = AvanceLineaProfesional(
                            linea = nombreLinea,
                            opcion = opcion,
                            nivel = nivel,
                            asignatura = materia.nombre
                        )
                        encontrada = true
                        break
                    }
                }
            }
        }

        return resultado
    }

    /** Extrae el nivel (I=1, II=2, III=3) del nombre de la asignatura. */
    private fun nivelDeAsignatura(nombre: String): Int? {
        val texto = nombre.trim()
        return when {
            texto.endsWith("III") -> 3
            texto.endsWith("II") -> 2
            texto.endsWith("I") -> 1
            else -> null
        }
    }

    // ========================================================================
    // REQUISITOS PARA PRÁCTICAS
    // ========================================================================


    fun requisitosPracticasLinea(): Boolean {
        val sumaLinea = estudiante?.asignaturas
            ?.filter { (it.lineaProfesional == estudiante?.linea) && it.aprobo() }
            .orEmpty()
            .sumOf { it.creditos }
        return sumaLinea >= creditosLinea
    }

    fun requisitosPracticasEtica(): Boolean =
        estudiante?.asignaturas.orEmpty()
            .any { it.codigo == "402203M" && it.aprobo() }

    fun requisitosPracticasDiagnostico(): Boolean =
        estudiante?.asignaturas.orEmpty()
            .any { it.codigo == "402204M" && it.aprobo() }

    fun requisitosPracticasFundamentacionI(): Boolean =
        estudiante?.asignaturas.orEmpty()
            .any { it.codigo == "402212M" && it.aprobo() }

    fun requisitosPracticasFundamentacionII(): Boolean =
        estudiante?.asignaturas.orEmpty()
            .any { it.codigo == "402221M" && it.aprobo() }

    /**
     * Cuenta cuántos de los 8 requisitos de prácticas profesionales están
     * cumplidos: 4 asignaturas obligatorias + 4 líneas de profundización.
     * Las electivas se evalúan por separado en su propio banner de estado.
     */
    fun contarRequisitosAprobadosPracticas(): Int {
        val avanceLineas = avanceLineasProfundizacion()
        return listOf(
            requisitosPracticasEtica(),
            requisitosPracticasDiagnostico(),
            requisitosPracticasFundamentacionI(),
            requisitosPracticasFundamentacionII(),
            avanceLineas.containsKey("Social"),
            avanceLineas.containsKey("Organizacional"),
            avanceLineas.containsKey("Educativa"),
            avanceLineas.containsKey("Clínica/NeuroClínica")
        ).count { it }
    }

    /** La línea elegida en configuración debe tener aprobados sus niveles I, II y III. */
    fun nivelesCompletosLineaSeleccionada(lineaSeleccionada: String? = estudiante?.linea): Boolean {
        val lineaElegida = lineaSeleccionada?.takeIf { it.isNotBlank() && it != "No" && it != "Ninguna" }
            ?: return false
        // En prácticas, Clínica y NeuroClínica son líneas independientes.
        // La equivalencia Clínica/NeuroClínica solo aplica al cómputo de
        // líneas profesionales, no a la candidatura de prácticas.
        val opcionesLinea = setOf(lineaElegida)
        val nivelesAprobados = estudiante?.asignaturas.orEmpty()
            .filter { it.lineaProfesional in opcionesLinea && it.aprobo() }
            .mapNotNull { nivelDeAsignatura(it.nombre) }
            .toSet()
        return (1..3).all { it in nivelesAprobados }
    }

    /** Criterios completos que habilitan el botón de inicio de prácticas. */
    fun requisitosInicioPracticasCompletos(lineaSeleccionada: String? = estudiante?.linea): Boolean =
        contarRequisitosAprobadosPracticas() == 8 &&
            creditosDeProfesionalizacion() >= 27 &&
            estadosElectivasPensum().count { it } >= 4 &&
            nivelesCompletosLineaSeleccionada(lineaSeleccionada)

    // ========================================================================
    // ELECTIVAS
    // ========================================================================

    fun creditoselectivasComplementarias(): Int =
        estudiante?.asignaturas.orEmpty()
            .filter { it.aprobo() && it.componente.contains("Electiva complementaria", ignoreCase = true) &&
                !ReglaConstitucion.esReservada(it.codigo, it.nombre) }
            .sumOf { it.creditos }

    fun creditoselectivasProfesionales(): Int =
        estudiante?.asignaturas.orEmpty()
            .filter { it.aprobo() && it.componente.contains("Electiva profesional", ignoreCase = true) }
            .sumOf { it.creditos }

    fun requisitoElectivas(): Boolean =
        creditoselectivasProfesionales() + creditoselectivasComplementarias() >= 12

    /**
     * Estado de las dos electivas complementarias que aparecen como
     * espacios independientes en el pensum (códigos 1 y 2).
     */
    fun estadosElectivasComplementarias(): List<Boolean> {
        val slots = electivasComplementarias()
        return (0 until 2).map { i -> slots.getOrNull(i)?.let { it.aprobo() && !ReglaConstitucion.esReservada(it.codigo, it.nombre) } == true }
    }

    /**
     * Electiva Complementaria I y II, por posición: empiezan con los códigos
     * provisionales "1" y "2", pero al sincronizar una asignatura del PDF el
     * espacio pasa a tener el código real.
     */
    fun electivasComplementarias(): List<Asignatura> =
        estudiante?.asignaturas.orEmpty()
            .filter { it.componente.equals("Electiva complementaria", ignoreCase = true) }
            .take(2)

    /**
     * Estado de Electiva Profesional II, III y IV.
     *
     * Estos tres espacios empiezan con los códigos provisionales "3", "4" y
     * "5", pero al importar el PDF cada uno pasa a tener el código real de la
     * electiva cursada. Por eso se identifican por posición: son las
     * asignaturas de componente "Electiva profesional" (sin contar la
     * Electiva Profesional I, 402197M), en el orden de la lista.
     */
    fun estadosElectivasProfesionalesIIIII(): List<Boolean> {
        val slots = electivasProfesionalesIIaIV()
        return (0 until 3).map { i -> slots.getOrNull(i)?.aprobo() == true }
    }

    /** Asignaturas que ocupan Electiva Profesional II, III y IV, en orden. */
    fun electivasProfesionalesIIaIV(): List<Asignatura> =
        estudiante?.asignaturas.orEmpty()
            .filter {
                it.componente.equals("Electiva profesional", ignoreCase = true) &&
                        it.codigo.trim() != "402197M"
            }
            .take(3)

    /**
     * Estado completo de las seis posiciones de electivas que muestra el
     * Pensum: complementarias I-II y profesionales I-IV.
     */
    fun estadosElectivasPensum(): List<Boolean> =
        listOf(
            *estadosElectivasComplementarias().toTypedArray(),
            estudiante?.asignaturas.orEmpty()
                .find { it.codigo.trim() == "402197M" }
                ?.aprobo() == true,
            *estadosElectivasProfesionalesIIIII().toTypedArray()
        )

    /** Electivas que aparecen como materias del semestre 0 en el Pensum. */
    fun materiasElectivasPensum(): List<Asignatura> =
        estudiante?.asignaturas.orEmpty().filter { it.semestre == 0 }

    // ========================================================================
    // REQUISITOS PARA GRADO
    // ========================================================================

    /**
     * Verdadero si el estudiante ya aprobó las dos Prácticas
     * Profesionales Supervisadas (I y II).
     */
    fun requisitoPracticasProfesionalesCumplido(): Boolean {
        val codigos = listOf("402222M", "402224M")
        val aprobados = estudiante?.asignaturas
            ?.filter { it.codigo in codigos && it.aprobo() }
            ?.map { it.codigo }
            ?.toSet()
            .orEmpty()
        return codigos.all { it in aprobados }
    }

    /** Verdadero si el estudiante ya cursó los 168 créditos de la carrera. */
    fun requisitoCreditosCarreraCumplido(): Boolean =
        creditosQueSirvenParaCarrera() >= creditosCarrera

    /**
     * Verdadero si el estudiante ya aprobó las dos partes del Trabajo
     * de Grado (I y II).
     */
    fun requisitoTrabajoDeGradoCumplido(): Boolean {
        val codigos = listOf("402223M", "402225M")
        val aprobados = estudiante?.asignaturas
            ?.filter { it.codigo in codigos && it.aprobo() }
            ?.map { it.codigo }
            ?.toSet()
            .orEmpty()
        return codigos.all { it in aprobados }
    }

    /** Verdadero si el estudiante ya completó los 5 créditos complementarios. */
    fun requisitoCreditosComplementariosCumplido(): Boolean =
        creditosComplementariosAprobados() >= creditosComplementarios

    /**
     * Verdadero si el estudiante ya aprobó todos los niveles de
     * [NOMBRES_IDIOMAS] (Idiomas I e Idiomas II).
     */
    fun requisitoInglesCumplido(): Boolean =
        cursosInglesAprobados().size >= NOMBRES_IDIOMAS.size

    /**
     * Verdadero solo si el estudiante cumple TODOS los requisitos de
     * grado: prácticas profesionales, 168 créditos, trabajo de grado,
     * créditos complementarios e inglés.
     */
    fun cumpleRequisitosGrado(): Boolean =
        requisitoPracticasProfesionalesCumplido() &&
                requisitoCreditosCarreraCumplido() &&
                requisitoTrabajoDeGradoCumplido() &&
                requisitoCreditosComplementariosCumplido() &&
                requisitoInglesCumplido()
}
