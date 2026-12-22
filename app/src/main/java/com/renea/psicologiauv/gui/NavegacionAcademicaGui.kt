package com.renea.psicologiauv.gui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renea.psicologiauv.ui.theme.TipografiaGui
import com.renea.psicologiauv.ui.theme.TokensVisuales

@Composable
internal fun BarraNavegacionAcademicaGui(
    destino: PantallasApp,
    onSeleccionar: (PantallasApp) -> Unit,
    modifier: Modifier = Modifier
) {
    val colores = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth().background(colores.background)
        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))) {
        Row(
            Modifier.fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(colores.surface)
                .border(TokensVisuales.bordeNormal, colores.outlineVariant.copy(alpha = .22f), RoundedCornerShape(24.dp))
                .padding(4.dp)
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavegacionAcademica.pestanas.forEach { pestana ->
                val activa = pestana == destino
                val (etiqueta, icono) = when (pestana) {
                    PantallasApp.CONSEJERIA -> "Consejería" to IconosAcademicosGui.Psychology
                    PantallasApp.USUARIO -> "Inicio" to IconosAcademicosGui.Home
                    PantallasApp.PENSUM -> "Pénsum" to IconosAcademicosGui.School
                    PantallasApp.PRACTICAS_INTRO -> "Prácticas" to IconosAcademicosGui.Work
                    PantallasApp.TRABAJO_GRADO -> "Grado" to IconosAcademicosGui.Description
                    else -> error("Destino no incluido en la barra académica")
                }
                ElementoBarraAcademica(etiqueta, icono, activa, { onSeleccionar(pestana) }, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ElementoBarraAcademica(
    etiqueta: String,
    icono: ImageVector,
    activa: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colores = MaterialTheme.colorScheme
    val forma = RoundedCornerShape(18.dp)
    val tinta = if (activa) colores.onPrimary else colores.onSurface
    Column(
        modifier.heightIn(min = 56.dp).clip(forma)
            .then(if (activa) Modifier.background(Brush.verticalGradient(listOf(
                colores.primary, lerp(colores.primary, colores.onPrimary, .06f)
            ))) else Modifier)
            .selectable(selected = activa, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 2.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icono, contentDescription = null, tint = tinta, modifier = Modifier.size(21.dp))
        Spacer(Modifier.height(2.dp))
        Text(etiqueta, style = TipografiaGui.etiqueta.copy(fontSize = 10.sp, lineHeight = 12.sp), color = tinta, textAlign = TextAlign.Center)
    }
}
