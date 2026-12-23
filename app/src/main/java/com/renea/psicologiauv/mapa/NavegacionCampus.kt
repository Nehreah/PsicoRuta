package com.renea.psicologiauv.mapa

import kotlin.math.*

internal data class Lectura(val punto: Punto, val precision: Float, val instante: Long)
internal data class Acceso(val puerta: Entrada, val camino: Ruta)

internal fun Campus.accesos(fin: Int): List<Acceso> =
    puertas.mapNotNull { p -> ruta(p.nodo, fin)?.let { Acceso(p, it) } }
        .sortedBy { it.camino.metros }

// El plano tiene Y positiva hacia el sur. El giro se aplica al terreno, no al texto.
internal fun giroCamino(puntos: List<Punto>): Float? {
    val inicio = puntos.firstOrNull() ?: return null
    val frente = puntos.firstOrNull { inicio.distancia(it) >= 16.0 }
        ?: puntos.lastOrNull { inicio.distancia(it) > .5 } ?: return null
    return -Math.toDegrees(atan2(frente.x - inicio.x, inicio.y - frente.y)).toFloat()
}

internal fun giroCorto(actual: Float, objetivo: Float): Float =
    actual + (((objetivo - actual) % 360f + 540f) % 360f - 180f)

internal fun lecturaValida(nueva: Lectura, anterior: Lectura?, ahora: Long): Boolean {
    if (ahora - nueva.instante !in 0L..15000L || !nueva.punto.x.isFinite() || !nueva.punto.y.isFinite()
        || nueva.precision !in 0f..100f) return false
    if (anterior == null) return true
    if (nueva.instante <= anterior.instante) return false
    return ahora - anterior.instante > 10000L ||
        nueva.precision <= max(25f, anterior.precision * 1.35f)
}
