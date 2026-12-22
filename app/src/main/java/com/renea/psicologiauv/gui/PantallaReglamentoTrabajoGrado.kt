package com.renea.psicologiauv.gui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.ui.theme.TokensVisuales

// ========================================================================
// REGLAMENTO DEL TRABAJO DE GRADO
// ========================================================================
// Detalle del reglamento (Resolución 60-2019 del Consejo del Instituto de
// Psicología). Se abre desde el botón "Ver reglamento completo" de
// PantallaTrabajoGrado. Reutiliza los componentes SeccionTrabajoGrado (ReglamentoGui.kt),
// Texto, Punto y Opciones definidos en PantallaTrabajoGrado.kt.

@Composable
fun PantallaReglamentoTrabajoGrado(
    modifier: Modifier = Modifier
) {
    var consulta by rememberSaveable { mutableStateOf("") }
    val filtro = normalizarConsulta(consulta)
    val coincidencias = indiceReglamento.map { ficha -> filtro.split(" ").all { it in ficha } }
    var verMas by rememberSaveable { mutableStateOf(false) }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = TokensVisuales.margenPantalla, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio8)
    ) {

        // ================================================================
        // ENCABEZADO (solo el título)
        // ================================================================
        EncabezadoGui("Reglamento", "Trabajo de Grado", IconosAcademicosGui.Gavel)

        OutlinedTextField(consulta, { consulta = it }, Modifier.fillMaxWidth(),
            label = { Text("Buscar en el reglamento") }, singleLine = true)
        if (coincidencias.none { it }) Text("Sin coincidencias. Prueba con otro término.")
        // ================================================================
        // PLAZOS Y CICLO
        // ================================================================
        if (coincidencias[0]) SeccionTrabajoGrado(
            titulo = "Plazos y ciclo",
            icono = Icons.Default.Schedule,
            inicialmenteAbierta = true
        ) {
            ResumenRuta(ArteRuta.CALENDARIO, "Plazo inicial · 2 semestres",
                "Desde tu primera matrícula de Trabajo de Grado I hasta el semestre en que matriculas Trabajo de Grado II.")
            Punto(
                "Cuándo inicia el ciclo",
                "Una vez el Proyecto fue sustentado y aprobado por los dos jurados lectores, es decir, con la matrícula de Trabajo de Grado I."
            )
            if (verMas || filtro.isNotBlank()) {
            Punto(
                "Continuación de Trabajo de Grado",
                "Hasta dos semestres adicionales, que el Comité de Programa autoriza solo en casos excepcionales y bien justificados. Debes presentar con anticipación una comunicación con tu interés de prolongar la entrega, las causas, un plan de trabajo para finalizar y un acta de compromiso, todo avalado por tu Director."
            )
            Punto(
                "Si no sustentas a tiempo",
                "Si terminas el primer ciclo de dos años y el trabajo no se sustentó en las fechas del calendario, tu calificación será No Cumplió (N.C.). Puedes solicitar reingreso y el Comité de Programa define qué asignaturas adicionales matricular."
            )
            Punto(
                "Segundo vencimiento",
                "Si por segunda vez se vence el plazo máximo de dos años sin aprobar el trabajo, pierdes el derecho a optar por el título y se registra “No aprobó”."
            )
            } else {
            Punto(
                "Continuación de Trabajo de Grado",
                "Hasta dos semestres adicionales, que el Comité de Programa autoriza solo en casos excepcionales y bien justificados...."
            )
            }
            if (filtro.isBlank()) BotonAmpliarReglamentoGui(verMas) { verMas = !verMas }
        }

        // ================================================================
        // EVALUACIÓN
        // ================================================================
        if (coincidencias[1]) SeccionTrabajoGrado(
            titulo = "Cómo se evalúa",
            icono = Icons.Default.VerifiedUser,
            inicialmenteAbierta = filtro.isNotBlank()
        ) {
            Punto(
                "Seminario de Trabajo de Grado I",
                "Se califica Cumplió o No cumplió, según tus avances en la revisión de literatura y la precisión de tu problema de investigación. El Anteproyecto incluye el planteamiento del problema y la justificación, y de él sale la modalidad final de tu trabajo. Para matricular el Seminario II necesitas aprobar el I y presentar el Anteproyecto avalado por un docente del Instituto que acepte dirigirte."
            )
            Punto(
                "Sustentación del Proyecto (Seminario II)",
                "Ante dos jurados lectores, con estos resultados posibles:"
            )
            Opciones(
                "Aprobado" to "Cumples todos los requisitos conceptuales, metodológicos y de forma.",
                "Aprobado con recomendaciones" to "La formulación es clara y rigurosa, pero faltan uno o varios requisitos. Tienes máximo un (1) mes calendario para cumplir las recomendaciones; si no lo haces, la Dirección puede registrar No Cumplió.",
                "Aplazado para nueva sustentación" to "No se demostró claridad en el problema, el procedimiento o la presentación. Tienes un (1) mes calendario no prorrogable para sustentar de nuevo con el Director y los jurados.",
                "Rechazado" to "Hay errores sustanciales en la formulación y no se logran las condiciones requeridas."
            )
            Punto(
                "Trabajo de Grado I",
                "Para iniciar este nivel debe estar aprobado el Proyecto y matriculado Trabajo de Grado I. Debes lograr avances sustanciales en la implementación: recolección, sistematización y avances preliminares de análisis. El Director emite un concepto de cumplimiento o incumplimiento del plan de trabajo."
            )
            Punto(
                "Trabajo de Grado II",
                "Requiere aprobar Trabajo de Grado I. Presentas el informe final, con el aval de tu Director, para que lo lean los jurados y se programe la sustentación. Las opciones de evaluación son las mismas: Aprobado, Aprobado con recomendaciones (un mes calendario) y Aplazado para nueva sustentación (un mes no prorrogable)."
            )
            Texto(
                "El acta original, firmada por el Director y los jurados, se entrega a la Dirección del Programa en las fechas institucionales para registrar Cumplió o No cumplió en la Oficina de Registro y Control."
            )
        }

        // ================================================================
        // SUSTENTACIÓN
        // ================================================================
        if (coincidencias[2]) SeccionTrabajoGrado(
            titulo = "Sustentación",
            icono = Icons.Default.Slideshow,
            inicialmenteAbierta = filtro.isNotBlank()
        ) {
            Punto(
                "Formato",
                "Es una sesión pública con los estudiantes, el Director y los jurados lectores. Tienes de 20 a 25 minutos para presentar; luego los jurados hacen sus observaciones, se abren 10 minutos de participación con preguntas y comentarios, y por último los jurados presentan su evaluación."
            )
            Punto(
                "Asistencia",
                "Es necesario que estén todos los integrantes: el Director, los jurados lectores y todos los estudiantes autores. Si alguien falta sin un motivo justificado, se deja constancia y no se puede llevar a cabo la sustentación."
            )
            Punto(
                "Excepciones",
                "En casos excepcionales y sustentados, si un jurado no puede asistir, se puede aceptar su concepto por escrito, firmado y enviado antes al Director con copia a la Dirección del Programa. También se pueden usar recursos virtuales, como videoconferencia."
            )
            Texto("Las sesiones se realizan en espacios del Instituto de Psicología y se protocolizan con las actas firmadas.")
        }

        // ================================================================
        // DIRECTOR Y JURADOS
        // ================================================================
        if (coincidencias[3]) SeccionTrabajoGrado(
            titulo = "Director y jurados",
            icono = IconosAcademicosGui.Groups,
            inicialmenteAbierta = filtro.isNotBlank()
        ) {
            Punto(
                "Cómo se designa al Director",
                "Parte de un acuerdo entre un docente y los estudiantes, que además considera el aval de las áreas académicas relacionadas. La Dirección del Programa lo oficializa. Puede ser docente del Instituto o de la Universidad; si es de otra área de la Universidad o externo, se pide autorización al Comité de Programa."
            )
            Punto(
                "Qué hace el Director",
                "Orienta todo el proceso hasta la sustentación del informe final. Programa encuentros semanales o quincenales de al menos una hora, avala el anteproyecto, hace seguimiento a los requisitos, avala la solicitud de jurados, emite la nota de Trabajo de Grado II y asesora las observaciones de los jurados. No está para enseñar metodología ni redacción."
            )
            Punto(
                "Jurados lectores",
                "Se nombran dos por cada evaluación (proyecto o informe final), sugeridos por el Director o los estudiantes y designados por la Dirección del Programa. Pueden ser profesores del Instituto, de la Universidad o profesionales con trayectoria en investigación o conocimiento del tema. Si no aceptan, responden por escrito en los ocho días siguientes a la notificación."
            )
            Punto(
                "Si no hay consenso",
                "Si los jurados y el Director no llegan a un consenso en el concepto, el Director puede solicitar por escrito al Comité de Programa el nombramiento de un tercer jurado. Esa solicitud queda registrada en el acta de sustentación."
            )
        }

        // ================================================================
        // MODALIDADES
        // ================================================================
        if (coincidencias[4]) SeccionTrabajoGrado(
            titulo = "Modalidades",
            icono = Icons.Default.Category,
            inicialmenteAbierta = filtro.isNotBlank()
        ) {
            Opciones(
                "Estudios empíricos" to "Pueden usar datos cuantitativos, cualitativos o mixtos, recolectados por ti o ya existentes en bases de datos u otros medios. Duran no más de 12 meses calendario, sin extenderse más de 18, y deben estar vinculados a un proyecto de investigación en curso de un grupo del Instituto de Psicología.",
                "Monografía" to "Trabajo sistemático sobre un tema conceptual específico, completo en sí mismo. No es un resumen de puntos de vista: el énfasis está en la unidad conceptual, ya sea siguiendo un concepto en un autor o contrastando varios.",
                "Revisión (actualizada) de la literatura" to "Exploración y análisis de literatura empírica o teórica sobre un tema relevante de la Psicología, con un análisis de un conjunto de textos. El producto puede ser una revisión narrativa o sistemática, cualitativa o cuantitativa.",
                "Sistematización de práctica" to "Teorizar una experiencia concreta y continua en el tiempo, articulando teoría e investigación a partir de la práctica profesional. Parte de una pregunta de investigación y va más allá de describir lo sucedido.",
                "Publicación de artículo en revista indexada" to "Revistas de Publindex (Colciencias) desde la categoría C. El artículo debe estar publicado o aceptado al postular el documento para evaluar Trabajo de Grado II, hacer parte de un proceso registrado como Proyecto de Trabajo de Grado y contemplar la autoría del docente que dirigió el proyecto en segundo o tercer lugar. No se somete a evaluación interna del Programa."
            )
        }

        // ================================================================
        // CASOS EXCEPCIONALES, ÉTICA Y ESTILO
        // ================================================================
        if (coincidencias[5]) SeccionTrabajoGrado(
            titulo = "Ética, autoría y estilo",
            icono = IconosAcademicosGui.BookOpen,
            inicialmenteAbierta = filtro.isNotBlank()
        ) {
            Punto(
                "Homologación en casos excepcionales",
                "El Comité de Programa puede estudiar equivalencias, por ejemplo con certificación de pertenecer a un grupo o institución de investigación reconocida, o con publicaciones indexadas de proyectos realizados con tu participación. En ambos casos se sustenta de forma presencial."
            )
            Punto(
                "Ética",
                "El trabajo debe respetar la Ley 1090 de 2006 (ejercicio de la Psicología), la Resolución 8430 de 1993 (normas para la investigación en salud) y los principios de la Declaración de Helsinki."
            )
            Punto(
                "Derechos de autor",
                "Se rige por el Acuerdo 023 de 2003 (Estatuto sobre Propiedad Intelectual de la Universidad del Valle). Si alguien se retira de un proyecto, se envía una carta al Comité de Programa firmada por los integrantes y el Director; quien se retira de un proyecto sin terminar debe reiniciar el proceso."
            )
            Punto(
                "Estilo",
                "Para el Proyecto y el Informe Final se recomienda el Manual de estilo y redacción de la APA en su versión más actualizada, aunque se pueden aplicar de forma sistemática otros sistemas de normas."
            )
        }
    }
}

