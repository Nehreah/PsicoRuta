package com.renea.psicologiauv.gui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.renea.psicologiauv.ui.theme.TokensVisuales

/** Solo para superficies neutras: los estados académicos conservan sus propios colores. */
internal enum class VarianteTarjetaGui { PRINCIPAL, INTERNA, DESTACADA }

internal data class AparienciaTarjetaGui(
    val inicio: Color,
    val fin: Color,
    val borde: Color,
    val contenido: Color,
    val forma: Shape,
    val grosorBorde: Dp,
    val sombra: Dp
)

/** Resuelve la apariencia a partir del tema activo, sin colores fijos de una línea. */
internal fun aparienciaTarjetaGui(
    scheme: ColorScheme,
    variante: VarianteTarjetaGui
): AparienciaTarjetaGui = when (variante) {
    VarianteTarjetaGui.PRINCIPAL -> AparienciaTarjetaGui(
        inicio = lerp(scheme.surfaceContainerLow, scheme.surfaceContainerHigh, .40f),
        fin = scheme.surfaceContainerLow,
        borde = scheme.outlineVariant,
        contenido = scheme.onSurface,
        forma = TokensVisuales.formaTarjeta,
        grosorBorde = TokensVisuales.bordeNormal,
        sombra = TokensVisuales.elevacionSutil
    )
    VarianteTarjetaGui.INTERNA -> AparienciaTarjetaGui(
        inicio = scheme.surfaceContainer,
        fin = scheme.surfaceContainerLow,
        borde = scheme.outlineVariant,
        contenido = scheme.onSurface,
        forma = TokensVisuales.formaTarjetaInterna,
        grosorBorde = TokensVisuales.bordeSutil,
        sombra = TokensVisuales.elevacionPlana
    )
    VarianteTarjetaGui.DESTACADA -> AparienciaTarjetaGui(
        inicio = lerp(scheme.surfaceContainerHigh, scheme.primaryContainer, .68f),
        fin = scheme.surfaceContainerLow,
        borde = lerp(scheme.outlineVariant, scheme.primary, .30f),
        contenido = scheme.onSurface,
        forma = TokensVisuales.formaTarjeta,
        grosorBorde = TokensVisuales.bordeNormal,
        sombra = TokensVisuales.elevacionSutil
    )
}

/**
 * Superficie opaca con degradado de baja intensidad y borde temático. Surface recorta
 * el fondo y el contenido a la forma común; el padding corresponde al llamador.
 * No intercepta acciones de los hijos ni modifica sus estados o semántica.
 */
@Composable
internal fun TarjetaTematicaGui(
    modifier: Modifier = Modifier,
    variante: VarianteTarjetaGui = VarianteTarjetaGui.PRINCIPAL,
    content: @Composable ColumnScope.() -> Unit
) {
    val apariencia = aparienciaTarjetaGui(MaterialTheme.colorScheme, variante)
    Surface(
        modifier = modifier,
        shape = apariencia.forma,
        color = apariencia.fin,
        contentColor = apariencia.contenido,
        tonalElevation = TokensVisuales.elevacionPlana,
        shadowElevation = apariencia.sombra,
        border = BorderStroke(apariencia.grosorBorde, apariencia.borde.copy(alpha = .24f))
    ) {
        Column(
            modifier = Modifier.background(Brush.linearGradient(listOf(apariencia.inicio, apariencia.fin))),
            content = content
        )
    }
}
