package com.renea.psicologiauv.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/** Tema neutro: conserva la identidad y no sustituye la línea profesional guardada. */
internal object PaletaInstitucional {
    val marca = Color(0xFF111114)
    val marcaProfunda = Color(0xFF26262B)
    val fondoClaro = Color(0xFFFFFFFF)
    val fondoOscuro = Color(0xFF0F0F12)
    val acentoClaro = marca
    val acentoOscuro = Color(0xFFD5D5DE)
    val ondaClara = Color(0xFFE0E0E7)
    val ondaOscura = Color(0xFF41414B)
    val iconoInicio = Color(0xFF565661)
    val iconoFin = Color(0xFF26262B)
    val progresoInicio = Color(0xFF888892)
    val progresoFin = Color(0xFFE2E2EA)

    fun esquema(oscuro: Boolean): ColorScheme = if (oscuro) {
        darkColorScheme(
            primary = acentoOscuro, onPrimary = Color(0xFF16161A),
            primaryContainer = Color(0xFF303038), onPrimaryContainer = Color(0xFFF0F0F4),
            secondary = Color(0xFFBDBDC8), onSecondary = Color(0xFF202026),
            secondaryContainer = Color(0xFF28282E), onSecondaryContainer = Color(0xFFE4E4EA),
            tertiary = SuccessDark, onTertiary = Black,
            tertiaryContainer = Color(0xFF173A28), onTertiaryContainer = Color(0xFFB7E8C3),
            background = fondoOscuro, onBackground = White,
            surface = Color(0xFF17171C), onSurface = White,
            surfaceVariant = Color(0xFF26262E), onSurfaceVariant = Color(0xFFD0D0D6),
            surfaceContainerLowest = Color(0xFF0C0C10),
            surfaceContainerLow = Color(0xFF17171C),
            surfaceContainer = Color(0xFF202026),
            surfaceContainerHigh = Color(0xFF28282F),
            surfaceContainerHighest = Color(0xFF34343D),
            outline = Color(0xFF94949F), outlineVariant = Color(0xFF45454E),
            surfaceTint = acentoOscuro,
            error = ErrorDark, onError = Black,
            errorContainer = DarkRed, onErrorContainer = White
        )
    } else {
        lightColorScheme(
            primary = acentoClaro, onPrimary = White,
            primaryContainer = Color(0xFFE5E5EB), onPrimaryContainer = marca,
            secondary = Color(0xFF45454D), onSecondary = White,
            secondaryContainer = Color(0xFFEEEEF2), onSecondaryContainer = Color(0xFF282830),
            tertiary = SuccessLight, onTertiary = White,
            tertiaryContainer = Color(0xFFDDF3E4), onTertiaryContainer = Color(0xFF0F4A26),
            background = fondoClaro, onBackground = marca,
            surface = Color(0xFFFCFCFD), onSurface = marca,
            surfaceVariant = Color(0xFFF0F0F4), onSurfaceVariant = Color(0xFF45454D),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF8F8FA),
            surfaceContainer = Color(0xFFF3F3F6),
            surfaceContainerHigh = Color(0xFFEBEBF0),
            surfaceContainerHighest = Color(0xFFE1E1E8),
            outline = Color(0xFF74747E), outlineVariant = Color(0xFFCDCDD5),
            surfaceTint = acentoClaro,
            error = ErrorLight, onError = White,
            errorContainer = Color(0xFFFFDAD6), onErrorContainer = Color(0xFF410002)
        )
    }
}
