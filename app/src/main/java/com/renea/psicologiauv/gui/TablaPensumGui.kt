package com.renea.psicologiauv.gui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renea.psicologiauv.model.Asignatura
import com.renea.psicologiauv.ui.theme.AprobadoColor
import com.renea.psicologiauv.ui.theme.TipografiaGui

/** Cuatro columnas estables; las filas crecen si el nombre o la escala de texto lo exige. */
@Composable
internal fun TablaPensumGui(
    materias: List<Asignatura>,
    onMateriaClick: (Asignatura) -> Unit,
    modifier: Modifier = Modifier,
    esHistorica: (Asignatura) -> Boolean = { false },
    materiaResaltada: Asignatura? = null
) {
    val scheme = MaterialTheme.colorScheme
    // Mantener las filas compactas de la referencia en escala normal; ofrecer una
    // superficie de interacción mayor cuando el usuario amplía el texto del sistema.
    val alturaFila = if (androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.2f) 48.dp else 0.dp
    TarjetaTematicaGui(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth()
                .background(lerp(scheme.surfaceContainerHighest, scheme.primary, .15f))
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val estilo = TipografiaGui.encabezadoTabla.copy(fontSize = 13.sp)
            Text("Asignatura", Modifier.weight(55f), style = estilo, color = scheme.onSurface)
            Text("Código", Modifier.weight(24f), style = estilo, color = scheme.onSurface, textAlign = TextAlign.Center)
            Text("Cr", Modifier.weight(8f), style = estilo, color = scheme.onSurface, textAlign = TextAlign.Center)
            Text("Nota", Modifier.weight(13f), style = estilo, color = scheme.onSurface, textAlign = TextAlign.Center)
        }
        materias.forEachIndexed { indice, materia ->
            val historica = esHistorica(materia)
            if (indice > 0) HorizontalDivider(Modifier.padding(horizontal = 10.dp),
                color = scheme.outlineVariant.copy(alpha = .65f))
            Row(
                Modifier.fillMaxWidth().heightIn(min = alturaFila)
                    .then(if (materia == materiaResaltada) Modifier.background(scheme.primaryContainer.copy(alpha = .65f)) else Modifier)
                    .then(if (historica) Modifier else Modifier.clickable(role = Role.Button) { onMateriaClick(materia) })
                    .padding(horizontal = 10.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val estilo = TipografiaGui.celdaTabla.copy(fontSize = 13.sp, lineHeight = 16.sp)
                Column(Modifier.weight(55f).padding(end = 5.dp)) {
                    Text(materia.nombre, style = estilo, color = scheme.onSurface)
                }
                Text(materia.codigo.trim(), Modifier.weight(24f), style = estilo.copy(fontSize = 12.sp),
                    color = scheme.onSurfaceVariant, textAlign = TextAlign.Center)
                Text(materia.creditos.toString(), Modifier.weight(8f), style = estilo,
                    color = scheme.onSurface, textAlign = TextAlign.Center)
                Column(Modifier.weight(13f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(materia.textoNota(), style = estilo, color = scheme.onSurface,
                        fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
                    if (materia.aprobo()) Icon(Icons.Default.CheckCircle, "Asignatura aprobada",
                        modifier = Modifier.size(12.dp), tint = AprobadoColor)
                }
            }
        }
    }
}
