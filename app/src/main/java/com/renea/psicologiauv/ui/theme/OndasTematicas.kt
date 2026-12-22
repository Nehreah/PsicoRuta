package com.renea.psicologiauv.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.diseno.PaletaClinica
import com.renea.psicologiauv.diseno.PaletaEducativa
import com.renea.psicologiauv.diseno.PaletaInstitucional
import com.renea.psicologiauv.diseno.PaletaNeuroclinica
import com.renea.psicologiauv.diseno.PaletaOrganizacional
import com.renea.psicologiauv.diseno.PaletaSocial

/** Se usa la paleta activa, incluso cuando el perfil tiene otra línea seleccionada. */
internal fun colorOndaTematica(tipo: TipoLinea, oscuro: Boolean): Color = when (tipo) {
    TipoLinea.ORGANIZACIONAL -> if (oscuro) PaletaOrganizacional.ondaOscura else PaletaOrganizacional.ondaClara
    TipoLinea.CLINICA -> if (oscuro) PaletaClinica.ondaOscura else PaletaClinica.ondaClara
    TipoLinea.SOCIAL -> if (oscuro) PaletaSocial.ondaOscura else PaletaSocial.ondaClara
    TipoLinea.EDUCATIVA -> if (oscuro) PaletaEducativa.ondaOscura else PaletaEducativa.ondaClara
    TipoLinea.NEUROCLINICA -> if (oscuro) PaletaNeuroclinica.ondaOscura else PaletaNeuroclinica.ondaClara
    TipoLinea.NINGUNA -> if (oscuro) PaletaInstitucional.ondaOscura else PaletaInstitucional.ondaClara
}

private fun rutaOnda(puntos: List<Float>, ancho: Float, alto: Float, origenY: Float): Path =
    Path().apply {
        moveTo(puntos[0] * ancho, origenY + puntos[1] * alto)
        for (i in 2 until puntos.size step 6) {
            cubicTo(
                puntos[i] * ancho, origenY + puntos[i + 1] * alto,
                puntos[i + 2] * ancho, origenY + puntos[i + 3] * alto,
                puntos[i + 4] * ancho, origenY + puntos[i + 5] * alto
            )
        }
        lineTo(ancho, origenY + alto)
        lineTo(0f, origenY + alto)
        close()
    }

/** Fondo decorativo detrás del contenido: dos capas, sin imágenes ni animaciones continuas. */
@Composable
internal fun Modifier.ondasFondoTematico(): Modifier {
    val oscuro = LocalControlTema.current.oscuro
    val color = colorOndaTematica(LocalTemaLinea.current.tipo, oscuro)
    return drawWithCache {
        val h = GeometriaOndas.altoInferior(size.height, 260.dp.toPx())
        if (size.width <= 0f || h <= 0f) {
            onDrawBehind { }
        } else {
            val y = size.height - h
            val posterior = rutaOnda(GeometriaOndas.posterior, size.width, h, y)
            val anterior = rutaOnda(GeometriaOndas.anterior, size.width, h, y)
            // Las dos capas se funden con el fondo, sin bordes horizontales duros.
            val pincelPosterior = Brush.verticalGradient(
                0f to color.copy(alpha = if (oscuro) .78f else .70f),
                .46f to color.copy(alpha = if (oscuro) .47f else .40f),
                1f to color.copy(alpha = 0f),
                startY = y, endY = size.height
            )
            val pincelAnterior = Brush.verticalGradient(
                0f to color.copy(alpha = if (oscuro) .95f else .88f),
                .50f to color.copy(alpha = if (oscuro) .82f else .70f),
                1f to color.copy(alpha = 0f),
                startY = y, endY = size.height
            )
            onDrawBehind {
                drawPath(posterior, pincelPosterior, alpha = .13f)
                drawPath(anterior, pincelAnterior, alpha = .12f)
            }
        }
    }
}

/** Onda corta para encabezados y módulos existentes; no cambia su medida ni interacción. */
internal fun Modifier.ondaEncabezadoTematica(color: Color): Modifier = drawWithCache {
    if (size.width <= 0f || size.height <= 0f) {
        onDrawBehind { }
    } else {
        val ruta = rutaOnda(GeometriaOndas.encabezado, size.width, size.height, 0f)
        val pincel = Brush.verticalGradient(
            .36f to color.copy(alpha = .24f),
            .66f to color.copy(alpha = .16f),
            1f to color.copy(alpha = 0f),
            startY = 0f, endY = size.height
        )
        onDrawBehind { drawPath(ruta, pincel, alpha = .22f) }
    }
}
