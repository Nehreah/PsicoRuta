package com.renea.psicologiauv.ui.grado

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.renea.psicologiauv.model.ProgramaM
import com.renea.psicologiauv.ui.common.*

@Composable
internal fun PantallaGrado(
    programa: ProgramaM,
    onPensum: () -> Unit,
    onAvance: () -> Unit,
    onIdiomas: () -> Unit,
    onDireccion: () -> Unit
) {
    val apto = programa.cumpleRequisitosGrado()
    Pagina {
        Panel(destacado = true) {
            EtiquetaEstado(if (apto) "Requisitos completos" else "Pendiente", apto)
            Text(
                if (apto) "Eres candidato a grado" else "Tu lista para graduarte",
                style = MaterialTheme.typography.headlineSmall
            )
            TextoSecundario(
                if (apto) "¡Felicidades! Consulta con la Dirección del Programa para comenzar el proceso."
                else "Aquí puedes revisar qué requisitos has cumplido y cuáles faltan."
            )
        }
        GrupoFilas("Requisitos de grado") {
            RequisitoGrado("Prácticas profesionales supervisadas I y II", programa.requisitoPracticasProfesionalesCumplido(), onPensum)
            RequisitoGrado("${programa.creditosCarrera} créditos de carrera", programa.requisitoCreditosCarreraCumplido(), onAvance)
            RequisitoGrado("Trabajo de grado I y II", programa.requisitoTrabajoDeGradoCumplido(), onPensum)
            RequisitoGrado("${programa.creditosComplementarios} créditos complementarios", programa.requisitoCreditosComplementariosCumplido(), onPensum)
            RequisitoGrado("Dos niveles de idioma extranjero", programa.requisitoInglesCumplido(), onIdiomas)
        }
        if (apto) FilaAccion("Consultar con Dirección del Programa", icono = Icons.Filled.School, onClick = onDireccion)
    }
}

@Composable
private fun RequisitoGrado(titulo: String, cumple: Boolean, onClick: () -> Unit) =
    FilaAccion(titulo, if (cumple) "Cumplido" else "Pendiente", onClick = onClick)
