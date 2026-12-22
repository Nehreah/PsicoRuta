package com.renea.psicologiauv.ui.theme

import androidx.compose.ui.graphics.Color
import com.renea.psicologiauv.diseno.PaletaClinica
import com.renea.psicologiauv.diseno.PaletaEducativa
import com.renea.psicologiauv.diseno.PaletaInstitucional
import com.renea.psicologiauv.diseno.PaletaNeuroclinica
import com.renea.psicologiauv.diseno.PaletaOrganizacional
import com.renea.psicologiauv.diseno.PaletaSocial

/** La iconografía decorativa usa la línea del tema activo, nunca la línea consultada. */
internal data class ColoresIconoTematico(val inicio: Color, val fin: Color) {
    val contenido: Color get() = Color.White
}

/** Los seis degradados son opacos y mantienen el contraste del pictograma en ambos modos. */
internal fun coloresIconoTematico(tipo: TipoLinea): ColoresIconoTematico = when (tipo) {
    TipoLinea.ORGANIZACIONAL -> ColoresIconoTematico(PaletaOrganizacional.iconoInicio, PaletaOrganizacional.iconoFin)
    TipoLinea.CLINICA -> ColoresIconoTematico(PaletaClinica.iconoInicio, PaletaClinica.iconoFin)
    TipoLinea.SOCIAL -> ColoresIconoTematico(PaletaSocial.iconoInicio, PaletaSocial.iconoFin)
    TipoLinea.EDUCATIVA -> ColoresIconoTematico(PaletaEducativa.iconoInicio, PaletaEducativa.iconoFin)
    TipoLinea.NEUROCLINICA -> ColoresIconoTematico(PaletaNeuroclinica.iconoInicio, PaletaNeuroclinica.iconoFin)
    TipoLinea.NINGUNA -> ColoresIconoTematico(PaletaInstitucional.iconoInicio, PaletaInstitucional.iconoFin)
}
