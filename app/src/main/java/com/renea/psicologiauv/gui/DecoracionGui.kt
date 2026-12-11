package com.renea.psicologiauv.gui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Color

@Composable
internal fun Modifier.ondasPensum(): Modifier = ondasGui(MaterialTheme.colorScheme.primary)

internal fun Modifier.ondasGui(color: Color): Modifier = drawBehind {
    val w = size.width
    val h = size.height
    for (i in 0..1) {
        val y = h * (0.77f + i * 0.10f)
        val path = Path().apply {
            moveTo(0f, y)
            cubicTo(w * .22f, y - h * .13f, w * .35f, h * 1.08f, w * .62f, y + h * .06f)
            cubicTo(w * .82f, y - h * .14f, w * .90f, y - h * .12f, w, y)
            lineTo(w, h); lineTo(0f, h); close()
        }
        drawPath(path, color.copy(alpha = .07f + i * .025f))
    }
}
