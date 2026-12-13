package com.renea.psicologiauv.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/** Paleta de referencia exclusiva de Educativa; no modifica estados académicos. */
internal object PaletaEducativa {
    val marca = Color(0xFFD88523)
    val marcaProfunda = Color(0xFF8A4E08)
    val fondoOscuro = Color(0xFF261C0F)
    val fondoClaro = Color(0xFFFDF8EE)
    val acentoOscuro = Color(0xFFF2C17A)
    val acentoClaro = Color(0xFF80500F)
    val ondaOscura = Color(0xFF76501F)
    val ondaClara = Color(0xFFF2DEBC)
    val iconoInicio = Color(0xFFA06825)
    val iconoFin = Color(0xFF8A4E08)
    val progresoInicio = Color(0xFFD59A4F)
    val progresoFin = Color(0xFFFFE0AB)

    fun esquema(oscuro: Boolean): ColorScheme = if (oscuro) {
        darkColorScheme(
            primary = acentoOscuro, onPrimary = Color(0xFF38230D),
            primaryContainer = Color(0xFF50381C), onPrimaryContainer = Color(0xFFFFF0D7),
            secondary = Color(0xFFF0D3A7), onSecondary = Color(0xFF38270F),
            secondaryContainer = Color(0xFF49351F), onSecondaryContainer = Color(0xFFF9E4C6),
            tertiary = SuccessDark, onTertiary = Black,
            tertiaryContainer = Color(0xFF173A28), onTertiaryContainer = Color(0xFFB7E8C3),
            background = fondoOscuro, onBackground = White,
            surface = Color(0xFF2D2217), onSurface = White,
            surfaceVariant = Color(0xFF3F3021), onSurfaceVariant = Color(0xFFE5CFB0),
            surfaceContainerLowest = Color(0xFF20170D),
            surfaceContainerLow = Color(0xFF2D2217),
            surfaceContainer = Color(0xFF34291C),
            surfaceContainerHigh = Color(0xFF403021),
            surfaceContainerHighest = Color(0xFF4C3A28),
            outline = Color(0xFFB49B79), outlineVariant = Color(0xFF715638),
            surfaceTint = acentoOscuro,
            error = ErrorDark, onError = Black,
            errorContainer = DarkRed, onErrorContainer = White
        )
    } else {
        lightColorScheme(
            primary = acentoClaro, onPrimary = White,
            primaryContainer = Color(0xFFF9E4C6), onPrimaryContainer = Color(0xFF69410B),
            secondary = Color(0xFF79521F), onSecondary = White,
            secondaryContainer = Color(0xFFF9EAD3), onSecondaryContainer = Color(0xFF65471D),
            tertiary = SuccessLight, onTertiary = White,
            tertiaryContainer = Color(0xFFDDF3E4), onTertiaryContainer = Color(0xFF0F4A26),
            background = fondoClaro, onBackground = Color(0xFF342515),
            surface = Color(0xFFFFFDF8), onSurface = Color(0xFF342515),
            surfaceVariant = Color(0xFFF5E7D2), onSurfaceVariant = Color(0xFF655039),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFFFFAF1),
            surfaceContainer = Color(0xFFF9EEDC),
            surfaceContainerHigh = Color(0xFFF3E5CF),
            surfaceContainerHighest = Color(0xFFEAD9BF),
            outline = Color(0xFF896B47), outlineVariant = Color(0xFFD7C1A2),
            surfaceTint = acentoClaro,
            error = ErrorLight, onError = White,
            errorContainer = Color(0xFFFFDAD6), onErrorContainer = Color(0xFF410002)
        )
    }
}
