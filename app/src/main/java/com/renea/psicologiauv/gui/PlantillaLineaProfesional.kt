package com.renea.psicologiauv.gui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.ui.theme.TipografiaGui
import com.renea.psicologiauv.ui.theme.TokensVisuales

/** Pantalla de solo lectura. No recibe programa, ViewModel ni callbacks de selección. */
@Composable
internal fun PantallaLineaInformativa(linea: LineaInformativaPracticas, modifier: Modifier = Modifier) {
    PlantillaLineaProfesional(contenidoLineaProfesional(linea), iconoLineaInformativa(linea), modifier)
}

@Composable
internal fun PlantillaLineaProfesional(
    contenido: ContenidoLineaProfesional,
    icono: ImageVector,
    modifier: Modifier = Modifier
) {
    val colores = MaterialTheme.colorScheme
    BoxWithConstraints(modifier.fillMaxSize()) {
        val margen = TokensVisuales.margenHorizontal(maxWidth)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(horizontal = margen, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            EncabezadoGui(contenido.titulo, "Línea de profesionalización", icono)
            BloqueLineaGui("¿En qué consiste?", contenido.descripcion, IconosAcademicosGui.BookOpen)
            BloqueLineaGui("Campos de aplicación", contenido.campos, IconosAcademicosGui.Target)
            contenido.apartados.forEach { apartado ->
                BloqueLineaGui(apartado.titulo, apartado.texto, IconosAcademicosGui.Psychology)
            }
            ModuloLineaGui("Competencias profesionales", contenido.competencias, IconosAcademicosGui.Target)
            ModuloLineaGui("Actividades durante las prácticas", contenido.actividades, IconosAcademicosGui.Work)
            ModuloLineaGui("Contextos de intervención", contenido.contextos, IconosAcademicosGui.Location)
            ModuloLineaGui("Formación académica", contenido.formacion, IconosAcademicosGui.School)
            Text("Información general provisional. No constituye una descripción oficial del programa ni de sus requisitos de prácticas.",
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                style = TipografiaGui.secundario, color = colores.onSurfaceVariant)
        }
    }
}

@Composable
private fun BloqueLineaGui(titulo: String, texto: String, icono: ImageVector) {
    val colores = MaterialTheme.colorScheme
    TarjetaTematicaGui(Modifier.fillMaxWidth(), if (titulo == "¿En qué consiste?") VarianteTarjetaGui.DESTACADA else VarianteTarjetaGui.INTERNA) {
        Column(Modifier.fillMaxWidth().padding(TokensVisuales.rellenoTarjetaCompacta),
            verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                IconoTematicoGui(icono, tamano = 30.dp, tamanoIcono = 18.dp)
                Text(titulo, Modifier.weight(1f).semantics { heading() },
                    style = TipografiaCompacta.tituloModulo, color = colores.onSurface)
            }
            texto.lines().forEach { parrafo ->
                Text(parrafo, style = MaterialTheme.typography.bodyMedium, color = colores.onSurface)
            }
        }
    }
}

@Composable
private fun ModuloLineaGui(titulo: String, texto: String, icono: ImageVector) {
    val colores = MaterialTheme.colorScheme
    var abierto by rememberSaveable(titulo) { mutableStateOf(false) }
    TarjetaTematicaGui(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().heightIn(min = TokensVisuales.objetivoTactilMinimo)
            .encabezadoDesplegableGui(abierto) { abierto = !abierto }
            .padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            IconoTematicoGui(icono, tamano = 26.dp, tamanoIcono = 17.dp)
            Text(titulo, Modifier.weight(1f), style = TipografiaGui.tituloFila, color = colores.onSurface)
            Icon(if (abierto) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = null, tint = colores.primary)
        }
        ContenidoDesplegableGui(abierto) {
            HorizontalDivider(color = colores.outlineVariant, modifier = Modifier.padding(horizontal = TokensVisuales.rellenoTarjetaCompacta))
            Text(texto, Modifier.fillMaxWidth().padding(TokensVisuales.rellenoTarjetaCompacta),
                style = TipografiaGui.cuerpo, color = colores.onSurface)
        }
    }
}
