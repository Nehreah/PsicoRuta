package com.renea.psicologiauv.mapa

import android.graphics.Paint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.min
import kotlin.math.roundToInt

private data class PaletaMapa(
    val fondo: Color,
    val campus: Color,
    val agua: Color,
    val via: Color,
    val camino: Color,
    val edificioOtro: Color,
    val bordeOtro: Color,
    val edificioPropio: Color,
    val bordePropio: Color,
    val destino: Color,
    val bordeDestino: Color,
    val rutaCasco: Color,
    val ruta: Color,
    val guia: Color,
    val etiquetaFondo: Color,
    val etiquetaTexto: Color,
    val etiquetaDestinoFondo: Color,
    val etiquetaDestinoTexto: Color,
    val gpsHalo: Color,
    val gps: Color,
    val veloTeselas: Color
)

private fun paletaMapa(s: ColorScheme): PaletaMapa {
    val oscuro = s.surface.luminance() < .5f
    return PaletaMapa(
        fondo = s.surfaceContainerLow,
        campus = if (oscuro) Color(0xFF173D39) else Color(0xFFDDEEDB),
        agua = if (oscuro) Color(0xFF205E8B) else Color(0xFF93CDF0),
        via = s.outlineVariant,
        camino = if (oscuro) Color(0xFF789795) else Color.White,
        edificioOtro = lerp(s.surfaceContainerLow, s.surfaceContainerHighest, .55f),
        bordeOtro = s.outlineVariant,
        edificioPropio = s.secondaryContainer,
        bordePropio = s.primary,
        destino = s.primaryContainer,
        bordeDestino = s.primary,
        rutaCasco = if (oscuro) Color(0xFF0A192E) else Color.White,
        ruta = s.primary,
        guia = s.outline,
        etiquetaFondo = s.secondaryContainer,
        etiquetaTexto = s.onSecondaryContainer,
        etiquetaDestinoFondo = s.primary,
        etiquetaDestinoTexto = s.onPrimary,
        gpsHalo = s.surfaceContainerLowest,
        gps = if (oscuro) Color(0xFF2181FF) else Color(0xFF1262D6),
        veloTeselas = if (oscuro) s.surfaceContainerLowest.copy(alpha = .32f)
        else s.primary.copy(alpha = .05f)
    )
}

