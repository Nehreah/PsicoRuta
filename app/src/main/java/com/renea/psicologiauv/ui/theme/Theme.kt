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

internal fun esquemaPorLinea(tipo: TipoLinea, oscuro: Boolean): ColorScheme =
    tipo.aPaletaDiseno().esquema(oscuro)

internal fun TipoLinea.aPaletaDiseno(): com.renea.psicologiauv.diseno.PaletaDiseno = when (this) {
    TipoLinea.ORGANIZACIONAL -> com.renea.psicologiauv.diseno.PaletaDiseno.ORGANIZACIONAL
    TipoLinea.CLINICA -> com.renea.psicologiauv.diseno.PaletaDiseno.CLINICA
    TipoLinea.SOCIAL -> com.renea.psicologiauv.diseno.PaletaDiseno.SOCIAL
    TipoLinea.EDUCATIVA -> com.renea.psicologiauv.diseno.PaletaDiseno.EDUCATIVA
    TipoLinea.NEUROCLINICA -> com.renea.psicologiauv.diseno.PaletaDiseno.NEUROCLINICA
    TipoLinea.NINGUNA -> com.renea.psicologiauv.diseno.PaletaDiseno.INSTITUCIONAL
}

@Composable
fun PsicologiaUVTheme(
    linea: String? = null,
    darkTheme: Boolean = isSystemInDarkTheme(),
    paletaForzada: com.renea.psicologiauv.diseno.PaletaDiseno? = null,
    content: @Composable () -> Unit
) {
    val temaBase = obtenerTemaLinea(linea)
    val tema = if (paletaForzada != null) {
        obtenerTemaLinea(paletaForzada.aNombreLinea())
    } else {
        temaBase
    }
    val colorScheme = (paletaForzada ?: tema.tipo.aPaletaDiseno()).esquema(darkTheme)

    CompositionLocalProvider(LocalTemaLinea provides tema) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

private fun com.renea.psicologiauv.diseno.PaletaDiseno.aNombreLinea(): String? = when (this) {
    com.renea.psicologiauv.diseno.PaletaDiseno.CLINICA -> "Clínica"
    com.renea.psicologiauv.diseno.PaletaDiseno.EDUCATIVA -> "Educativa"
    com.renea.psicologiauv.diseno.PaletaDiseno.ORGANIZACIONAL -> "Organizacional"
    com.renea.psicologiauv.diseno.PaletaDiseno.SOCIAL -> "Social"
    com.renea.psicologiauv.diseno.PaletaDiseno.NEUROCLINICA -> "Neuroclínica"
    com.renea.psicologiauv.diseno.PaletaDiseno.INSTITUCIONAL -> null
}
