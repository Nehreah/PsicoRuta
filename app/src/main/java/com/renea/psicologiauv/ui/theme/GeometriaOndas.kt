package com.renea.psicologiauv.ui.theme

import kotlin.math.min

/** Geometría normalizada; las curvas no dependen de resolución ni de orientación. */
internal object GeometriaOndas {
    // x, y de inicio, seguidos por grupos de tres pares para cada Bézier cúbica.
    val posterior: List<Float> = listOf(
        0f, .38f, .18f, .02f, .22f, .16f, .39f, .43f,
        .57f, .74f, .66f, .47f, .78f, .24f,
        .89f, .04f, .96f, .12f, 1f, .22f
    )
    val anterior: List<Float> = listOf(
        0f, .66f, .18f, .39f, .23f, .41f, .41f, .62f,
        .57f, .81f, .68f, .55f, .80f, .46f,
        .90f, .32f, .97f, .38f, 1f, .48f
    )
    // La onda del encabezado se concentra a la derecha, lejos del icono y el título.
    val encabezado: List<Float> = listOf(
        0f, 1f, .22f, 1f, .36f, .99f, .48f, .78f,
        .64f, .41f, .70f, .42f, .83f, .59f,
        .92f, .75f, .96f, .69f, 1f, .58f
    )

    fun altoInferior(alto: Float, maximo: Float): Float =
        if (alto.isFinite() && maximo.isFinite() && alto > 0f && maximo > 0f) {
            min(alto * .29f, maximo)
        } else 0f
}
