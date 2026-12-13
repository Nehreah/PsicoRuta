package com.renea.psicologiauv.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/** Paleta de referencia exclusiva de Neuroclínica; no modifica estados académicos. */
internal object PaletaNeuroclinica {
    val marca = Color(0xFF2F76B9)
    val marcaProfunda = Color(0xFF184978)
    val fondoOscuro = Color(0xFF0F1B2C)
    val fondoClaro = Color(0xFFEEF5FC)
    val acentoOscuro = Color(0xFF9AC9FA)
    val acentoClaro = Color(0xFF245B90)
    val ondaOscura = Color(0xFF345D8C)
    val ondaClara = Color(0xFFCFE3F7)
    val iconoInicio = Color(0xFF397CB8)
    val iconoFin = Color(0xFF184978)
    val progresoInicio = Color(0xFF5995D2)
    val progresoFin = Color(0xFFD0E7FF)

    fun esquema(oscuro: Boolean): ColorScheme = if (oscuro) {
        darkColorScheme(
            primary = acentoOscuro, onPrimary = Color(0xFF112C48),
            primaryContainer = Color(0xFF294866), onPrimaryContainer = Color(0xFFE1F0FF),
            secondary = Color(0xFFBDD9F4), onSecondary = Color(0xFF18344F),
            secondaryContainer = Color(0xFF243F5A), onSecondaryContainer = Color(0xFFD9EAFE),
            tertiary = SuccessDark, onTertiary = Black,
            tertiaryContainer = Color(0xFF173A28), onTertiaryContainer = Color(0xFFB7E8C3),
            background = fondoOscuro, onBackground = White,
            surface = Color(0xFF1A293C), onSurface = White,
            surfaceVariant = Color(0xFF293D54), onSurfaceVariant = Color(0xFFCFDFF1),
            surfaceContainerLowest = Color(0xFF0D1725),
            surfaceContainerLow = Color(0xFF1A293C),
            surfaceContainer = Color(0xFF203249),
            surfaceContainerHigh = Color(0xFF293D54),
            surfaceContainerHighest = Color(0xFF334A63),
            outline = Color(0xFF89A4BF), outlineVariant = Color(0xFF465F7C),
            surfaceTint = acentoOscuro,
            error = ErrorDark, onError = Black,
            errorContainer = DarkRed, onErrorContainer = White
        )
    } else {
        lightColorScheme(
            primary = acentoClaro, onPrimary = White,
            primaryContainer = Color(0xFFD9EAFE), onPrimaryContainer = Color(0xFF194B7A),
            secondary = Color(0xFF315E88), onSecondary = White,
            secondaryContainer = Color(0xFFE0ECF9), onSecondaryContainer = Color(0xFF244C73),
            tertiary = SuccessLight, onTertiary = White,
            tertiaryContainer = Color(0xFFDDF3E4), onTertiaryContainer = Color(0xFF0F4A26),
            background = fondoClaro, onBackground = Color(0xFF172B43),
            surface = Color(0xFFFBFDFF), onSurface = Color(0xFF172B43),
            surfaceVariant = Color(0xFFE0EBF7), onSurfaceVariant = Color(0xFF425C77),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF3F8FD),
            surfaceContainer = Color(0xFFE7F0FA),
            surfaceContainerHigh = Color(0xFFDCE8F6),
            surfaceContainerHighest = Color(0xFFD0E0F1),
            outline = Color(0xFF577590), outlineVariant = Color(0xFFB7CADF),
            surfaceTint = acentoClaro,
            error = ErrorLight, onError = White,
            errorContainer = Color(0xFFFFDAD6), onErrorContainer = Color(0xFF410002)
        )
    }
}
