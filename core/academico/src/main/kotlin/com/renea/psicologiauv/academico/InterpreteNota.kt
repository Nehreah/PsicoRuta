package com.renea.psicologiauv.academico

import com.renea.psicologiauv.model.NotaImportada

sealed interface ResultadoNotaEntrada {
    data object Vacia : ResultadoNotaEntrada
    data class Valida(val calificacion: NotaImportada) : ResultadoNotaEntrada
    data class Invalida(val mensaje: String) : ResultadoNotaEntrada
}

fun interpretarMarcaEspecial(texto: String): String? = when (texto.trim().uppercase()) {
    "CU", "C.U" -> "C.U"
    "EX", "E.X" -> "E.X"
    "AP", "A.P" -> "A.P"
    else -> null
}

fun interpretarEntradaNota(texto: String, marcaSeleccionada: String?): ResultadoNotaEntrada {
    val marcaNormalizada = marcaSeleccionada?.let(::interpretarMarcaEspecial)
    if (marcaNormalizada != null) {
        return ResultadoNotaEntrada.Valida(NotaImportada.Especial(marcaNormalizada))
    }
    val limpio = texto.trim()
    if (limpio.isEmpty()) return ResultadoNotaEntrada.Vacia

    interpretarMarcaEspecial(limpio)?.let { marca ->
        return ResultadoNotaEntrada.Valida(NotaImportada.Especial(marca))
    }

    val conPunto = limpio.replace(',', '.')
    if (conPunto.count { it == '.' } > 1) {
        return ResultadoNotaEntrada.Invalida("Ingresa una nota válida entre 0,0 y 5,0.")
    }
    val numero = conPunto.toDoubleOrNull()
    if (numero == null || !numero.isFinite() || numero < 0.0 || numero > 5.0) {
        return ResultadoNotaEntrada.Invalida("Ingresa una nota entre 0,0 y 5,0 o elige una marca.")
    }
    return ResultadoNotaEntrada.Valida(NotaImportada.Numerica(numero.toFloat()))
}
