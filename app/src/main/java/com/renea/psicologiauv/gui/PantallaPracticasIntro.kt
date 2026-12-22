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
                .padding(horizontal = margen, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            EncabezadoGui("Prácticas Profesionales", "Aprovecha tu formación", IconosAcademicosGui.Work)
            PresentacionPracticasIntroGui()
            ResumenRuta(ArteRuta.PRACTICAS,
                if (requisitosCompletos) "Cumples con los requisitos" else "Aún no cumples con los requisitos",
                resumenPracticasRuta(programa, programa.estudiante?.linea)) {
                BotonEvaluarPracticasGui(requisitosCompletos, onEvaluar, Modifier.fillMaxWidth())
            }
            SelectorLineasPracticasIntroGui(onLineaSeleccionada)
        }
    }
}

internal fun resumenPracticasRuta(programa: ProgramaM, linea: String?): String {
    val basicas = listOf(programa.requisitosPracticasEtica(), programa.requisitosPracticasDiagnostico(),
        programa.requisitosPracticasFundamentacionI(), programa.requisitosPracticasFundamentacionII()).count { !it }
    val creditos = (programa.creditosProfesionales - programa.creditosDeProfesionalizacion()).coerceAtLeast(0)
    val faltantes = buildList {
        if (basicas > 0) add(if (basicas == 1) "1 asignatura básica" else "$basicas asignaturas básicas")
        if (creditos > 0) add(if (creditos == 1) "1 crédito de profesionalización" else "$creditos créditos de profesionalización")
        if (programa.contarRequisitosAprobadosPracticas() < 8 - basicas) add("líneas profesionales")
        if (programa.estadosElectivasPensum().count { it } < 4) add("electivas")
        if (!programa.nivelesCompletosLineaSeleccionada(linea)) add("niveles de la línea de prácticas")
    }
    return if (faltantes.isEmpty()) "Consulta el detalle de tu línea de prácticas."
        else "Por completar · " + faltantes.joinToString(" · ")
}
