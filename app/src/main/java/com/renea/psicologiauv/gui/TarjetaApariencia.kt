package com.renea.psicologiauv.gui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.data.ModoTema
import com.renea.psicologiauv.data.PreferenciaPaleta
import com.renea.psicologiauv.diseno.PaletaDiseno
import com.renea.psicologiauv.diseno.TokensVisuales
import com.renea.psicologiauv.ui.theme.PsicologiaUVTheme
import com.renea.psicologiauv.ui.theme.aPaletaDiseno
import com.renea.psicologiauv.ui.theme.obtenerTemaLinea

internal fun resumenApariencia(
    modo: ModoTema,
    paleta: PreferenciaPaleta,
    lineaEstudiante: String?
): Pair<String, PaletaDiseno> {
    val paletaResuelta = when (paleta) {
        PreferenciaPaleta.SeguirLinea -> obtenerTemaLinea(lineaEstudiante).tipo.aPaletaDiseno()
        is PreferenciaPaleta.Fija -> paleta.paleta
    }
    return "${modo.etiqueta} · ${paletaResuelta.etiqueta}" to paletaResuelta
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TarjetaApariencia(
    modoActual: ModoTema,
    paletaActual: PreferenciaPaleta,
    lineaEstudiante: String?,
    onCerrar: () -> Unit,
    onAplicar: (ModoTema, PreferenciaPaleta) -> Unit
) {
    val colores = MaterialTheme.colorScheme
    var modoBorrador by remember(modoActual) { mutableStateOf(modoActual) }
    var paletaBorrador by remember(paletaActual) { mutableStateOf(paletaActual) }
    val oscuroSistema = isSystemInDarkTheme()
    val oscuroBorrador = when (modoBorrador) {
        ModoTema.SISTEMA -> oscuroSistema
        ModoTema.CLARO -> false
        ModoTema.OSCURO -> true
    }
    val paletaDeLinea = obtenerTemaLinea(lineaEstudiante).tipo.aPaletaDiseno()
    val paletaVistaPrevia = when (val seleccion = paletaBorrador) {
        PreferenciaPaleta.SeguirLinea -> paletaDeLinea
        is PreferenciaPaleta.Fija -> seleccion.paleta
    }

    TarjetaTematicaGui(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 580.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio10)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconoTematicoGui(Icons.Default.Palette, tamano = 36.dp, tamanoIcono = 20.dp)
                Spacer(Modifier.width(9.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Apariencia",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colores.onSurface
                    )
                    Text(
                        text = "No modifica tu línea profesional académica",
                        style = MaterialTheme.typography.labelSmall,
                        color = colores.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onCerrar,
                    modifier = Modifier.size(TokensVisuales.objetivoTactilMinimo)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar apariencia",
                        tint = colores.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Text(
                text = "Modo",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = colores.onSurface
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio8),
                verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio4)
            ) {
                ModoTema.entries.forEach { opcion ->
                    val seleccionado = modoBorrador == opcion
                    FilterChip(
                        selected = seleccionado,
                        onClick = { modoBorrador = opcion },
                        label = { Text(opcion.etiqueta) },
                        leadingIcon = if (seleccionado) {
                            { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null
                    )
                }
            }

            Text(
                text = "Paleta",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = colores.onSurface
            )

            val sigueLinea = paletaBorrador is PreferenciaPaleta.SeguirLinea
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = TokensVisuales.objetivoTactilMinimo)
                    .clip(TokensVisuales.formaFila)
                    .clickable(role = Role.RadioButton) { paletaBorrador = PreferenciaPaleta.SeguirLinea },
                shape = TokensVisuales.formaFila,
                color = if (sigueLinea) colores.primaryContainer else colores.surfaceVariant,
                border = BorderStroke(
                    width = if (sigueLinea) TokensVisuales.bordeDestacado else TokensVisuales.bordeSutil,
                    color = if (sigueLinea) colores.primary else colores.outlineVariant
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(paletaDeLinea.marca())
                    )
                    Text(
                        text = "Seguir mi línea (${paletaDeLinea.etiqueta})",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (sigueLinea) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (sigueLinea) colores.onPrimaryContainer else colores.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    if (sigueLinea) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Seleccionado",
                            tint = colores.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                PaletaDiseno.entries.chunked(2).forEach { fila ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        fila.forEach { muestra ->
                            val seleccionada = (paletaBorrador as? PreferenciaPaleta.Fija)?.paleta == muestra
                            val esquemaMuestra = muestra.esquema(oscuroBorrador)
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = TokensVisuales.objetivoTactilMinimo)
                                    .clip(TokensVisuales.formaFila)
                                    .clickable(role = Role.RadioButton) {
                                        paletaBorrador = PreferenciaPaleta.Fija(muestra)
                                    },
                                shape = TokensVisuales.formaFila,
                                color = esquemaMuestra.surface,
                                border = BorderStroke(
                                    width = if (seleccionada) TokensVisuales.bordeDestacado else TokensVisuales.bordeSutil,
                                    color = if (seleccionada) esquemaMuestra.primary else esquemaMuestra.outline
                                )
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(esquemaMuestra.primary)
                                    )
                                    Text(
                                        text = muestra.etiqueta,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = if (seleccionada) FontWeight.Bold else FontWeight.Medium,
                                        color = esquemaMuestra.onSurface,
                                        maxLines = 1,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (seleccionada) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Seleccionada",
                                            tint = esquemaMuestra.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Text(
                text = "Vista previa",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = colores.onSurface
            )

            PsicologiaUVTheme(
                linea = lineaEstudiante,
                darkTheme = oscuroBorrador,
                paletaForzada = paletaVistaPrevia
            ) {
                val esquemaPrevio = MaterialTheme.colorScheme
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = TokensVisuales.formaTarjetaInterna,
                    color = esquemaPrevio.background,
                    border = BorderStroke(TokensVisuales.bordeSutil, esquemaPrevio.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = TokensVisuales.formaCapsula,
                                color = esquemaPrevio.primary
                            ) {
                                Text(
                                    text = "Mié · Hoy",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = esquemaPrevio.onPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = "07:00 – 10:00 · E23-1026",
                                style = MaterialTheme.typography.bodySmall,
                                color = esquemaPrevio.onBackground,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        LinearProgressIndicator(
                            progress = { 0.68f },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(TokensVisuales.formaCapsula),
                            color = esquemaPrevio.primary,
                            trackColor = esquemaPrevio.surfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Button(onClick = {}) {
                                Text("Acción principal")
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onCerrar) { Text("Cancelar") }
                Spacer(Modifier.width(8.dp))
                Button(onClick = { onAplicar(modoBorrador, paletaBorrador) }) { Text("Aplicar") }
            }
        }
    }
}
