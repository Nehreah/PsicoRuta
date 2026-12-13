package com.renea.psicologiauv.model

import com.renea.psicologiauv.academico.sira.ReglaConstitucion

data class EdicionMateria(
    val nombre: String,
    val codigo: String,
    val semestre: Int,
    val creditos: Int,
    val nota: NotaImportada
)

fun Estudiante.editarMateria(original: Asignatura, edicion: EdicionMateria): Estudiante {
    val indice = asignaturas.indexOfFirst { it === original }
    require(indice >= 0) { "La asignatura cambió. Vuelve a abrirla antes de guardar." }
    require(edicion.semestre == original.semestre || (edicion.semestre >= -1 && edicion.semestre != 99)) { "Semestre fuera de rango." }
    require(edicion.creditos == original.creditos || edicion.creditos >= 0) { "Los créditos no pueden ser negativos." }

    val nombre = if (edicion.nombre == original.nombre) original.nombre else edicion.nombre.trim()
    val codigo = if (edicion.codigo == original.codigo) original.codigo else edicion.codigo.trim()
    require(!original.permiteCambiarNombre() || nombre == original.nombre || nombre.isNotEmpty()) {
        "Escribe el nombre de la asignatura."
    }
    require(!original.permiteCambiarCodigo() || codigo == original.codigo || codigo.isNotEmpty()) {
        "Escribe el código de la asignatura."
    }

    var editada = original.cambiarNombre(nombre).cambiarCodigo(codigo)
    require(!editada.componente.equals("Electiva complementaria", true) ||
        !ReglaConstitucion.esReservada(editada.codigo, editada.nombre)) {
        "Constitución Política no puede ocupar una electiva complementaria."
    }
    if (!editada.codigo.equals(original.codigo, ignoreCase = true)) {
        require(asignaturas.none { it !== original && it.codigo.trim().equals(editada.codigo, ignoreCase = true) }) {
            "Ya existe una asignatura con ese código."
        }
    }
    editada = editada.cambiarSemestre(if (edicion.semestre == 99) -1 else edicion.semestre)
    if (original.esElectivaOIdioma() && edicion.creditos != original.creditos) {
        editada = editada.cambiarCreditos(edicion.creditos)
    }
    editada = when (val nota = edicion.nota) {
        is NotaImportada.Numerica -> {
            require(nota.valor in 0f..5f) { "La nota debe estar entre 0 y 5." }
            editada.cambiarNota(nota.valor)
        }
        is NotaImportada.Especial -> {
            require(nota.marca.isNotBlank()) { "Selecciona una nota especial." }
            val calificada = if (nota.marca == original.notaEspecial) editada else editada.cambiarNotaEspecial(nota.marca)
            if (nota.esEximida() && calificada.esIdiomaOEspanol()) calificada.cambiarCreditos(0) else calificada
        }
    }
    val matricula = matriculaSira?.let { actual ->
        val previo = original.codigo.trim().uppercase()
        val nuevo = editada.codigo.trim().uppercase()
        // Una matrícula nueva del SIRA puede tener una calificación de un periodo anterior.
        // Solo una nueva calificación manual saca la materia de la agenda vigente.
        val calificadaAhora = !editada.sinNota() &&
            (editada.nota != original.nota || editada.notaEspecial != original.notaEspecial)
        when {
            calificadaAhora -> actual - previo
            previo != nuevo && previo in actual -> (actual - previo) + (nuevo to actual.getValue(previo))
            else -> actual
        }
    }
    return copy(
        asignaturas = asignaturas.toMutableList().apply { set(indice, editada) },
        matriculaSira = matricula
    ).sincronizarComplementarias()
}

fun Estudiante.agregarComplemento(
    nombre: String,
    creditos: Int,
    codigo: String? = null,
    semestre: Int = 0,
    nota: NotaImportada = NotaImportada.Especial("A.P")
): Estudiante {
    val clave = codigo?.trim() ?: siguienteCodigoComplementario()
    require(nombre.isNotBlank() && clave.isNotEmpty()) { "Completa el nombre y el código." }
    require(creditos >= 0 && semestre >= 0 && semestre != 99) { "Revisa los créditos y el semestre." }
    require(asignaturas.none { it.codigo.trim().equals(clave, ignoreCase = true) }) {
        "Ya existe una asignatura con ese código."
    }
    val nueva = Asignatura(
        nombre.trim(), clave, semestre, creditos, "No",
        "Formación en investigación e Intervención", "Complementario",
        complementaria = true
    )
    val calificada = when (nota) {
        is NotaImportada.Numerica -> {
            require(nota.valor in 0f..5f) { "La nota debe estar entre 0 y 5." }
            nueva.cambiarNota(nota.valor)
        }
        is NotaImportada.Especial -> {
            require(nota.marca.isNotBlank()) { "Selecciona una nota especial." }
            // Las actividades registradas manualmente conservan su valor histórico.
            if (codigo == null) nueva.copy(nota = 5f, notaEspecial = nota.marca)
            else nueva.cambiarNotaEspecial(nota.marca)
        }
    }
    return agregarAsignatura(calificada).sincronizarComplementarias()
}
