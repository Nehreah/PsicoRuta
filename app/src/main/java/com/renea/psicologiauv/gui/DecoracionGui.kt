package com.renea.psicologiauv.gui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.renea.psicologiauv.ui.theme.ondaEncabezadoTematica

@Composable
internal fun Modifier.ondasPensum(): Modifier = ondasGui(MaterialTheme.colorScheme.primary)

/** API compatible con las pantallas existentes. El fondo global usa su propio motor. */
internal fun Modifier.ondasGui(color: Color): Modifier = ondaEncabezadoTematica(color)
