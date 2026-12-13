package com.renea.psicologiauv.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/** Paleta de referencia exclusiva de Social; no modifica estados académicos. */
internal object PaletaSocial {
    val marca = Color(0xFF41835A)
    val marcaProfunda = Color(0xFF346747)
    val fondoOscuro = Color(0xFF111E15)
    val fondoClaro = Color(0xFFEFF7F1)
    val acentoOscuro = Color(0xFFA4CDB1)
    val acentoClaro = Color(0xFF305C40)
    val ondaOscura = Color(0xFF355A43)
    val ondaClara = Color(0xFFD2E8D8)
    val iconoInicio = Color(0xFF527D61)
    val iconoFin = Color(0xFF346747)
    val progresoInicio = Color(0xFF78AB88)
    val progresoFin = Color(0xFFD2E9D9)

    fun esquema(oscuro: Boolean): ColorScheme = if (oscuro) {
        darkColorScheme(
            primary = acentoOscuro, onPrimary = Color(0xFF142C1D),
            primaryContainer = Color(0xFF294736), onPrimaryContainer = Color(0xFFE5F4E9),
            secondary = Color(0xFFBBD9C4), onSecondary = Color(0xFF23392A),
            secondaryContainer = Color(0xFF2A4032), onSecondaryContainer = Color(0xFFDCEDE0),
            tertiary = SuccessDark, onTertiary = Black,
            tertiaryContainer = Color(0xFF173A28), onTertiaryContainer = Color(0xFFB7E8C3),
            background = fondoOscuro, onBackground = White,
            surface = Color(0xFF1B2921), onSurface = White,
            surfaceVariant = Color(0xFF273B2E), onSurfaceVariant = Color(0xFFC6DBCC),
            surfaceContainerLowest = Color(0xFF101B14),
            surfaceContainerLow = Color(0xFF1B2921),
            surfaceContainer = Color(0xFF23332A),
            surfaceContainerHigh = Color(0xFF2B3D31),
            surfaceContainerHighest = Color(0xFF35493B),
            outline = Color(0xFF91A899), outlineVariant = Color(0xFF456050),
            surfaceTint = acentoOscuro,
            error = ErrorDark, onError = Black,
            errorContainer = DarkRed, onErrorContainer = White
        )
    } else {
        lightColorScheme(
            primary = acentoClaro, onPrimary = White,
            primaryContainer = Color(0xFFDCEDE0), onPrimaryContainer = Color(0xFF254E35),
            secondary = Color(0xFF41624B), onSecondary = White,
            secondaryContainer = Color(0xFFE4F0E6), onSecondaryContainer = Color(0xFF2B4B35),
            tertiary = SuccessLight, onTertiary = White,
            tertiaryContainer = Color(0xFFDDF3E4), onTertiaryContainer = Color(0xFF0F4A26),
            background = fondoClaro, onBackground = Color(0xFF172D20),
            surface = Color(0xFFFBFEFC), onSurface = Color(0xFF172D20),
            surfaceVariant = Color(0xFFE2EFE5), onSurfaceVariant = Color(0xFF415A49),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF6FBF7),
            surfaceContainer = Color(0xFFE8F2EA),
            surfaceContainerHigh = Color(0xFFDFEDE2),
            surfaceContainerHighest = Color(0xFFD3E5D7),
            outline = Color(0xFF607B67), outlineVariant = Color(0xFFB7D0BE),
            surfaceTint = acentoClaro,
            error = ErrorLight, onError = White,
            errorContainer = Color(0xFFFFDAD6), onErrorContainer = Color(0xFF410002)
        )
    }
}
