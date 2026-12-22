package com.renea.psicologiauv.gui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.R

internal enum class ArteRuta { PRACTICAS, GRADO, CALENDARIO, GUIA, APOYO, MAPA }

@Composable
internal fun IlustracionRuta(arte: ArteRuta, modifier: Modifier = Modifier) {
    val atlas = ImageBitmap.imageResource(R.drawable.ruta_ilustraciones)
    Canvas(modifier) {
        val w = atlas.width / 3
        val h = atlas.height / 2
        val lado = size.minDimension.toInt()
        drawImage(atlas, srcOffset = IntOffset(arte.ordinal % 3 * w, arte.ordinal / 3 * h),
            srcSize = IntSize(w, h), dstSize = IntSize(lado, lado))
    }
}

@Composable
internal fun ResumenRuta(arte: ArteRuta, titulo: String, texto: String, accion: (@Composable () -> Unit)? = null) {
    TarjetaTematicaGui(Modifier.fillMaxWidth(), VarianteTarjetaGui.DESTACADA) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(texto, style = MaterialTheme.typography.bodyMedium)
                }
                IlustracionRuta(arte, Modifier.size(92.dp))
            }
            accion?.invoke()
        }
    }
}
