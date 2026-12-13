package com.renea.psicologiauv.gui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.model.ProgramaM
import com.renea.psicologiauv.ui.theme.TokensVisuales

/** Presenta los mismos cinco criterios usados por ProgramaM; no redefine sus reglas. */
@Composable
fun PantallaGrado(modifier: Modifier = Modifier, programa: ProgramaM) {
    val cumpleTodo = programa.cumpleRequisitosGrado()
    val requisitos = listOf(
        RequisitoGradoGui("Prácticas profesionales supervisadas I y II", programa.requisitoPracticasProfesionalesCumplido()),
        RequisitoGradoGui("Créditos de carrera", programa.requisitoCreditosCarreraCumplido(),
            "${programa.creditosQueSirvenParaCarrera()} / ${programa.creditosCarrera} créditos"),
        RequisitoGradoGui("Trabajo de Grado I y II", programa.requisitoTrabajoDeGradoCumplido()),
        RequisitoGradoGui("Créditos complementarios", programa.requisitoCreditosComplementariosCumplido(),
            "${programa.creditosComplementariosAprobados()} / ${programa.creditosComplementarios} créditos"),
        RequisitoGradoGui("Idiomas I y II", programa.requisitoInglesCumplido())
    )
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState())
        .padding(horizontal = TokensVisuales.margenPantalla, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        EncabezadoGui("Candidato a grado", "Estado y requisitos", IconosAcademicosGui.School)
        EstadoCandidaturaGradoGui(cumpleTodo)
        RequisitosGradoGui(requisitos)
    }
}
