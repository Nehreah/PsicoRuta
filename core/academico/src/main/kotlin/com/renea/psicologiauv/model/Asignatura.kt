package com.renea.psicologiauv.model

import kotlinx.serialization.Serializable

@Serializable
data class Asignatura (
    val nombre: String,
    val codigo: String,
    val semestre: Int,
    val creditos: Int,
    val lineaProfesional: String,
    val componente: String,
    val area: String,
    val nota: Float = 0f,
    val notaEspecial: String? = null,
    val complementaria: Boolean = false,
    // Grupo matriculado según el tabulado SIRA; se usa internamente para filtrar el horario.
    val grupo: String = "",
    val nivelIdioma: Int? = null
    /**
     * Marca especial del tabulado cuando la materia no tiene nota numérica
     * (por ejemplo "C.U", "E.X", "A.P"). Si es distinta de null, la materia
     * se considera aprobada (ver [aprobo]) aunque [nota] sea 0, pero NO debe
     * incluirse en el cálculo de promedios: eso lo controla ProgramaM
     * filtrando explícitamente por este campo.
     */
)  {
    fun cambiarNota(nuevaNota: Float): Asignatura =
        when {
            // Ingresar 0 reinicia la materia: borra la nota numérica y
            // cualquier marca especial (C.U, E.X, A.P), dejándola como si
            // no se hubiera cursado.
            nuevaNota == 0f -> copy(nota = 0f, notaEspecial = null)
            nuevaNota > 0f && nuevaNota <= 5f -> copy(nota = nuevaNota, notaEspecial = null)
            else -> this
        }


    /**
     * Registra que la materia fue aprobada mediante una marca especial del
     * tabulado (sin nota numérica), por ejemplo "C.U", "E.X" o "A.P".
     * Deja [nota] en 0 porque no existe una calificación numérica real.
     */
    fun cambiarNotaEspecial(marca: String): Asignatura =
        if (marca.isNotBlank()) copy(nota = 0f, notaEspecial = marca)
        else
            this
    fun cambiarSemestre(nuevoSemestre: Int): Asignatura =
        if(nuevoSemestre >= -1 && nuevoSemestre != 99) copy(semestre = nuevoSemestre)
        else
            this

    fun permiteCambiarNombre(): Boolean =
        componente == "Electiva complementaria" || componente == "Electiva profesional" || componente == "Idioma"

    fun permiteCambiarCodigo(): Boolean = permiteCambiarNombre() || componente == "Idioma"

    fun cambiarNombre(nuevoNombre: String): Asignatura =
        if (permiteCambiarNombre()) copy(nombre = nuevoNombre) else this

    fun cambiarCodigo(nuevoCodigo: String): Asignatura =
        if (permiteCambiarCodigo()) copy(codigo = nuevoCodigo) else this

    fun cambiarCreditos(nuevosCreditos: Int): Asignatura =
        if (nuevosCreditos >= 0) copy(creditos = nuevosCreditos)
        else this

    /**
     * Verdadero si la asignatura es una electiva (complementaria o profesional),
     * un idioma o una extracurricular: son los tipos cuyos datos pueden editarse
     * libremente desde la UI.
     */
    fun esElectivaOIdioma(): Boolean =
        componente.contains("Electiva", ignoreCase = true) ||
                componente.contains("Idioma", ignoreCase = true) ||
                componente.contains("Extracurricular", ignoreCase = true) ||
                area.contains("Extracurricular", ignoreCase = true) ||
                complementaria

    fun esIdioma(): Boolean = componente.equals("Idioma", ignoreCase = true) || nivelIdioma != null

    fun nivelIdiomaReal(): Int? = nivelIdioma ?: when {
        esIdioma() || nombre in NOMBRES_IDIOMAS -> when {
            nombre.equals("Idiomas I", true) || nombre.equals("Inglés I", true) -> 1
            nombre.equals("Idiomas II", true) || nombre.equals("Inglés II", true) -> 2
            else -> null
        }
        else -> null
    }

    fun textoSemestre(): String = if (semestre == 99 || semestre <= 0) "-" else semestre.toString()

    fun esIdiomaOEspanol(): Boolean =
        codigo.trim().uppercase() in setOf("204001M", "402180M") ||
            componente.equals("Idioma", ignoreCase = true) ||
            nombre in NOMBRES_IDIOMAS ||
            nombre.contains("Español", ignoreCase = true) ||
            nombre.contains("Inglés", ignoreCase = true)


    /**
     * Aprobada si tiene una nota numérica suficiente, O si fue aprobada por
     * una marca especial del tabulado (C.U, E.X, A.P) que no trae nota
     * numérica. Esto es lo que se debe usar para créditos, porcentajes de
     * avance y requisitos. Para promedios (que sí necesitan un número real),
     * usar además `notaEspecial == null` — ver ProgramaM.
     */
    fun aprobo(notaMinima: Float = 2.9f): Boolean = (nota > notaMinima) || (notaEspecial != null)

    /**
     * Verdadero si la asignatura no tiene ningún tipo de calificación: ni nota
     * numérica ni marca especial (C.U, E.X, A.P). Una materia reprobada con
     * nota (por ejemplo 2.0) NO cumple esto porque sí tiene nota.
     *
     * Combinado con "aparece en el tabulado y no está cancelada", identifica
     * una asignatura que se está cursando actualmente.
     */
    fun sinNota(): Boolean = nota <= 0f && notaEspecial == null

    /**
     * Texto para mostrar en la interfaz: la nota numérica formateada, la
     * marca especial si no hay nota numérica, o "-" si no hay ninguna de
     * las dos.
     */
    fun textoNota(): String = when {
        nota > 0f -> "%.1f".format(nota)
        notaEspecial != null -> notaEspecial
        else -> "-"
    }
}

