package com.renea.psicologiauv.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

// ============================================================
// TEMA DE LA LÍNEA ACTUAL
// ============================================================
// Cualquier pantalla puede leer LocalTemaLinea.current para obtener la
// configuración cruda de la línea (por ejemplo colorSecundario, que es un
// tono profundo que siempre admite texto blanco encima).

val LocalTemaLinea = staticCompositionLocalOf { obtenerTemaLinea(null) }

/**
 * Control del tema claro/oscuro elegido por el usuario. [oscuro] indica el
 * tema activo y [alternar] lo cambia (y lo recuerda entre sesiones).
 */
class ControlTema(
    val oscuro: Boolean,
    val alternar: () -> Unit,
    val neutro: Boolean = false,
    val alternarNeutro: () -> Unit = {}
)

val LocalControlTema = staticCompositionLocalOf { ControlTema(false, {}) }

// Una única selección exhaustiva para ambas variantes. No modifica la preferencia guardada.
internal fun esquemaPorLinea(tipo: TipoLinea, oscuro: Boolean): ColorScheme = when (tipo) {
    TipoLinea.ORGANIZACIONAL -> PaletaOrganizacional.esquema(oscuro)
    TipoLinea.CLINICA -> PaletaClinica.esquema(oscuro)
    TipoLinea.SOCIAL -> PaletaSocial.esquema(oscuro)
    TipoLinea.EDUCATIVA -> PaletaEducativa.esquema(oscuro)
    TipoLinea.NEUROCLINICA -> PaletaNeuroclinica.esquema(oscuro)
    TipoLinea.NINGUNA -> PaletaInstitucional.esquema(oscuro)
}

@Composable
fun PsicologiaUVTheme(
    linea: String? = null,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val tema = obtenerTemaLinea(linea)
    val colorScheme = esquemaPorLinea(tema.tipo, darkTheme)

    CompositionLocalProvider(LocalTemaLinea provides tema) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
