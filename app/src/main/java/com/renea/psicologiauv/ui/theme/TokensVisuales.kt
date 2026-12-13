package com.renea.psicologiauv.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/** Escala compartida; conserva los pasos históricos para migrar sin regresiones. */
internal object EscalaVisual {
    val dp0 = 0.dp
    val dp1 = 1.dp
    val dp2 = 2.dp
    val dp3 = 3.dp
    val dp4 = 4.dp
    val dp5 = 5.dp
    val dp6 = 6.dp
    val dp7 = 7.dp
    val dp8 = 8.dp
    val dp9 = 9.dp
    val dp10 = 10.dp
    val dp11 = 11.dp
    val dp12 = 12.dp
    val dp13 = 13.dp
    val dp14 = 14.dp
    val dp15 = 15.dp
    val dp16 = 16.dp
    val dp18 = 18.dp
    val dp20 = 20.dp
    val dp22 = 22.dp
    val dp24 = 24.dp
    val dp25 = 25.dp
    val dp26 = 26.dp
    val dp28 = 28.dp
    val dp32 = 32.dp
    val dp36 = 36.dp
    val dp40 = 40.dp
    val dp44 = 44.dp
    val dp48 = 48.dp
    val dp56 = 56.dp
    val dp600 = 600.dp
}

/** Dimensiones por función, independientes del tema y de la densidad de pantalla.
 * Los componentes nuevos deben usar estos nombres, no valores dp dispersos.
 * Las pantallas existentes se migran de forma gradual en sus fases específicas.
 */
internal object TokensVisuales {
    val margenPantalla = EscalaVisual.dp12
    val margenPantallaAmplia = EscalaVisual.dp24
    val umbralPantallaAmplia = EscalaVisual.dp600
    val separacionModulos = EscalaVisual.dp12
    val separacionModulosCompacta = EscalaVisual.dp8
    val rellenoTarjeta = EscalaVisual.dp12
    val rellenoTarjetaCompacta = EscalaVisual.dp8
    val separacionContenido = EscalaVisual.dp8
    val separacionEtiquetaValor = EscalaVisual.dp4
    val separacionMinima = EscalaVisual.dp2
    val radioTarjeta = EscalaVisual.dp16
    val radioTarjetaInterna = EscalaVisual.dp12
    val radioFila = EscalaVisual.dp10
    val radioIcono = EscalaVisual.dp12
    val formaTarjeta = RoundedCornerShape(radioTarjeta)
    val formaTarjetaInterna = RoundedCornerShape(radioTarjetaInterna)
    val formaFila = RoundedCornerShape(radioFila)
    val formaIcono = RoundedCornerShape(radioIcono)
    val formaCapsula = CircleShape
    val bordeSutil = 0.8.dp
    val bordeNormal = EscalaVisual.dp1
    val bordeDestacado = EscalaVisual.dp2
    val iconoEncabezado = EscalaVisual.dp44
    val iconoEncabezadoCompacto = EscalaVisual.dp40
    val iconoPrincipal = EscalaVisual.dp24
    val iconoSecundario = EscalaVisual.dp20
    val iconoContenedorFila = EscalaVisual.dp36
    val objetivoTactilMinimo = EscalaVisual.dp48
    val alturaFilaInteractiva = objetivoTactilMinimo
    val alturaBotonPrincipal = EscalaVisual.dp56
    val grosorProgreso = EscalaVisual.dp8
    val grosorProgresoDestacado = EscalaVisual.dp10
    val separacionSegmentos = EscalaVisual.dp2
    val elevacionPlana = EscalaVisual.dp0
    val elevacionSutil = EscalaVisual.dp1
    val elevacionTarjeta = EscalaVisual.dp2
    val elevacionFlotante = EscalaVisual.dp4

    /** Ancho disponible de la ventana, en dp, no resolución física del dispositivo. */
    fun margenHorizontal(anchoVentana: androidx.compose.ui.unit.Dp) =
        if (anchoVentana >= umbralPantallaAmplia) margenPantallaAmplia else margenPantalla
}