private fun normalizarConsulta(texto: String) = java.text.Normalizer.normalize(
    texto.trim().lowercase(), java.text.Normalizer.Form.NFD
).replace(Regex("\\p{Mn}+"), "")

// Índice local por apartado. Incluye el contenido oculto bajo «Ver más».
private val indiceReglamento = listOf(
    "plazos y ciclo plazo tienes hasta dos 2 semestres para concluir se cuentan desde tu primera matrícula de trabajo grado i terminan con el semestre en que matriculas ii cuándo inicia una vez proyecto fue sustentado aprobado por los jurados lectores es decir la continuación adicionales comité programa autoriza solo casos excepcionales bien justificados debes presentar anticipación comunicación interés prolongar entrega las causas un plan finalizar acta compromiso todo avalado director si no sustentas a tiempo terminas primer años sustentó fechas del calendario calificación será cumplió n c puedes solicitar reingreso define qué asignaturas matricular segundo vencimiento segunda vence máximo sin aprobar pierdes derecho optar título registra aprobó prórroga prórrogas vencimientos",
    "cómo se evalúa seminario de trabajo grado i califica cumplió o no según tus avances en la revisión literatura y precisión tu problema investigación el anteproyecto incluye planteamiento del justificación él sale modalidad final para matricular ii necesitas aprobar presentar avalado por un docente instituto que acepte dirigirte sustentación proyecto ante dos jurados lectores con estos resultados posibles aprobado cumples todos los requisitos conceptuales metodológicos forma recomendaciones formulación es clara rigurosa pero faltan uno varios tienes máximo 1 mes calendario cumplir las si lo haces dirección puede registrar aplazado nueva demostró claridad procedimiento presentación prorrogable sustentar nuevo director rechazado hay errores sustanciales logran condiciones requeridas iniciar este nivel debe estar matriculado debes lograr implementación recolección sistematización preliminares análisis emite concepto cumplimiento incumplimiento plan requiere presentas informe aval lean programe opciones evaluación son mismas acta original firmada entrega a programa fechas institucionales oficina registro control",
    "sustentación formato es una sesión pública con los estudiantes el director y jurados lectores tienes de 20 a 25 minutos para presentar luego hacen sus observaciones se abren 10 participación preguntas comentarios por último presentan su evaluación asistencia necesario que estén todos integrantes autores si alguien falta sin un motivo justificado deja constancia no puede llevar cabo la excepciones en casos excepcionales sustentados jurado asistir aceptar concepto escrito firmado enviado antes al copia dirección del programa también pueden usar recursos virtuales como videoconferencia las sesiones realizan espacios instituto psicología protocolizan actas firmadas",
    "director y jurados cómo se designa al parte de un acuerdo entre docente los estudiantes que además considera el aval las áreas académicas relacionadas la dirección del programa lo oficializa puede ser instituto o universidad si es otra área externo pide autorización comité qué hace orienta todo proceso hasta sustentación informe final encuentros semanales quincenales menos una hora avala anteproyecto seguimiento a requisitos solicitud emite nota trabajo grado ii asesora observaciones no está para enseñar metodología ni redacción lectores nombran dos por cada evaluación proyecto sugeridos designados pueden profesores profesionales con trayectoria en investigación conocimiento tema aceptan responden escrito ocho días siguientes notificación hay consenso llegan concepto solicitar nombramiento tercer jurado esa queda registrada acta",
    "modalidades estudios empíricos pueden usar datos cuantitativos cualitativos o mixtos recolectados por ti ya existentes en bases de u otros medios duran no más 12 meses calendario sin extenderse 18 y deben estar vinculados a un proyecto investigación curso grupo del instituto psicología monografía trabajo sistemático sobre tema conceptual específico completo sí mismo es resumen puntos vista el énfasis está la unidad sea siguiendo concepto autor contrastando varios revisión actualizada literatura exploración análisis empírica teórica relevante con conjunto textos producto puede ser una narrativa sistemática cualitativa cuantitativa sistematización práctica teorizar experiencia concreta continua tiempo articulando teoría e partir profesional parte pregunta va allá describir lo sucedido publicación artículo revista indexada revistas publindex colciencias desde categoría c debe publicado aceptado al postular documento para evaluar grado ii hacer proceso registrado como contemplar autoría docente que dirigió segundo tercer lugar se somete evaluación interna programa",
    "ética autoría y estilo homologación en casos excepcionales el comité de programa puede estudiar equivalencias por ejemplo con certificación pertenecer a un grupo o institución investigación reconocida publicaciones indexadas proyectos realizados tu participación ambos se sustenta forma presencial trabajo debe respetar la ley 1090 2006 ejercicio psicología resolución 8430 1993 normas para salud los principios declaración helsinki derechos autor rige acuerdo 023 2003 estatuto sobre propiedad intelectual universidad del valle si alguien retira proyecto envía una carta al firmada integrantes director quien sin terminar reiniciar proceso informe final recomienda manual redacción apa su versión más actualizada aunque pueden aplicar sistemática otros sistemas",
).map(::normalizarConsulta)
