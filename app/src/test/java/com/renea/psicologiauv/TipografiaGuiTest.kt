package com.renea.psicologiauv

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.renea.psicologiauv.ui.theme.EscalaTipografica
import com.renea.psicologiauv.ui.theme.TipografiaGui
import com.renea.psicologiauv.ui.theme.Typography
import com.renea.psicologiauv.gui.EstiloGui
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TipografiaGuiTest {
    @Test fun jerarquiaDePantallaYModulo() {
        assertEquals(24.sp, TipografiaGui.tituloPantalla.fontSize)
        assertEquals(17.sp, TipografiaGui.tituloModulo.fontSize)
        assertTrue(TipografiaGui.tituloPantalla.fontSize.value > TipografiaGui.tituloModulo.fontSize.value)
        assertTrue(TipografiaGui.tituloModulo.fontSize.value > TipografiaGui.cuerpo.fontSize.value)
        assertEquals(FontWeight.Bold, TipografiaGui.tituloPantalla.fontWeight)
    }

    @Test fun todosLosRolesMaterialTienenTamanoEscalableEInterlineadoRelativo() {
        val t = Typography
        val roles = listOf(t.displayLarge, t.displayMedium, t.displaySmall,
            t.headlineLarge, t.headlineMedium, t.headlineSmall,
            t.titleLarge, t.titleMedium, t.titleSmall,
            t.bodyLarge, t.bodyMedium, t.bodySmall,
            t.labelLarge, t.labelMedium, t.labelSmall)
        assertEquals(15, roles.size)
        roles.forEach {
            assertTrue(it.fontSize.isSp)
            assertTrue(it.fontSize.value >= 11f)
            assertTrue(it.lineHeight.isEm)
            assertTrue(it.lineHeight.value >= 1.18f)
        }
    }

    @Test fun ampliarUnTextoConservaLaProporcionDelInterlineado() {
        val ampliado = Typography.bodyLarge.copy(fontSize = 21.sp)
        assertEquals(Typography.bodyLarge.lineHeight, ampliado.lineHeight)
        assertTrue(ampliado.fontSize.value * ampliado.lineHeight.value > 21f)
    }

    @Test fun tablaYCompatibilidadHistorica() {
        assertEquals(TipografiaGui.encabezadoTabla.fontSize, TipografiaGui.celdaTabla.fontSize)
        assertEquals(FontWeight.SemiBold, TipografiaGui.encabezadoTabla.fontWeight)
        assertEquals(EscalaTipografica.sp10, EstiloGui.texto10)
        assertEquals(15.sp, EstiloGui.texto15)
        assertEquals(24.sp, EstiloGui.texto24)
    }
}
