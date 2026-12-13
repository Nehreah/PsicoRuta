package com.renea.psicologiauv.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/** Paleta de referencia exclusiva de Organizacional; no modifica estados académicos. */
internal object PaletaOrganizacional {
    val marca = Color(0xFF8050B4)
    val marcaProfunda = Color(0xFF503579)
    val fondoOscuro = Color(0xFF161321)
    val fondoClaro = Color(0xFFF7F3FC)
    val acentoOscuro = Color(0xFFBD9AF5)
    val acentoClaro = Color(0xFF69429A)
    val ondaOscura = Color(0xFF513479)
    val ondaClara = Color(0xFFD9C7F3)
    val iconoInicio = Color(0xFF7653B0)
    val iconoFin = Color(0xFF503579)
    val progresoInicio = Color(0xFF9C72E6)
    val progresoFin = Color(0xFFDAC3FF)

    fun esquema(oscuro: Boolean): ColorScheme = if (oscuro) {
        darkColorScheme(
            primary = acentoOscuro, onPrimary = Color(0xFF241436),
            primaryContainer = Color(0xFF3B2D56), onPrimaryContainer = Color(0xFFF0E4FF),
            secondary = Color(0xFFD1B9EE), onSecondary = Color(0xFF2E2041),
            secondaryContainer = Color(0xFF312840), onSecondaryContainer = Color(0xFFE9DDF7),
            tertiary = SuccessDark, onTertiary = Black,
            tertiaryContainer = Color(0xFF173A28), onTertiaryContainer = Color(0xFFB7E8C3),
            background = fondoOscuro, onBackground = White,
            surface = Color(0xFF1B1827), onSurface = White,
            surfaceVariant = Color(0xFF292439), onSurfaceVariant = Color(0xFFD0C6DD),
            surfaceContainerLowest = Color(0xFF12101B),
            surfaceContainerLow = Color(0xFF1B1827),
            surfaceContainer = Color(0xFF211D30),
            surfaceContainerHigh = Color(0xFF282338),
            surfaceContainerHighest = Color(0xFF302941),
            outline = Color(0xFF9887AD), outlineVariant = Color(0xFF4C405F),
            surfaceTint = acentoOscuro,
            error = ErrorDark, onError = Black,
            errorContainer = DarkRed, onErrorContainer = White
        )
    } else {
        lightColorScheme(
            primary = acentoClaro, onPrimary = White,
            primaryContainer = Color(0xFFEADCFA), onPrimaryContainer = Color(0xFF35204F),
            secondary = Color(0xFF604779), onSecondary = White,
            secondaryContainer = Color(0xFFF0E6F8), onSecondaryContainer = Color(0xFF392B4A),
            tertiary = SuccessLight, onTertiary = White,
            tertiaryContainer = Color(0xFFDDF3E4), onTertiaryContainer = Color(0xFF0F4A26),
            background = fondoClaro, onBackground = Color(0xFF21182E),
            surface = Color(0xFFFFFCFF), onSurface = Color(0xFF21182E),
            surfaceVariant = Color(0xFFEEE6F6), onSurfaceVariant = Color(0xFF51465F),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFFBF7FF),
            surfaceContainer = Color(0xFFF2ECF8),
            surfaceContainerHigh = Color(0xFFEBE2F4),
            surfaceContainerHighest = Color(0xFFE4D9F0),
            outline = Color(0xFF81718F), outlineVariant = Color(0xFFCDC0DB),
            surfaceTint = acentoClaro,
            error = ErrorLight, onError = White,
            errorContainer = Color(0xFFFFDAD6), onErrorContainer = Color(0xFF410002)
        )
    }
}
