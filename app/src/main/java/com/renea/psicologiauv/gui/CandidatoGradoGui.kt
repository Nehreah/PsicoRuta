package com.renea.psicologiauv.gui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.ui.theme.TipografiaGui
import com.renea.psicologiauv.ui.theme.TokensVisuales

internal data class RequisitoGradoGui(val titulo: String, val cumple: Boolean, val detalle: String? = null)

@Composable
internal fun EstadoCandidaturaGradoGui(cumple: Boolean, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val oscuro = scheme.surface.luminance() < .5f
    val fondo = if (cumple) {
        if (oscuro) Color(0xFF173D29) else Color(0xFFDCEFE2)
    } else scheme.errorContainer
    val tinta = if (cumple) {
        if (oscuro) Color(0xFFB5EDC8) else Color(0xFF146C36)
    } else scheme.onErrorContainer
    Surface(modifier.fillMaxWidth(), shape = TokensVisuales.formaTarjeta,
        color = fondo, contentColor = tinta, border = BorderStroke(1.dp, tinta.copy(alpha = .65f))) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(if (cumple) IconosAcademicosGui.EmojiEvents else IconosAcademicosGui.Clock,
                contentDescription = null, modifier = Modifier.size(28.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(if (cumple) "Eres candidato a grado" else "Aún no eres candidato a grado",
                    style = TipografiaCompacta.tituloModulo)
                Text(if (cumple) "Ahora puedes dirigirte con tu director de programa y empezar el proceso."
                    else "Todavía tienes requisitos pendientes para iniciar el proceso de grado.",
                    style = TipografiaGui.cuerpo)
            }
        }
    }
}

@Composable
internal fun RequisitosGradoGui(requisitos: List<RequisitoGradoGui>, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    TarjetaTematicaGui(modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                IconoTematicoGui(IconosAcademicosGui.Medal, tamano = 28.dp, tamanoIcono = 18.dp)
                Column(Modifier.weight(1f)) {
                    Text("Requisitos de grado", style = TipografiaCompacta.tituloModulo)
                    Text("${requisitos.count { it.cumple }} / ${requisitos.size} cumplidos",
                        style = TipografiaGui.secundario, color = scheme.onSurfaceVariant)
                }
            }
            requisitos.forEach { requisito ->
                TarjetaTematicaGui(Modifier.fillMaxWidth(), VarianteTarjetaGui.INTERNA) {
                    Row(Modifier.fillMaxWidth().padding(7.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val tinta = if (requisito.cumple) {
                            if (scheme.surface.luminance() < .5f) Color(0xFF9DE5B4) else Color(0xFF146C36)
                        } else scheme.error
                        Icon(if (requisito.cumple) Icons.Filled.CheckCircle else Icons.Filled.Close,
                            contentDescription = null, tint = tinta, modifier = Modifier.size(18.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(requisito.titulo, style = TipografiaGui.tituloFila)
                            requisito.detalle?.let { Text(it, style = TipografiaGui.secundario, color = scheme.onSurfaceVariant) }
                            IndicadorCumplimientoGui(requisito.cumple)
                        }
                    }
                }
            }
        }
    }
}
