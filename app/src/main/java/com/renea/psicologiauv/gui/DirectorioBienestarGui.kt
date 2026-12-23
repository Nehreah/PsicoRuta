package com.renea.psicologiauv.gui

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.clickable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import com.renea.psicologiauv.mapa.Campus
import com.renea.psicologiauv.mapa.Plano
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Directorio compacto; conserva el tema de la pantalla y no requiere permisos adicionales. */
@Composable
internal fun DirectorioBienestarGui(onAbrirEnlace: (String) -> Unit) {
    val colores = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Servicios universitarios", style = TipografiaCompacta.tituloModulo,
            color = colores.onSurface, modifier = Modifier.padding(start = 4.dp))
        Text("Campus Meléndez · Cali", color = colores.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        TarjetaTematicaGui(Modifier.fillMaxWidth()) {
        CategoriaBienestar.values().forEach { categoria ->
            val icono = when (categoria) {
                CategoriaBienestar.VIDA -> IconosAcademicosGui.Groups
                CategoriaBienestar.SALUD -> IconosAcademicosGui.Favorite
                CategoriaBienestar.PERMANENCIA -> IconosAcademicosGui.School
            }
            var abierta by rememberSaveable(categoria) { mutableStateOf(false) }
            if (categoria.ordinal > 0) HorizontalDivider(Modifier.padding(horizontal = 12.dp), color = colores.outlineVariant.copy(alpha=.45f))
            Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).encabezadoDesplegableGui(abierta) { abierta = !abierta }
                .padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SelloRuta(icono, tintaRuta(listOf(0,2,1)[categoria.ordinal]))
                Text(categoria.titulo, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                Icon(if (abierta) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown, null, tint = colores.primary)
            }
            ContenidoDesplegableGui(abierta) {
                serviciosBienestar.filter { it.categoria == categoria }.forEach { servicio ->
                    TarjetaServicioBienestar(servicio, onAbrirEnlace)
                }
            }
        }
        }
        Text("Ubícate en el campus", style = TipografiaCompacta.tituloModulo, modifier = Modifier.padding(top=8.dp))
        TarjetaTematicaGui(Modifier.fillMaxWidth()) {
            val ctx = LocalContext.current
            val campus by produceState<Campus?>(null, ctx) {
                value = withContext(Dispatchers.IO) {
                    runCatching { ctx.assets.open("mapa/melendez.tsv").bufferedReader().use { Campus(it) } }.getOrNull()
                }
            }
            campus?.let {
                Plano(it, emptyList(), null, null, null, false, true, Modifier.fillMaxWidth().height(112.dp)) {
                    onAbrirEnlace(MAPA_CAMPUS_BIENESTAR)
                }
            }
            Column(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                EnlaceServicioBienestar("Ver mapa oficial del campus") { onAbrirEnlace(MAPA_CAMPUS_BIENESTAR) }
                EnlaceServicioBienestar("Portal de Bienestar Universitario") { onAbrirEnlace(PORTAL_BIENESTAR) }
                Text("Los horarios, las sedes de atención y los requisitos pueden cambiar.", style = MaterialTheme.typography.labelSmall, color = colores.onSurfaceVariant)
                Text("Información consultada el 13/12/2026 · Universidad del Valle.",
                    style = MaterialTheme.typography.labelSmall, color = colores.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun TarjetaServicioBienestar(servicio: ServicioBienestar, onAbrirEnlace: (String) -> Unit) {
    val colores = MaterialTheme.colorScheme
    Surface(modifier = Modifier.fillMaxWidth(), color = colores.surfaceContainerLow,
        shape = EstiloGui.radio12) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconoTematicoGui(iconoServicio(servicio.id), tamano = 30.dp, tamanoIcono = 18.dp)
                Text(servicio.nombre, modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold,
                    color = colores.onSurface)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(IconosAcademicosGui.Location, contentDescription = null,
                    tint = colores.primary, modifier = Modifier.size(16.dp))
                Text(servicio.ubicacion, style = MaterialTheme.typography.labelMedium,
                    color = colores.primary, modifier = Modifier.weight(1f))
            }
            Text(servicio.resumen, style = MaterialTheme.typography.bodySmall, color = colores.onSurface)
            Text("Cómo acceder", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold,
                color = colores.onSurface)
            Text(servicio.acceso, style = MaterialTheme.typography.bodySmall, color = colores.onSurfaceVariant)
            EnlaceServicioBienestar(servicio.accion) { onAbrirEnlace(servicio.enlace) }
        }
    }
}

@Composable
private fun EnlaceServicioBienestar(texto: String, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        shape = EstiloGui.radio12) {
        Text(texto, modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelMedium)
        Spacer(Modifier.width(6.dp))
        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
    }
}

private fun iconoServicio(id: String): ImageVector = when (id) {
    "restaurante" -> IconosAcademicosGui.CorporateFare
    "biblioteca" -> IconosAcademicosGui.BookOpen
    "cdu" -> IconosAcademicosGui.Medal
    "cultura" -> IconosAcademicosGui.Groups
    "salud" -> IconosAcademicosGui.Favorite
    "psicologia" -> IconosAcademicosGui.Psychology
    "desarrollo" -> IconosAcademicosGui.Groups
    "monitorias" -> IconosAcademicosGui.Work
    "dexia" -> IconosAcademicosGui.School
    "redcaal" -> IconosAcademicosGui.Globe
    else -> IconosAcademicosGui.ShieldCheck
}
