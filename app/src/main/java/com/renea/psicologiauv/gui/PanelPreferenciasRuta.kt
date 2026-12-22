package com.renea.psicologiauv.gui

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
