package com.renea.psicologiauv.mapa

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.min
import kotlin.math.roundToInt
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.IntOffset

@Composable
internal fun Plano(
    campus: Campus, visibles: List<Edificio>, destino: Edificio?, ruta: Ruta?,
    gps: Punto?, grande: Boolean, modifier: Modifier, alTocar: (Edificio?) -> Unit
) {
    val foco = remember(visibles, destino, ruta) {
        val objetos = when {
            ruta != null -> ruta.puntos + destino.orEmptyForma()
            destino != null && grande -> destino.forma
            visibles.isNotEmpty() -> visibles.flatMap { it.forma }
            else -> campus.limite
        }
        val x = objetos.minOf { it.x }
        val y = objetos.minOf { it.y }
        val w = objetos.maxOf { it.x } - x
        val h = objetos.maxOf { it.y } - y
        listOf(x + w/2, y + h/2, w.coerceAtLeast(170.0), h.coerceAtLeast(130.0))
    }
    var zoom by remember(destino, grande) { mutableFloatStateOf(1f) }
    var pan by remember(destino, grande) { mutableStateOf(Offset.Zero) }
    val etiquetas = remember { mutableMapOf<Edificio, Offset>() }
    val tocar by rememberUpdatedState(alTocar)
    val gestos = if (!grande) Modifier else Modifier.pointerInput(destino) {
        detectTransformGestures { centro, cambio, factor, _ ->
            val z = (zoom * factor).coerceIn(.12f, 10f)
            val ancla = centro - Offset(size.width / 2f, size.height / 2f)
            pan = ancla + (pan - ancla) * (z / zoom) + cambio
            zoom = z
        }
    }
    val paquete by MapasLocales.estado.collectAsState()
    var tam by remember { mutableStateOf(IntSize.Zero) }
    val teselas = fondoLocal(paquete.archivo?.takeIf { paquete.activo },tam,foco,pan,zoom)
    Canvas(modifier.onSizeChanged { tam = it }.background(Color(0xFFE1EDDE)).then(gestos)
        .semantics { contentDescription = "Campus Meléndez. " + visibles.joinToString { it.id } }
        .pointerInput(grande) {
            detectTapGestures(onDoubleTap = { zoom = 1f; pan = Offset.Zero }) { p ->
                val e = etiquetas.minByOrNull { (it.value - p).getDistance() }
                tocar(e?.takeIf { (it.value - p).getDistance() <= 26.dp.toPx() }?.key)
            }
        }) {
        val escala = min(size.width / foco[2], size.height / foco[3]).toFloat() * .78f * zoom
        fun pt(p: Punto) = center + pan + Offset((p.x-foco[0]).toFloat(), (p.y-foco[1]).toFloat()) * escala
        fun linea(ps: List<Punto>) = Path().apply {
            ps.forEachIndexed { i, p ->
                val v = pt(p)
                if (i == 0) moveTo(v.x,v.y) else lineTo(v.x,v.y)
            }
        }
        if (teselas.isNotEmpty()) {
            teselas.forEach { t ->
                val a = pt(t.desde)
                val b = pt(t.hasta)
                val izquierda = a.x.roundToInt()
                val arriba = a.y.roundToInt()
                drawImage(t.imagen, dstOffset=IntOffset(izquierda,arriba),
                    dstSize=IntSize(b.x.roundToInt()-izquierda,b.y.roundToInt()-arriba))
            }
        } else {
            drawPath(linea(campus.limite), Color(0xFFCFE4C5))
            campus.lagos.forEach { drawPath(linea(it), Color(0xFF90C9DD)) }
            val nodos = campus.puntos.map { pt(it) }
            val caminos = Path()
            val vias = Path()
            campus.tramos.forEach { t ->
                val a = nodos[t.a]; val b = nodos[t.b]
                val path = if (t.servicio) vias else caminos
                path.moveTo(a.x,a.y); path.lineTo(b.x,b.y)
            }
            drawPath(vias,Color(0xFFECE9DC),style=Stroke(5.dp.toPx(),cap=StrokeCap.Round))
            drawPath(caminos,Color.White,style=Stroke(2.dp.toPx(),cap=StrokeCap.Round))
        }
        val verde = Color(0xFF15593E)
        visibles.forEach { e ->
            val huella = linea(e.forma)
            drawPath(huella, if (e == destino) Color(0xFF84BE97) else Color(0xFFEBE3D6))
            drawPath(huella, verde, style=Stroke(1.dp.toPx()))
        }
        ruta?.let {
            val trazo = linea(it.puntos)
            drawPath(trazo,Color.White,style=Stroke(7.dp.toPx(),cap=StrokeCap.Round,join=StrokeJoin.Round))
            drawPath(trazo,verde,style=Stroke(4.dp.toPx(),cap=StrokeCap.Round,join=StrokeJoin.Round))
            drawCircle(verde,5.dp.toPx(),pt(it.puntos.first()))
        }
        val tinta = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            textSize = 12.dp.toPx()
            isFakeBoldText = true
        }
        etiquetas.clear()
        visibles.sortedBy { it != destino }.forEach { e ->
            val c = pt(e.centro)
            var pos = c
            for (dy in listOf(0, -28, 28, -56, 56)) {
                val u = c + Offset(0f,dy.dp.toPx())
                if (u.y in 11.dp.toPx()..(size.height-11.dp.toPx()) &&
                    etiquetas.values.none { (it-u).getDistance()<27.dp.toPx() }) { pos=u; break }
            }
            etiquetas[e] = pos
            if (pos != c) drawLine(verde,c,pos,1.dp.toPx())
            val fondo = if (e == destino) verde else Color.White
            drawRoundRect(fondo,pos-Offset(19.dp.toPx(),11.dp.toPx()),
                androidx.compose.ui.geometry.Size(38.dp.toPx(),22.dp.toPx()),
                androidx.compose.ui.geometry.CornerRadius(8.dp.toPx()))
            tinta.color = (if (e == destino) Color.White else verde).toArgb()
            drawContext.canvas.nativeCanvas.drawText(e.id,pos.x,pos.y+4.dp.toPx(),tinta)
        }
        gps?.let {
            drawCircle(Color.White,7.dp.toPx(),pt(it))
            drawCircle(Color(0xFF2374D4),5.dp.toPx(),pt(it))
        }
    }
}

private fun Edificio?.orEmptyForma() = this?.forma.orEmpty()
