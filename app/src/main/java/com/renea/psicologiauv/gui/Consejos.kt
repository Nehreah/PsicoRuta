package com.renea.psicologiauv.gui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.foundation.layout.height
import androidx.compose.ui.draw.clip
import androidx.compose.material3.VerticalDivider
import androidx.compose.ui.semantics.Role
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.material.icons.filled.ChevronRight
import com.renea.psicologiauv.ui.theme.TipografiaGui
import com.renea.psicologiauv.model.ConsejoPensum
import com.renea.psicologiauv.model.ProgramaM

/** Tarjeta de consejo con bombillo, usada en la pantalla de Perfil. */
@Composable
fun ModuloConsejoPrincipal(
    consejo: ConsejoPensum,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val scheme = MaterialTheme.colorScheme

    TarjetaTematicaGui(modifier.fillMaxWidth().clip(EstiloGui.radio16)
        .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier), VarianteTarjetaGui.DESTACADA) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(IconosAcademicosGui.Calendar, null, tint = scheme.onSurface, modifier = Modifier.size(26.dp))
            Spacer(Modifier.width(7.dp))
            VerticalDivider(Modifier.height(36.dp), color = scheme.outlineVariant)
            Spacer(Modifier.width(7.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio2)
            ) {
                Text("RECOMENDADO PARA TI", style = MaterialTheme.typography.labelSmall, color = scheme.primary)
                Text(
                    text = consejo.titulo.trimEnd(':'),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = scheme.onSurface
                )
                Text(
                    text = consejo.texto,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurface.copy(alpha = 0.88f),
                    fontWeight = FontWeight.Medium
                )
            }
            if (onClick != null) {
                Spacer(Modifier.width(8.dp))
                Surface(shape = CircleShape, color = scheme.primary) {
                    Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = scheme.onPrimary, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

/**
 * Consejo compacto del hero de cada semestre en el Pensum.
 * En los semestres 8 y 9 incluye enlaces de navegación.
 */
@Composable
fun ModuloConsejoPensum(
    programa: ProgramaM,
    semestre: Int,
    onIrPracticas: () -> Unit,
    onIrTrabajoGrado: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val consejo = programa.consejoPensum(semestre)
    val accion: (() -> Unit)? = when (semestre) {
        8 -> onIrPracticas
        9 -> onIrTrabajoGrado
        else -> null
    }
    val texto = buildAnnotatedString {
        when (semestre) {
            8 -> {
                append("Termina tu línea de prácticas y revisa tus requisitos faltantes para aplicar a las ")
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("prácticas profesionales.") }
            }
            9 -> {
                append("Elige un director de trabajo de grado e inicia tu ciclo de trabajo de grado, el cual dura mínimo un año y máximo 2-3. En caso de interrumpir un semestre, el ciclo se reinicia. ")
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("Ir a Trabajo de grado") }
            }
            else -> append(consejo.texto)
        }
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = EstiloGui.radio16,
        color = scheme.surface,
        border = BorderStroke(1.dp, lerp(scheme.outlineVariant, scheme.primary, .45f))
    ) {
        Row(
            Modifier.fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(lerp(scheme.surface, scheme.primaryContainer, .6f), scheme.surface)))
                .then(if (accion != null) Modifier.clickable(role = Role.Button, onClick = accion) else Modifier)
                .padding(horizontal = 11.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            IconoTematicoGui(Icons.Default.Lightbulb, tamano = 36.dp, tamanoIcono = 22.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("RECOMENDADO PARA TI", style = MaterialTheme.typography.labelSmall, color = scheme.primary)
                Text(consejo.titulo.trimEnd(':'), style = MaterialTheme.typography.titleSmall, color = scheme.onSurface)
                Text(texto, style = TipografiaGui.cuerpo, color = scheme.onSurface)
            }
            if (accion != null) {
                Surface(shape = CircleShape, color = scheme.primary) {
                    Box(Modifier.size(26.dp), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.ChevronRight, null, tint = scheme.onPrimary,
                            modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}
