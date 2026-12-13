package com.renea.psicologiauv.gui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Pantallas iniciales en la paleta institucional, incluso si se selecciona otra línea. */
@Composable
private fun MarcoInicialGui(contenido: @Composable ColumnScope.() -> Unit) {
    val c = MaterialTheme.colorScheme
    Box(Modifier.fillMaxSize().background(c.background).windowInsetsPadding(WindowInsets.safeDrawing)) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp), content = contenido)
    }
}

@Composable
private fun CabeceraInicialGui(titulo: String, subtitulo: String, etiqueta: String? = null) {
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().ondasGui(c.primary).padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        IconoTematicoGui(IconosAcademicosGui.School, tamano = 64.dp, tamanoIcono = 36.dp)
        Text(titulo, fontSize = 23.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold,
            color = c.onBackground, textAlign = TextAlign.Center)
        if (etiqueta != null) {
            Surface(shape = RoundedCornerShape(50), color = c.primaryContainer) {
                Text(etiqueta, Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                    color = c.onPrimaryContainer, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
        } else {
            Box(Modifier.width(92.dp).height(3.dp).clip(RoundedCornerShape(50)).background(c.primary))
        }
        Text(subtitulo, style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant,
            textAlign = TextAlign.Center)
    }
}

@Composable
private fun TarjetaAvisoInicialGui(icono: ImageVector, titulo: String, descripcion: String) {
    val c = MaterialTheme.colorScheme
    TarjetaTematicaGui(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(10.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            IconoTematicoGui(icono, tamano = 44.dp, tamanoIcono = 25.dp)
            VerticalDivider(Modifier.fillMaxHeight().padding(vertical = 3.dp), color = c.outline)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(descripcion, style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun BotonInicialGui(texto: String, icono: ImageVector, enabled: Boolean = true, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Button(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        shape = RoundedCornerShape(50), colors = ButtonDefaults.buttonColors(containerColor = c.primary, contentColor = c.onPrimary)) {
        Text(texto, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(8.dp))
        Icon(icono, null, Modifier.size(20.dp))
    }
}

@Composable
internal fun AvisoInicialTematicoGui(onContinuar: () -> Unit) {
    var aceptado by rememberSaveable { mutableStateOf(false) }
    val c = MaterialTheme.colorScheme
    MarcoInicialGui {
        CabeceraInicialGui("PsicoRuta UV", "Una herramienta educativa para consultar y organizar información académica.", "Antes de comenzar")
        TarjetaAvisoInicialGui(Icons.Filled.School, "Uso informativo", "Contrasta la información académica importante con las fuentes y los canales oficiales de la Universidad. La aplicación no los sustituye.")
        TarjetaAvisoInicialGui(Icons.Filled.PrivacyTip, "Privacidad", "Evita introducir datos personales sensibles o información que no sea necesaria. La política de privacidad completa está disponible en la ficha de la aplicación en Google Play.")
        TarjetaAvisoInicialGui(Icons.Filled.Save, "Copias de seguridad", "Tus datos se guardan estrictamente de forma local por privacidad y NO se suben a la nube. Desinstalar la app o perder el dispositivo borrará tus datos locales de forma definitiva. Exporta periódicamente una copia de seguridad y guárdala en un lugar seguro.")
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(c.surfaceContainer)
            .border(1.dp, c.outline, RoundedCornerShape(24.dp))
            .toggleable(value = aceptado, role = Role.Checkbox, onValueChange = { aceptado = it })
            .padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = aceptado, onCheckedChange = null)
            Spacer(Modifier.width(10.dp))
            Text("He leído y comprendido este aviso.", Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        }
        BotonInicialGui("Continuar", Icons.AutoMirrored.Filled.ArrowForward, aceptado, onContinuar)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Default.Info, null, Modifier.size(16.dp), tint = c.primary)
            Text("Este aviso no sustituye la política de privacidad completa.", style = MaterialTheme.typography.bodySmall,
                color = c.onSurfaceVariant, modifier = Modifier.weight(1f))
        }
    }
}

private val opcionesBienvenida = listOf("Educativa", "Social", "Organizacional", "Clínica", "NeuroClínica")

@Composable
internal fun BienvenidaTematicaGui(lineaActual: String, onLineaSeleccionada: (String) -> Unit,
    onComenzar: () -> Unit, onOmitir: () -> Unit) {
    var elegida by rememberSaveable { mutableStateOf(lineaActual.takeIf { it in opcionesBienvenida } ?: "Social") }
    val c = MaterialTheme.colorScheme
    val iconos = listOf(IconosAcademicosGui.School, IconosAcademicosGui.Groups, IconosAcademicosGui.CorporateFare,
        IconosAcademicosGui.Favorite, IconosAcademicosGui.Psychology)
    MarcoInicialGui {
        CabeceraInicialGui("¡Bienvenido a PsicoRuta UV!", "Aquí podrás seguir tu avance en el pénsum, tus prácticas y tu trabajo de grado.")
        TarjetaTematicaGui(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconoTematicoGui(Icons.Default.RocketLaunch, tamano = 30.dp, tamanoIcono = 19.dp)
                    Text("Para empezar", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf("Descarga tus notas en PDF desde el SIRA.", "Impórtalas en la app con un solo toque.",
                            "¡Listo! Ya puedes comenzar a usar la aplicación.").forEachIndexed { i, texto ->
                            if (i > 0) HorizontalDivider(color = c.outlineVariant)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(shape = RoundedCornerShape(6.dp), color = c.primaryContainer) {
                                    Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                                        Text("${i+1}", color = c.onPrimaryContainer, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Text(texto, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconoTematicoGui(IconosAcademicosGui.Description, tamano = 44.dp, tamanoIcono = 27.dp)
                        Text("PDF", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Icon(Icons.Default.FileDownload, null, Modifier.size(22.dp), tint = c.primary)
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconoTematicoGui(IconosAcademicosGui.Layers, tamano = 32.dp, tamanoIcono = 20.dp)
            Column(Modifier.weight(1f)) {
                Text("Elige tu línea profesional", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Puedes cambiarla más adelante en la configuración.", style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant)
            }
        }
        Column(Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(0..2, 3..4).forEach { fila ->
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    fila.forEach { i ->
                        val opcion = opcionesBienvenida[i]
                        val seleccionada = elegida == opcion
                        val forma = RoundedCornerShape(13.dp)
                        Column(Modifier.weight(1f).fillMaxHeight().heightIn(min = 72.dp).clip(forma)
                            .background(Brush.verticalGradient(listOf(if (seleccionada) c.primaryContainer else c.surfaceContainerHigh,
                                if (seleccionada) lerp(c.primaryContainer, c.surface, .15f) else c.surface)))
                            .border(if (seleccionada) 2.dp else 1.dp, if (seleccionada) c.primary else c.outlineVariant, forma)
                            .selectable(selected = seleccionada, role = Role.RadioButton, onClick = {
                                elegida = opcion; onLineaSeleccionada(opcion)
                            }).padding(5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopEnd) {
                                RadioButton(selected = seleccionada, onClick = null, modifier = Modifier.size(18.dp))
                            }
                            Icon(iconos[i], null, Modifier.size(27.dp), tint = if (seleccionada) c.primary else c.onSurface)
                            Text(opcion, fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center, color = c.onSurface)
                        }
                    }
                }
            }
        }
        BotonInicialGui("Importar mis datos", Icons.Default.FileDownload) {
            onLineaSeleccionada(elegida)
            onComenzar()
        }
        TextButton(onClick = onOmitir) { Text("Más tarde") }
    }
}
