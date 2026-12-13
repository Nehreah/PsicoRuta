package com.renea.psicologiauv.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/** Paleta de referencia exclusiva de Clínica; no modifica estados académicos. */
internal object PaletaClinica {
    val marca = Color(0xFFB33752)
    val marcaProfunda = Color(0xFF873E51)
    val fondoOscuro = Color(0xFF221217)
    val fondoClaro = Color(0xFFFDF1F3)
    val acentoOscuro = Color(0xFFF19CAC)
    val acentoClaro = Color(0xFF96334B)
    val ondaOscura = Color(0xFF713447)
    val ondaClara = Color(0xFFF3CBD4)
    val iconoInicio = Color(0xFFB44A65)
    val iconoFin = Color(0xFF873E51)
    val progresoInicio = Color(0xFFD96D88)
    val progresoFin = Color(0xFFFFD0DB)

    fun esquema(oscuro: Boolean): ColorScheme = if (oscuro) {
        darkColorScheme(
            primary = acentoOscuro, onPrimary = Color(0xFF39141E),
            primaryContainer = Color(0xFF542A38), onPrimaryContainer = Color(0xFFFFE5EB),
            secondary = Color(0xFFF5BAC8), onSecondary = Color(0xFF3D202A),
            secondaryContainer = Color(0xFF432A33), onSecondaryContainer = Color(0xFFF7DCE3),
            tertiary = SuccessDark, onTertiary = Black,
            tertiaryContainer = Color(0xFF173A28), onTertiaryContainer = Color(0xFFB7E8C3),
            background = fondoOscuro, onBackground = White,
            surface = Color(0xFF291B20), onSurface = White,
            surfaceVariant = Color(0xFF39252D), onSurfaceVariant = Color(0xFFE4C9D0),
            surfaceContainerLowest = Color(0xFF1D1015),
            surfaceContainerLow = Color(0xFF291B20),
            surfaceContainer = Color(0xFF302127),
            surfaceContainerHigh = Color(0xFF39272F),
            surfaceContainerHighest = Color(0xFF443039),
            outline = Color(0xFFB68F9A), outlineVariant = Color(0xFF65434F),
            surfaceTint = acentoOscuro,
            error = ErrorDark, onError = Black,
            errorContainer = DarkRed, onErrorContainer = White
        )
    } else {
        lightColorScheme(
            primary = acentoClaro, onPrimary = White,
            primaryContainer = Color(0xFFF7DCE3), onPrimaryContainer = Color(0xFF622337),
            secondary = Color(0xFF794253), onSecondary = White,
            secondaryContainer = Color(0xFFFAE4E9), onSecondaryContainer = Color(0xFF542B38),
            tertiary = SuccessLight, onTertiary = White,
            tertiaryContainer = Color(0xFFDDF3E4), onTertiaryContainer = Color(0xFF0F4A26),
            background = fondoClaro, onBackground = Color(0xFF321820),
            surface = Color(0xFFFFFBFC), onSurface = Color(0xFF321820),
            surfaceVariant = Color(0xFFF8E5E9), onSurfaceVariant = Color(0xFF67444F),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFFFF6F8),
            surfaceContainer = Color(0xFFF9E9ED),
            surfaceContainerHigh = Color(0xFFF6DFE5),
            surfaceContainerHighest = Color(0xFFF0D5DD),
            outline = Color(0xFF936773), outlineVariant = Color(0xFFDDB9C3),
            surfaceTint = acentoClaro,
            error = ErrorLight, onError = White,
            errorContainer = Color(0xFFFFDAD6), onErrorContainer = Color(0xFF410002)
        )
    }
}
