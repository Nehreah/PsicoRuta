package com.renea.psicologiauv.gui

import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.heightIn
import com.renea.psicologiauv.ui.theme.AprobadoColor
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.filled.Info
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.model.ProgramaM

/**
 * Pantalla principal de Prácticas Profesionales.
 *
 * Esta pantalla es únicamente introductoria: no duplica ni reemplaza la
 * pantalla de evaluación. El botón Evaluar abre la pantalla de Prácticas,
 * donde continúan estando todos los requisitos y su interacción.
 * Toda la lógica académica pertenece a ProgramaM.
 */
@Composable
fun PantallaPracticasIntro(
    programa: ProgramaM,
    onEvaluar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val requisitosCompletos = programa.requisitosInicioPracticasCompletos()
    val scheme = MaterialTheme.colorScheme
    // Mientras falten requisitos el botón usa el color de la línea;
    // cuando se cumplen todos pasa a verde.
    val colorBoton = if (requisitosCompletos) AprobadoColor else scheme.primary
    val contenidoBoton = if (requisitosCompletos) contenidoSobreGui(colorBoton) else scheme.onPrimary
    val estadoColor = if (requisitosCompletos) scheme.tertiary else scheme.primary

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio16)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio12)
            ) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = EstiloGui.radio15,
                    color = scheme.primary.copy(alpha = 0.10f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = IconosAcademicosGui.Work,
                            contentDescription = null,
                            tint = scheme.primary,
                            modifier = Modifier.size(27.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Prácticas Profesionales",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface
                    )
                    Text(
                        text = "Aprovecha tu formación",
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = "Las prácticas profesionales son el espacio en el que integras los conocimientos, habilidades y competencias desarrolladas bajo la supervisión profesional.",
                style = MaterialTheme.typography.bodyLarge,
                color = scheme.onSurface,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = EstiloGui.radio18,
                color = scheme.surface.copy(alpha = 0.94f),
                shadowElevation = 2.dp,
                border = EstiloGui.borde(scheme.outlineVariant, 0.45f)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio0)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().background(scheme.primary.copy(alpha = .10f)).padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio12)
                    ) {
                        Icon(IconosAcademicosGui.Medal, contentDescription = null, tint = scheme.primary)
                        Text("Lo primero:", style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold, color = scheme.onSurface)
                    }
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio8)) {
                    Text(
                        text = "Antes de dar inicio a las prácticas profesionales, es necesario elegir una de las cuatro líneas de profesionalización en una de sus cinco modalidades:",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Start,
                        color = scheme.onSurfaceVariant
                    )

                    LineaRow(IconosAcademicosGui.Groups, "Social")
                    LineaRow(IconosAcademicosGui.CorporateFare, "Organizacional")
                    LineaRow(IconosAcademicosGui.School, "Educativa")
                    LineaRow(IconosAcademicosGui.Psychology, "Clínica o Neuropsicología")
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                modifier = Modifier
                    .widthIn(min = 156.dp)
                    .heightIn(min = 62.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onEvaluar),
                shape = CircleShape,
                color = colorBoton,
                border = BorderStroke(
                    width = 2.dp,
                    color = colorBoton
                ),
                shadowElevation = 3.dp
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = if (requisitosCompletos) {
                            Icons.Filled.CheckCircle
                        } else {
                            IconosAcademicosGui.Work
                        },
                        contentDescription = null,
                        tint = contenidoBoton,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.size(10.dp))
                    Text(
                        text = "Evaluar",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = contenidoBoton
                    )
                }
            }

            Spacer(Modifier.height(4.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = EstiloGui.radio16,
                color = estadoColor.copy(alpha = .09f)
            ) {
                Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio12)) {
                    Icon(if (requisitosCompletos) Icons.Filled.CheckCircle else Icons.Filled.Info,
                        contentDescription = null, tint = estadoColor, modifier = Modifier.size(26.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio5)) {
                        Text(if (requisitosCompletos) "Cumples con los requisitos" else "Aún no cumples con los requisitos",
                            style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = scheme.onSurface)
                        Text("Selecciona «Evaluar» para consultar el detalle completo de requisitos y líneas de profesionalización.",
                            style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun LineaRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(EstiloGui.espacio9)
    ) {
        Box(Modifier.size(36.dp).clip(EstiloGui.radio10)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = .10f)), contentAlignment = Alignment.Center) {
            Icon(imageVector = icon, contentDescription = null,
                tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
