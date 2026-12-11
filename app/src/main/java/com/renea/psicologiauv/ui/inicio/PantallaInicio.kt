package com.renea.psicologiauv.ui.inicio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.R
import com.renea.psicologiauv.model.Estudiante
import com.renea.psicologiauv.model.HorarioAcademico
import com.renea.psicologiauv.model.LineaProfesional
import com.renea.psicologiauv.model.ProgramaM
import com.renea.psicologiauv.ui.common.*
import com.renea.psicologiauv.ui.theme.IlustracionFondoLinea
import com.renea.psicologiauv.ui.theme.LocalTemaLinea

@Composable
internal fun PantallaInicio(
    programa: ProgramaM,
    estudiante: Estudiante,
    tareasVigentes: Int?,
    oscuro: Boolean,
    onPensum: () -> Unit,
    onAvance: () -> Unit,
    onPerfil: () -> Unit,
    onLinea: () -> Unit,
    onHorario: () -> Unit,
    onTareas: () -> Unit,
    onSira: () -> Unit,
    onGrado: () -> Unit,
    onPracticas: () -> Unit,
    onTrabajoGrado: () -> Unit,
    onConsejeria: () -> Unit,
    onDatos: () -> Unit
) {
    val semestre = programa.semestreEnCurso()
    val progreso = programa.avanceCarrera()
    val linea = LineaProfesional.desde(estudiante.linea)
    val sinMatricula = HorarioAcademico.gruposVigentes(estudiante, semestre).isEmpty()
    Pagina {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            TextoSecundario("TU RUTA ACADÉMICA")
            Text(
                "Hola, ${estudiante.nombre.ifBlank { "estudiante" }}",
                style = MaterialTheme.typography.headlineMedium
            )
            if (estudiante.codigo > 0) TextoSecundario("Código estudiantil · ${estudiante.codigo}")
        }

        FondoAcademico(oscuro) {
            EtiquetaEstado(
                if (programa.requisitoCreditosCarreraCumplido()) "Créditos completos" else "Semestre $semestre",
                programa.requisitoCreditosCarreraCumplido()
            )
            Text("${programa.creditosQueSirvenParaCarrera()} de ${programa.creditosCarrera} créditos",
                style = MaterialTheme.typography.headlineMedium)
            LinearProgressIndicator({ progreso / 100f }, Modifier.fillMaxWidth())
            TextButton(onAvance) { Text("Ver avance · ${progreso.toInt()} %") }
            if (programa.cumpleRequisitosGrado()) {
                TextButton(onGrado) { Text("Eres candidato a grado") }
            }
        }

        if (sinMatricula && !programa.cumpleRequisitosGrado()) {
            Button(onSira, Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text(stringResource(R.string.importar_sira))
            }
        } else {
            Button(onPensum, Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Retomar mi pénsum") }
        }

        GrupoFilas("Mi semana") {
            val sesiones = estudiante.horario.size
            FilaAccion(
                "Horario de clases",
                if (sesiones == 0) "Consulta tus clases o importa tu matrícula"
                else pluralStringResource(R.plurals.sesiones_horario, sesiones, sesiones),
                Icons.Filled.CalendarMonth,
                onHorario
            )
            FilaAccion(
                stringResource(R.string.tareas),
                tareasVigentes?.let { pluralStringResource(R.plurals.tareas_vigentes, it, it) },
                Icons.Filled.Checklist,
                onTareas
            )
        }

        GrupoFilas("Mi carrera") {
            FilaAccion("Retomar mi pénsum", "Semestre $semestre", Icons.Filled.School, onPensum)
            FilaAccion(stringResource(R.string.practicas), icono = Icons.Filled.Work, onClick = onPracticas)
            FilaAccion(stringResource(R.string.trabajo_grado), icono = Icons.Filled.Description, onClick = onTrabajoGrado)
        }

        GrupoFilas("Perfil y recursos") {
            FilaAccion("Línea profesional", linea.etiqueta, Icons.Filled.Psychology, onLinea)
            FilaAccion(stringResource(R.string.configuracion), "Perfil y apariencia", Icons.Filled.Settings, onPerfil)
            FilaAccion("Datos y documentos", "SIRA, respaldo e informe", Icons.Filled.Folder, onDatos)
            FilaAccion(stringResource(R.string.consejeria), icono = Icons.Filled.Info, onClick = onConsejeria)
        }
    }
}

@Composable
internal fun FondoAcademico(oscuro: Boolean, contenido: @Composable ColumnScope.() -> Unit) {
    val colores = MaterialTheme.colorScheme
    val tema = LocalTemaLinea.current
    Surface(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = colores.surfaceContainerLow
    ) {
        Box {
            IlustracionFondoLinea(tema.tipo, colores.primary, oscuro, Modifier.matchParentSize())
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = contenido)
        }
    }
}
