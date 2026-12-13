package com.renea.psicologiauv.gui

/** Normalización exclusivamente visual; no cambia los requisitos académicos. */
internal fun fraccionVisual(valor: Float): Float =
    if (valor.isNaN()) 0f else valor.coerceIn(0f, 1f)

/** Cada unidad representa [creditosPorUnidad] créditos; admite una unidad parcial. */
internal fun fraccionSegmento(creditos: Int, indice: Int, creditosPorUnidad: Int): Float {
    if (indice < 0 || creditosPorUnidad <= 0) return 0f
    val restantes = creditos.toLong() - indice.toLong() * creditosPorUnidad
    return fraccionVisual(restantes.toFloat() / creditosPorUnidad)
}

internal data class GeometriaArcoVisual(val izquierda: Float, val arriba: Float, val diametro: Float)

/** Reserva medio trazo en todos los extremos, incluso en el semicírculo. */
internal fun geometriaArcoVisual(ancho: Float, alto: Float, grosor: Float, semicirculo: Boolean): GeometriaArcoVisual? {
    if (!ancho.isFinite() || !alto.isFinite() || !grosor.isFinite() || grosor <= 0f) return null
    val diametro = minOf(ancho - grosor, if (semicirculo) 2f * (alto - grosor) else alto - grosor)
    if (diametro <= 0f || !diametro.isFinite()) return null
    val arriba = if (semicirculo) alto - grosor / 2f - diametro / 2f else (alto - diametro) / 2f
    return GeometriaArcoVisual((ancho - diametro) / 2f, arriba, diametro)
}