@Composable
internal fun Plano(
    campus: Campus, visibles: List<Edificio>, destino: Edificio?, ruta: Ruta?,
    gps: Punto?, grande: Boolean, vistaCompleta: Boolean, modifier: Modifier,
    centrar: Boolean = false, orientar: Boolean = false, precision: Float? = null,
    reinicio: Int = 0, alTocar: (Edificio?) -> Unit
) {
    val colores = paletaMapa(MaterialTheme.colorScheme)
    val seguimiento = !vistaCompleta && (centrar || ruta != null)
    val anclaGps = if (seguimiento) (if (centrar) gps else null) ?: ruta?.puntos?.firstOrNull() else null
    val giro = remember { Animatable(0f) }
    val angulo = if (orientar && !vistaCompleta) ruta?.let { giroCamino(it.puntos) } else null
    LaunchedEffect(angulo) {
        giro.animateTo(giroCorto(giro.value, angulo ?: 0f), tween(490))
    }
    val foco = remember(visibles, destino, ruta, vistaCompleta, anclaGps) {
        if (anclaGps != null) {
            val radio = if (ruta != null) 74.0 else 125.0
            return@remember listOf(anclaGps.x, anclaGps.y, radio * 2, radio * 2)
        }
        val objetos = if (vistaCompleta) {
            if (ruta != null) ruta.puntos + destino.orEmptyForma() else campus.limite
        } else when {
            ruta != null -> ruta.puntos + destino.orEmptyForma()
            destino != null && grande -> destino.forma
            visibles.isNotEmpty() -> visibles.flatMap { it.forma }
            else -> campus.limite
        }
        val x = objetos.minOf { it.x }
        val y = objetos.minOf { it.y }
        val w = objetos.maxOf { it.x } - x
        val h = objetos.maxOf { it.y } - y
        listOf(x + w / 2, y + h / 2, w.coerceAtLeast(170.0), h.coerceAtLeast(130.0))
    }
    var zoom by remember(destino, grande, vistaCompleta, reinicio, seguimiento) { mutableFloatStateOf(1f) }
    var pan by remember(destino, grande, vistaCompleta, reinicio, seguimiento) { mutableStateOf(Offset.Zero) }
    val etiquetas = remember { mutableMapOf<Edificio, Offset>() }
    val centros = remember { mutableMapOf<Edificio, Offset>() }
    val formas = remember { mutableMapOf<Edificio, List<Offset>>() }
    val tocar by rememberUpdatedState(alTocar)
    val gestos = if (!grande) Modifier else Modifier.pointerInput(campus, destino, grande, vistaCompleta, reinicio, seguimiento) {
        detectTransformGestures { centro, cambio, factor, _ ->
            val z = (zoom * factor).coerceIn(.12f, 10f)
            val ancla = centro - Offset(size.width / 2f, size.height / 2f)
            pan = ancla + (pan - ancla) * (z / zoom) + cambio
            zoom = z
        }
    }
    val paquete by MapasLocales.estado.collectAsState()
    var tam by remember { mutableStateOf(IntSize.Zero) }
    val teselas = fondoLocal(paquete.archivo?.takeIf { paquete.activo }, tam, foco, pan, zoom, orientar && !vistaCompleta)
    Canvas(modifier.onSizeChanged { tam = it }.background(colores.fondo).then(gestos)
        .semantics {
            contentDescription = "Campus Meléndez. " +
                visibles.joinToString { it.id } + ". Toca un edificio para ver su información."
        }
        .pointerInput(campus, destino, grande, vistaCompleta, reinicio, seguimiento) {
            detectTapGestures(
                onDoubleTap = {
                    zoom = 1f
                    pan = Offset.Zero
                }
            ) { p ->
                val radioEtiqueta = 26.dp.toPx()
                val porEtiqueta = etiquetas.entries
                    .filter { (it.value - p).getDistance() <= radioEtiqueta }
                    .minByOrNull { (it.value - p).getDistance() }
                val porForma = formas.entries.reversed().firstOrNull { (_, forma) ->
                    dentroPoligono(forma, p)
                }
                val radioCentro = 18.dp.toPx()
                val porCentro = centros.entries
                    .filter { (it.value - p).getDistance() <= radioCentro }
                    .minByOrNull { (it.value - p).getDistance() }
                tocar((porEtiqueta ?: porForma ?: porCentro)?.key)
            }
        }) {
        val escala = min(size.width / foco[2], size.height / foco[3]).toFloat() * .78f * zoom
        val pivot = center + pan
        val rad = Math.toRadians(giro.value.toDouble())
        val co = cos(rad).toFloat()
        val si = sin(rad).toFloat()
        fun plano(p: Punto) = pivot +
            Offset((p.x - foco[0]).toFloat(), (p.y - foco[1]).toFloat()) * escala
        fun pt(p: Punto): Offset {
            val d = plano(p) - pivot
            return pivot + Offset(co*d.x - si*d.y, si*d.x + co*d.y)
        }
        fun linea(ps: List<Punto>) = Path().apply {
            ps.forEachIndexed { i, p ->
                val v = pt(p)
                if (i == 0) moveTo(v.x, v.y) else lineTo(v.x, v.y)
            }
        }
        if (teselas.isNotEmpty()) {
            rotate(giro.value, pivot) {
              teselas.forEach { t ->
                val a = plano(t.desde)
                val b = plano(t.hasta)
                val izquierda = a.x.roundToInt()
                val arriba = a.y.roundToInt()
                drawImage(t.imagen, dstOffset = IntOffset(izquierda, arriba),
                    dstSize = IntSize(b.x.roundToInt() - izquierda, b.y.roundToInt() - arriba))
            }
            }
            drawRect(colores.veloTeselas)
        } else {
            val terreno = linea(campus.limite).apply { close() }
            drawPath(terreno, colores.campus)
            campus.lagos.forEach {
                drawPath(linea(it).apply { close() }, colores.agua)
            }
            val nodos = campus.puntos.map { pt(it) }
            val caminos = Path()
            val vias = Path()
            campus.tramos.forEach { t ->
                val a = nodos[t.a]
                val b = nodos[t.b]
                val path = if (t.servicio) vias else caminos
                path.moveTo(a.x, a.y)
                path.lineTo(b.x, b.y)
            }
            drawPath(vias, colores.via, style = Stroke(5.dp.toPx(), cap = StrokeCap.Round))
            drawPath(caminos, colores.camino, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
        }
        etiquetas.clear()
        centros.clear()
        formas.clear()
        val todos = campus.edificios.values.sortedBy {
            when {
                it == destino -> 2
                it in visibles -> 1
                else -> 0
            }
        }
        todos.forEach { e ->
            val forma = e.forma.map { pt(it) }
            formas[e] = forma
            centros[e] = pt(e.centro)
            val huella = Path().apply {
                forma.forEachIndexed { i, v ->
                    if (i == 0) moveTo(v.x, v.y) else lineTo(v.x, v.y)
                }
                close()
            }
            val esDestino = e == destino
            val esPropio = e in visibles
            drawPath(
                huella,
                when {
                    esDestino -> colores.destino
                    esPropio -> colores.edificioPropio
                    else -> colores.edificioOtro
                }
            )
            drawPath(
                huella,
                when {
                    esDestino -> colores.bordeDestino
                    esPropio -> colores.bordePropio
                    else -> colores.bordeOtro
                },
                style = Stroke(
                    when {
                        esDestino -> 2.dp.toPx()
                        esPropio -> 1.5.dp.toPx()
                        else -> 1.dp.toPx()
                    }
                )
            )
        }
        ruta?.let {
            val trazo = linea(it.puntos)
            drawPath(trazo, colores.rutaCasco,
                style = Stroke(7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(trazo, colores.ruta,
                style = Stroke(4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            val origen = pt(it.puntos.first())
            drawCircle(colores.rutaCasco, 8.dp.toPx(), origen)
            drawCircle(colores.ruta, 5.dp.toPx(), origen)
            var desde = 0f
            it.puntos.zipWithNext().forEach { (a, b) ->
                val inicio = pt(a)
                val fin = pt(b)
                val delta = fin - inicio
                val longitud = delta.getDistance()
                desde += longitud
                if (desde >= 54.dp.toPx() && longitud > 9.dp.toPx()) {
                    val centro = (inicio + fin) * .5f
                    val u = delta / longitud
                    val ala = Offset(-u.y, u.x) * 4.dp.toPx()
                    val base = centro - u * 3.dp.toPx()
                    val punta = centro + u * 3.dp.toPx()
                    for (extremo in listOf(base+ala,base-ala)) {
                        drawLine(colores.rutaCasco, extremo, punta, 4.dp.toPx(), StrokeCap.Round)
                        drawLine(colores.ruta, extremo, punta, 2.dp.toPx(), StrokeCap.Round)
                    }
                    desde = 0f
                }
            }
            val fin = pt(it.puntos.last())
            drawCircle(colores.rutaCasco, 10.dp.toPx(), fin)
            drawCircle(colores.ruta, 7.dp.toPx(), fin)
            drawCircle(colores.rutaCasco, 3.dp.toPx(), fin)
        }
        if (vistaCompleta && grande && ruta == null) campus.puertas.forEach { puerta ->
            val centro = pt(campus.puntos[puerta.nodo])
            drawCircle(Color.White, 6.dp.toPx(), centro)
            drawCircle(colores.ruta, 4.dp.toPx(), centro)
        }
        val tinta = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            textSize = 12.dp.toPx()
            isFakeBoldText = true
        }
        visibles.sortedBy { it != destino }.forEach { e ->
            val c = pt(e.centro)
            var pos = c
            for (dy in listOf(0, -28, 28, -56, 56)) {
                val u = c + Offset(0f, dy.dp.toPx())
                if (u.y in 11.dp.toPx()..(size.height - 11.dp.toPx()) &&
                    etiquetas.values.none { (it - u).getDistance() < 27.dp.toPx() }
                ) {
                    pos = u
                    break
                }
            }
            etiquetas[e] = pos
            if (pos != c) drawLine(colores.guia, c, pos, 1.dp.toPx())
            val fondo = if (e == destino) colores.etiquetaDestinoFondo else colores.etiquetaFondo
            val texto = if (e == destino) colores.etiquetaDestinoTexto else colores.etiquetaTexto
            val tamEtiqueta = Size(38.dp.toPx(), 22.dp.toPx())
            val esquina = CornerRadius(8.dp.toPx())
            val origen = pos - Offset(19.dp.toPx(), 11.dp.toPx())
            drawRoundRect(fondo, origen, tamEtiqueta, esquina)
            drawRoundRect(
                if (e == destino) colores.bordeDestino else colores.bordePropio,
                origen,
                tamEtiqueta,
                esquina,
                style = Stroke(1.dp.toPx())
            )
            tinta.color = texto.toArgb()
            drawContext.canvas.nativeCanvas.drawText(e.id, pos.x, pos.y + 4.dp.toPx(), tinta)
        }
        gps?.let {
            val c = pt(it)
            val radio = ((precision ?: 8f) * escala).coerceAtLeast(13.dp.toPx())
            drawCircle(colores.gps.copy(alpha=.16f), radio, c)
            drawCircle(colores.gps.copy(alpha=.5f), radio, c, style = Stroke(1.dp.toPx()))
            drawCircle(Color.White, 9.dp.toPx(), c)
            drawCircle(colores.gps, 6.5.dp.toPx(), c)
            if (angulo != null && centrar) {
                val punta = Path().apply {
                    moveTo(c.x, c.y - 22.dp.toPx())
                    lineTo(c.x - 6.dp.toPx(), c.y - 12.dp.toPx())
                    lineTo(c.x + 6.dp.toPx(), c.y - 12.dp.toPx())
                    close()
                }
                drawPath(punta, Color.White, style=Stroke(3.dp.toPx(), join=StrokeJoin.Round))
                drawPath(punta,colores.gps)
            }
        }
    }
}

private fun dentroPoligono(forma: List<Offset>, p: Offset): Boolean {
    if (forma.size < 3) return false
    var interior = false
    var j = forma.lastIndex
    for (i in forma.indices) {
        val a = forma[i]
        val b = forma[j]
        if ((a.y > p.y) != (b.y > p.y) &&
            p.x < (b.x - a.x) * (p.y - a.y) / (b.y - a.y) + a.x
        ) interior = !interior
        j = i
    }
    return interior
}

private fun Edificio?.orEmptyForma() = this?.forma.orEmpty()
