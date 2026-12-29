package com.renea.psicologiauv.gui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.ui.theme.TipografiaGui
import com.renea.psicologiauv.ui.theme.TokensVisuales

/** Referencia de Inicio: encabezado libre, seguido de un único resumen académico. */
@Composable
internal fun PerfilResumenGui(
    nombre: String,
    codigo: String,
    linea: String,
    progreso: Float,
    creditosCursados: Int,
    creditosCarrera: Int,
    mostrandoSelector: Boolean,
    onLineaClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onAvanceClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconoLinea: ImageVector = IconosAcademicosGui.School,
    menuAjustes: @Composable () -> Unit = {}
) {
    val documentos = androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
    if (documentos.value) libre.documentos.Documentos(privado = true) { documentos.value = false }
    val scheme = MaterialTheme.colorScheme
    val fraccion = fraccionVisual(progreso / 100f)
    val animado by animateFloatAsState(fraccion, tween(220), label = "avancePerfil")
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth().ondasGui(scheme.primary).padding(start = 7.dp, end = 4.dp, top = 0.dp, bottom = 0.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            Column(Modifier.weight(1f)) {
                Text(nombre, style = TipografiaCompacta.tituloPantalla, color = scheme.onBackground,
                    modifier = Modifier.semantics { heading() })
                Text(if (codigo.isNotBlank()) "Código $codigo" else "Código no definido",
                    style = TipografiaCompacta.subtituloPantalla, color = scheme.onSurfaceVariant)
            }
            BotonEncabezadoPerfil(
                androidx.compose.runtime.remember { libre.documentos.simbolo("Carpeta") },
                "Gestión documental", { documentos.value = true }
            )
            Spacer(Modifier.width(4.dp))
            Box {
                BotonEncabezadoPerfil(Icons.Filled.Settings, "Configuración", onSettingsClick)
                menuAjustes()
            }
        }
        FondoRuta() {
            BoxWithConstraints(Modifier.fillMaxWidth().padding(8.dp)) {
                val apilado = maxWidth < 280.dp || LocalDensity.current.fontScale > 1.3f
                val anillo: @Composable (Modifier) -> Unit = { m ->
                    Box(m.aspectRatio(1f).clip(RoundedCornerShape(16.dp))
                        .clickable(role = Role.Button, onClickLabel = "Ver avance académico", onClick = onAvanceClick),
                        contentAlignment = Alignment.Center) {
                        ArcoProgresoGui(animado, Modifier.fillMaxSize(), grosor = 8.dp, progresoSemantico = fraccion)
                        Column(Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${progreso.toInt().coerceIn(0, 100)}%", style = TipografiaCompacta.cifraHero, color = scheme.onSurface)
                            Text("Ver avance ›", style = TipografiaGui.secundario,
                                color = scheme.primary, textAlign = TextAlign.Center,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                        }
                    }
                }
                val resumen: @Composable (Modifier) -> Unit = { m ->
                    Column(m, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                .semantics { stateDescription = if (mostrandoSelector) "Expandido" else "Contraído" }
                                .clip(TokensVisuales.formaCapsula).clickable(role = Role.Button, onClick = onLineaClick),
                            shape = TokensVisuales.formaCapsula, color = scheme.primaryContainer,
                            border = BorderStroke(TokensVisuales.bordeNormal, scheme.outlineVariant)
                        ) {
                            Row(Modifier.padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Icon(iconoLinea, null, tint = scheme.onPrimaryContainer, modifier = Modifier.size(20.dp))
                                Text(linea, Modifier.weight(1f), style = TipografiaGui.tituloFila, color = scheme.onPrimaryContainer)
                                Icon(if (mostrandoSelector) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                                    null, tint = scheme.onSurface, modifier = Modifier.size(21.dp))
                            }
                        }
                        Column(Modifier.fillMaxWidth().clickable(role = Role.Button, onClickLabel = "Ver créditos y avance", onClick = onAvanceClick),
                            verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(IconosAcademicosGui.Layers, null, tint = scheme.onSurface, modifier = Modifier.size(21.dp))
                                Text("$creditosCursados de $creditosCarrera créditos", Modifier.weight(1f), style = TipografiaGui.tituloFila)
                            }
                            Text("${(creditosCarrera - creditosCursados).coerceAtLeast(0)} créditos restantes", style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
                        }
                    }
                }
                if (apilado) {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        anillo(Modifier.size(if (LocalDensity.current.fontScale > 1.3f) 180.dp else 116.dp)); resumen(Modifier.fillMaxWidth())
                    }
                } else {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.weight(.40f), contentAlignment = Alignment.Center) {
                            anillo(Modifier.widthIn(max = 120.dp).fillMaxWidth())
                        }
                        VerticalDivider(Modifier.height(68.dp), color = scheme.outlineVariant)
                        resumen(Modifier.weight(.60f))
                    }
                }
            }
        }
    }
}

@Composable
private fun BotonEncabezadoPerfil(icono: ImageVector, descripcion: String, onClick: () -> Unit, indicador: Boolean = false) {
    // Área táctil de 48 dp; la superficie y el símbolo son visualmente compactos.
    IconButton(onClick = onClick, modifier = Modifier.size(48.dp)) {
        Surface(
            modifier = Modifier.size(38.dp),
            shape = RoundedCornerShape(9.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(TokensVisuales.bordeNormal, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Box(contentAlignment = Alignment.Center) {
                BadgedBox(badge = { if (indicador) Badge(containerColor = MaterialTheme.colorScheme.primary) }) {
                    Icon(icono, descripcion, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(21.dp))
                }
            }
        }
    }
}

@Composable
internal fun AccesoPerfilGui(icono: ImageVector, titulo: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    TarjetaTematicaGui(
        modifier.heightIn(min = 60.dp).clip(TokensVisuales.formaTarjetaInterna)
            .clickable(role = Role.Button, onClick = onClick),
        VarianteTarjetaGui.INTERNA
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = TokensVisuales.rellenoTarjetaCompacta),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(TokensVisuales.separacionEtiquetaValor, Alignment.CenterVertically)) {
            IconoTematicoGui(icono, tamano = TokensVisuales.iconoContenedorFila, tamanoIcono = TokensVisuales.iconoSecundario)
            Text(titulo, style = TipografiaGui.etiqueta, textAlign = TextAlign.Center)
        }
    }
}
