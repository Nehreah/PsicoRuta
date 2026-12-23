package com.renea.psicologiauv.gui

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import com.renea.psicologiauv.data.PreferenciaPaleta
import com.renea.psicologiauv.diseno.PaletaDiseno
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.data.ModoTema

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PanelPreferenciasRuta(
    actual: ModoTema,
    cerrar: () -> Unit,
    aplicar: (ModoTema) -> Unit,
    acciones: @Composable () -> Unit
) {
    ModalBottomSheet(onDismissRequest = cerrar, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Text("Configuración", style = MaterialTheme.typography.headlineSmall)
            Text("Modo de pantalla", Modifier.padding(vertical = 10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(ModoTema.CLARO, ModoTema.OSCURO, ModoTema.SISTEMA).forEach { modo ->
                    FilterChip(
                        selected = actual == modo,
                        onClick = { aplicar(modo) },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        label = { Text(modo.etiqueta) }
                    )
                }
            }
            HorizontalDivider(Modifier.padding(vertical = 10.dp))
            acciones()
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
internal fun PaletasRuta(actual: PreferenciaPaleta, linea: String?, aplicar: (PreferenciaPaleta) -> Unit) {
    val auto = PreferenciaPaleta.SeguirLinea
    val deLinea = resumenApariencia(ModoTema.SISTEMA, auto, linea.orEmpty()).second
    Text("Paleta de colores", style = MaterialTheme.typography.titleMedium)
    FilterChip(selected = actual == auto, onClick = { aplicar(auto) },
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        label = { Text("Seguir mi línea · ${deLinea.etiqueta}") },
        leadingIcon = { Box(Modifier.size(18.dp).clip(CircleShape).background(deLinea.marca())) })
    PaletaDiseno.entries.chunked(2).forEach { fila ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            fila.forEach { paleta ->
                val fija = PreferenciaPaleta.Fija(paleta)
                FilterChip(selected = actual == fija, onClick = { aplicar(fija) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    leadingIcon = { Box(Modifier.size(16.dp).clip(CircleShape).background(paleta.marca())) },
                    label = { Text(paleta.etiqueta, style = MaterialTheme.typography.labelMedium) })
            }
        }
    }
}
