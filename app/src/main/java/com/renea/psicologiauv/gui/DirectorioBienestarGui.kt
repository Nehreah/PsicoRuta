package com.renea.psicologiauv.gui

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
        Text("Campus Meléndez · Cali. Encuentra apoyo para estudiar, cuidarte y participar en la vida universitaria.",
            style = MaterialTheme.typography.bodySmall, color = colores.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp))
        CategoriaBienestar.values().forEach { categoria ->
            val icono = when (categoria) {
                CategoriaBienestar.VIDA -> IconosAcademicosGui.Groups
                CategoriaBienestar.SALUD -> IconosAcademicosGui.Favorite
                CategoriaBienestar.PERMANENCIA -> IconosAcademicosGui.School
            }
            SeccionTrabajoGrado(categoria.titulo, icono) {
                serviciosBienestar.filter { it.categoria == categoria }.forEach { servicio ->
                    TarjetaServicioBienestar(servicio, onAbrirEnlace)
                }
            }
        }
        TarjetaTematicaGui(Modifier.fillMaxWidth(), variante = VarianteTarjetaGui.INTERNA) {
            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Ubícate en el campus", style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold, color = colores.onSurface)
                Text("Las ubicaciones usan la nomenclatura institucional de Meléndez. Los horarios, sedes de atención y requisitos pueden cambiar.",
                    style = MaterialTheme.typography.bodySmall, color = colores.onSurfaceVariant)
                EnlaceServicioBienestar("Ver mapa oficial del campus") { onAbrirEnlace(MAPA_CAMPUS_BIENESTAR) }
                EnlaceServicioBienestar("Portal de Bienestar Universitario") { onAbrirEnlace(PORTAL_BIENESTAR) }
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
