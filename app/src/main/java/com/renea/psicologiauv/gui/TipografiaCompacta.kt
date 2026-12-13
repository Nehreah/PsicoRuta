package com.renea.psicologiauv.gui

import androidx.compose.ui.unit.sp
import com.renea.psicologiauv.ui.theme.TipografiaGui

/** Roles compactos locales; no modifican la tipografía del Pensum ni la escala del sistema. */
internal object TipografiaCompacta {
    val tituloPantalla = TipografiaGui.tituloPantalla.copy(fontSize = 21.sp)
    val subtituloPantalla = TipografiaGui.subtituloPantalla.copy(fontSize = 12.sp)
    val tituloModulo = TipografiaGui.tituloModulo.copy(fontSize = 15.sp)
    val cifraHero = TipografiaGui.cifraDestacada.copy(fontSize = 27.sp)
}
