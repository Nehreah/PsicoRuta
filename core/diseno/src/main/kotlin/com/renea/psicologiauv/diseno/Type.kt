package com.renea.psicologiauv.diseno

import androidx.compose.material3.Typography as MaterialTypography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/** Tamaños compartidos también por la API histórica EstiloGui. */
object EscalaTipografica {
    val sp10 = 10.sp
    val sp11 = 11.sp
    val sp12 = 12.sp
    val sp13 = 13.sp
    val sp14 = 14.sp
    val sp15 = 15.sp
    val sp16 = 16.sp
    val sp17 = 17.sp
    val sp20 = 20.sp
    val sp21 = 21.sp
    val sp24 = 24.sp
    val sp28 = 28.sp
    val sp32 = 32.sp
    val sp36 = 36.sp
    val sp40 = 40.sp
}

/** Interlineado relativo: conserva la proporción si una pantalla usa copy(fontSize).
 * No fija la escala de fuente ni el color; ambos los determina el entorno de Compose.
 */
private fun estilo(tamano: androidx.compose.ui.unit.TextUnit, interlineado: Float,
                   peso: FontWeight = FontWeight.Normal, tracking: Float = 0f) = TextStyle(
    fontFamily = FontFamily.Default,
    fontWeight = peso,
    fontSize = tamano,
    lineHeight = interlineado.em,
    letterSpacing = tracking.sp
)

/** Roles visuales de PsicoRuta. Mismos tamaños en todos los temas. */
object TipografiaGui {
    private val e = EscalaTipografica
    val tituloPantalla = estilo(e.sp24, 1.25f, FontWeight.Bold)
    val subtituloPantalla = estilo(e.sp14, 1.43f)
    val tituloModulo = estilo(e.sp17, 1.30f, FontWeight.SemiBold)
    val tituloFila = estilo(e.sp14, 1.36f, FontWeight.SemiBold)
    val cuerpo = estilo(e.sp13, 1.46f)
    val cuerpoAmplio = estilo(e.sp14, 1.43f)
    val secundario = estilo(e.sp12, 1.42f)
    val encabezadoTabla = estilo(e.sp12, 1.33f, FontWeight.SemiBold)
    val celdaTabla = estilo(e.sp12, 1.33f)
    val etiqueta = estilo(e.sp11, 1.36f, FontWeight.Medium)
    val estado = estilo(e.sp12, 1.33f, FontWeight.SemiBold)
    val accion = estilo(e.sp14, 1.43f, FontWeight.SemiBold)
    val cifraDestacada = estilo(e.sp32, 1.18f, FontWeight.Bold)
    val cifraEstadistica = estilo(e.sp24, 1.20f, FontWeight.Bold)
}

/** Material 3 usa esta escala mediante PsicologiaUVTheme (Theme.kt).
 * Se evalúa de forma diferida para evitar un ciclo de inicialización estática
 * cuando TipografiaGui se usa antes de Typography (ambos comparten `estilo`).
 */
val Typography: MaterialTypography by lazy {
    MaterialTypography(
        displayLarge = estilo(EscalaTipografica.sp40, 1.20f, FontWeight.Bold),
        displayMedium = estilo(EscalaTipografica.sp36, 1.22f, FontWeight.Bold),
        displaySmall = TipografiaGui.cifraDestacada,
        headlineLarge = estilo(EscalaTipografica.sp28, 1.25f, FontWeight.Bold),
        headlineMedium = TipografiaGui.tituloPantalla,
        headlineSmall = estilo(EscalaTipografica.sp20, 1.30f, FontWeight.SemiBold),
        titleLarge = TipografiaGui.tituloModulo,
        titleMedium = estilo(EscalaTipografica.sp15, 1.33f, FontWeight.SemiBold),
        titleSmall = TipografiaGui.tituloFila,
        bodyLarge = TipografiaGui.cuerpoAmplio,
        bodyMedium = TipografiaGui.cuerpo,
        bodySmall = TipografiaGui.secundario,
        labelLarge = TipografiaGui.accion,
        labelMedium = TipografiaGui.estado,
        labelSmall = TipografiaGui.etiqueta
    )
}
