package com.renea.psicologiauv.gui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.model.ProgramaM
import com.renea.psicologiauv.ui.theme.TokensVisuales

/** Introducción informativa; la evaluación continúa en su pantalla original. */
@Composable
fun PantallaPracticasIntro(
    programa: ProgramaM,
    onEvaluar: () -> Unit,
    modifier: Modifier = Modifier,
    onLineaSeleccionada: ((LineaInformativaPracticas) -> Unit)? = null
) {
    val requisitosCompletos = programa.requisitosInicioPracticasCompletos()
    BoxWithConstraints(modifier.fillMaxSize()) {
        val margen = TokensVisuales.margenHorizontal(maxWidth)
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(horizontal = margen, vertical = TokensVisuales.separacionModulos),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(TokensVisuales.separacionModulos)
        ) {
            EncabezadoGui("Prácticas Profesionales", "Aprovecha tu formación", IconosAcademicosGui.Work)
            PresentacionPracticasIntroGui()
            SelectorLineasPracticasIntroGui(onLineaSeleccionada)
            BotonEvaluarPracticasGui(requisitosCompletos, onEvaluar,
                Modifier.padding(vertical = 8.dp))
            EstadoPracticasIntroGui(requisitosCompletos, Modifier.fillMaxWidth())
        }
    }
}
