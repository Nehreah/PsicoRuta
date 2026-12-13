package com.renea.psicologiauv.gui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Encabezado accesible; el estado pertenece al llamador y no a la animación. */
internal fun Modifier.encabezadoDesplegableGui(
    abierto: Boolean,
    onToggle: () -> Unit
): Modifier = this
    .semantics { stateDescription = if (abierto) "Desplegado" else "Plegado" }
    .clickable(
        role = Role.Button,
        onClickLabel = if (abierto) "Contraer" else "Desplegar",
        onClick = onToggle
    )

/**
 * Transición de altura desde el borde superior, con desvanecimiento.
 * Column conserva el orden y espaciado de varios hijos (AnimatedVisibility
 * por sí solo no los coloca verticalmente). Respeta la escala de animación
 * del sistema mediante las animaciones nativas de Compose.
 */
@Composable
internal fun ContenidoDesplegableGui(
    abierto: Boolean,
    separacion: Dp = 0.dp,
    contenido: @Composable ColumnScope.() -> Unit
) {
    AnimatedVisibility(
        visible = abierto,
        enter = expandVertically(
            animationSpec = tween(220, easing = FastOutSlowInEasing),
            expandFrom = Alignment.Top
        ) + fadeIn(animationSpec = tween(180)),
        exit = shrinkVertically(
            animationSpec = tween(160, easing = FastOutSlowInEasing),
            shrinkTowards = Alignment.Top
        ) + fadeOut(animationSpec = tween(150))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(separacion),
            content = contenido
        )
    }
}
