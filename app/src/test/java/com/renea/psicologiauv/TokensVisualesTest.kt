package com.renea.psicologiauv

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.gui.EstiloGui
import com.renea.psicologiauv.ui.theme.TokensVisuales
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TokensVisualesTest {
    @Test
    fun conservaEspaciadosHistoricos() {
        assertEquals(0.dp, EstiloGui.espacio0)
        assertEquals(1.dp, EstiloGui.espacio1)
        assertEquals(2.dp, EstiloGui.espacio2)
        assertEquals(3.dp, EstiloGui.espacio3)
        assertEquals(4.dp, EstiloGui.espacio4)
        assertEquals(5.dp, EstiloGui.espacio5)
        assertEquals(6.dp, EstiloGui.espacio6)
        assertEquals(7.dp, EstiloGui.espacio7)
        assertEquals(8.dp, EstiloGui.espacio8)
        assertEquals(9.dp, EstiloGui.espacio9)
        assertEquals(10.dp, EstiloGui.espacio10)
        assertEquals(12.dp, EstiloGui.espacio12)
        assertEquals(13.dp, EstiloGui.espacio13)
        assertEquals(14.dp, EstiloGui.espacio14)
        assertEquals(16.dp, EstiloGui.espacio16)
    }

    @Test
    fun conservaRadiosHistoricos() {
        assertEquals(RoundedCornerShape(10.dp), EstiloGui.radio10)
        assertEquals(RoundedCornerShape(12.dp), EstiloGui.radio12)
        assertEquals(RoundedCornerShape(14.dp), EstiloGui.radio14)
        assertEquals(RoundedCornerShape(15.dp), EstiloGui.radio15)
        assertEquals(RoundedCornerShape(16.dp), EstiloGui.radio16)
        assertEquals(RoundedCornerShape(18.dp), EstiloGui.radio18)
        assertEquals(RoundedCornerShape(20.dp), EstiloGui.radio20)
        assertEquals(RoundedCornerShape(22.dp), EstiloGui.radio22)
        assertEquals(RoundedCornerShape(24.dp), EstiloGui.radio24)
        assertEquals(RoundedCornerShape(25.dp), EstiloGui.radio25)
        assertEquals(RoundedCornerShape(26.dp), EstiloGui.radio26)
        assertEquals(RoundedCornerShape(28.dp), EstiloGui.radio28)
    }

    @Test
    fun jerarquiaDeMedidasYAccesibilidad() {
        with(TokensVisuales) {
            assertEquals(12.dp, margenPantalla)
            assertEquals(16.dp, radioTarjeta)
            assertEquals(48.dp, objetivoTactilMinimo)
            assertTrue(alturaFilaInteractiva >= objetivoTactilMinimo)
            assertTrue(alturaBotonPrincipal >= objetivoTactilMinimo)
            assertTrue(radioTarjeta > radioTarjetaInterna)
            assertTrue(radioTarjetaInterna > radioFila)
            assertTrue(bordeSutil < bordeNormal && bordeNormal < bordeDestacado)
            assertTrue(grosorProgreso < grosorProgresoDestacado)
            assertTrue(separacionModulosCompacta < separacionModulos)
            assertEquals(RoundedCornerShape(16.dp), formaTarjeta)
        }
    }

    @Test
    fun margenDependeDelAnchoDisponible() {
        assertEquals(12.dp, TokensVisuales.margenHorizontal(320.dp))
        assertEquals(12.dp, TokensVisuales.margenHorizontal(599.dp))
        assertEquals(24.dp, TokensVisuales.margenHorizontal(600.dp))
        assertEquals(24.dp, TokensVisuales.margenHorizontal(840.dp))
    }
}
