package com.renea.psicologiauv.gui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.renea.psicologiauv.ui.theme.TipografiaGui
import com.renea.psicologiauv.ui.theme.TokensVisuales

/** Orientación pedagógica original. No sustituye el reglamento ni las indicaciones del Programa. */
@Composable
fun PantallaGuiaTrabajoGrado(modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = TokensVisuales.margenPantalla, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(EstiloGui.espacio8)
    ) {
        EncabezadoGui("Cómo hacer tu trabajo de grado", "Guía práctica de investigación", IconosAcademicosGui.BookOpen)
        TarjetaTematicaGui(Modifier.fillMaxWidth(), variante = VarianteTarjetaGui.DESTACADA) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("De una idea a una investigación", Modifier.weight(1f), style = TipografiaCompacta.tituloModulo, color = scheme.onSurface)
                    IlustracionRuta(ArteRuta.GUIA, Modifier.size(88.dp))
                }
                Texto("El trabajo de grado es una experiencia de formación investigativa: aprenderás a formular un problema de Psicología, elegir una manera rigurosa de estudiarlo y comunicar tus conclusiones. No necesitas resolver un problema enorme; necesitas delimitarlo y justificar tus decisiones.")
                HorizontalDivider(color = scheme.outlineVariant)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DatoGuiaTG("4", "Etapas", Modifier.weight(1f))
                    DatoGuiaTG("5", "Modalidades", Modifier.weight(1f))
                    DatoGuiaTG("2", "Sustentaciones", Modifier.weight(1f))
                }
            }
        }
        Text("Empieza por aquí", style = TipografiaCompacta.tituloModulo, color = scheme.onSurface, modifier = Modifier.padding(start = 4.dp))
        SeccionTrabajoGrado("De tu interés a una pregunta", IconosAcademicosGui.Target, inicialmenteAbierta = true) {
            Punto("1. Explora", "Anota un fenómeno psicológico que te interese y realiza lecturas exploratorias para conocer cómo se ha estudiado.")
            Punto("2. Delimita", "Define qué aspecto estudiarás, en qué contexto y, si procede, con qué población. Comprueba el tiempo, el acceso y los recursos disponibles.")
            Punto("3. Pregunta", "Transforma el interés en una pregunta investigable.")
            Surface(shape = EstiloGui.radio12, color = scheme.tertiaryContainer) {
                Text("Ejemplo · De bienestar universitario a ¿cómo describen estudiantes de primer semestre su adaptación académica?",
                    Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
            }
            Punto("4. Alinea", "El objetivo general debe responder a la pregunta; los objetivos específicos deben aportar pasos necesarios para lograrlo. Escoge el método después de definir qué necesitas saber.")
            Punto("Busca con un propósito", "Combina términos del fenómeno y del contexto en bases académicas. Al leer, anota la pregunta del estudio, método, hallazgos y límites. Usa esas notas para detectar qué falta por comprender, en vez de acumular artículos.")
            Punto("Antes de continuar", "Comenta tu idea con un docente de una línea afín y revisa con él la viabilidad, la modalidad y los requisitos éticos.")
        }
        SeccionTrabajoGrado("Elige tu modalidad", IconosAcademicosGui.Layers) {
            Texto("La Resolución 60-2019 contempla estas cinco modalidades. Los ejemplos son propuestas didácticas, no temas aprobados por el Programa.")
            ModalidadGuiaTG("Estudio empírico", "Para responder preguntas con datos observados o disponibles.",
                "Cuantitativo: estudia variables y relaciones mediante mediciones. Cualitativo: interpreta experiencias, significados o procesos. Mixto: integra ambos enfoques con una justificación.",
                "Explorar la relación entre hábitos de estudio y adaptación universitaria; comprender experiencias de transición a la universidad.",
                "Diseño, acceso a datos, instrumentos o técnicas, análisis y discusión. Confirma la vinculación con un proyecto de investigación de un grupo del Instituto (art. 18).")
            ModalidadGuiaTG("Monografía", "Para desarrollar un problema conceptual delimitado.",
                "Contrasta argumentos, reconstruye un concepto y elabora una interpretación propia apoyada en fuentes. No consiste en juntar resúmenes ni requiere por sí misma encuestas.",
                "Analizar el concepto de memoria de trabajo en dos perspectivas teóricas.",
                "Una argumentación coherente organizada en capítulos y conclusiones que respondan a la pregunta.")
            ModalidadGuiaTG("Revisión actualizada de literatura", "Para conocer qué evidencia existe sobre una pregunta.",
                "Define un alcance, busca fuentes pertinentes y sintetiza hallazgos, diferencias y vacíos. Puede adoptar una revisión narrativa o sistemática, según el objetivo y el método acordados.",
                "Revisar investigaciones sobre apoyo social y adaptación universitaria.",
                "Una síntesis crítica con criterios de búsqueda, selección y análisis explícitos.")
            ModalidadGuiaTG("Sistematización de práctica", "Para aprender de una experiencia profesional concreta.",
                "Recupera registros de una experiencia, interpreta críticamente lo ocurrido y relaciona lo aprendido con referentes psicológicos. No es solo describir actividades ni sustituye la práctica profesional.",
                "Analizar aprendizajes de una experiencia de acompañamiento académico.",
                "Una interpretación de la experiencia, conclusiones y aprendizajes útiles para futuras intervenciones.")
            ModalidadGuiaTG("Publicación de artículo en revista indexada", "Para comunicar resultados de un proceso de investigación mediante un artículo.",
                "Revisa con tu director la revista, sus exigencias, la autoría y el registro del proyecto. El artículo debe cumplir las condiciones institucionales del art. 18; enviarlo no equivale a tenerlo aceptado.",
                "Preparar un artículo derivado de una investigación de un grupo del Instituto.",
                "Artículo aceptado o publicado conforme al reglamento; confirma los requisitos y tiempos con el Programa.")
        }
        SeccionTrabajoGrado("Tu ruta en cuatro etapas", IconosAcademicosGui.Calendar) {
            PasoGuiaTG("VII", "Seminario I · Anteproyecto", "Lee, delimita el problema, acuerda la modalidad y revisa antecedentes con tu director. El resultado es un anteproyecto avalado.", "¿Puedo explicar qué quiero investigar y por qué es pertinente?")
            PasoGuiaTG("VIII", "Seminario II · Proyecto", "Formula objetivos, sustenta el problema y justifica la metodología. Organiza el cronograma y los aspectos éticos. Presenta el proyecto a evaluación y sustentación.", "¿Mi método permite responder la pregunta con los recursos disponibles?")
            PasoGuiaTG("IX", "Trabajo de Grado I · Ejecución", "Implementa el proyecto aprobado, documenta decisiones, organiza la información y elabora análisis preliminares. Entrega avances a tu director.", "¿Puedo mostrar evidencia verificable de lo que he realizado?")
            PasoGuiaTG("X", "Trabajo de Grado II · Informe final", "Completa el análisis, discute hallazgos, reconoce limitaciones y prepara la defensa. Entrega el informe avalado y atiende las observaciones de los jurados.", "¿Las conclusiones responden a la pregunta sin ir más allá de la evidencia?")
        }
        SeccionTrabajoGrado("Cómo construir tus documentos", IconosAcademicosGui.Description) {
            Punto("Anteproyecto", "Presenta la idea delimitada, antecedentes iniciales, problema, justificación y una aproximación al método. Es un punto de partida, no el informe final.")
            Punto("Proyecto", "Explica qué harás y cómo: problema, objetivos, fundamentos, método, recursos, tiempos y consideraciones éticas. Ajusta la estructura a la modalidad y a las orientaciones del director.")
            Punto("Informe final", "Explica qué realizaste, qué encontraste y cómo lo interpretas. Vincula los resultados con tus objetivos, discute límites y presenta conclusiones. En una monografía, organiza la argumentación en capítulos.")
            Punto("Consejo de escritura", "Cada párrafo debe cumplir una función: formular una idea, respaldarla, analizarla y conectarla con el argumento. Registra referencias desde la primera lectura y revisa las normas de presentación acordadas.")
        }
        SeccionTrabajoGrado("Del método al análisis", IconosAcademicosGui.BarChart) {
            Punto("Si trabajas con mediciones", "Traduce los conceptos a variables medibles. Define la unidad de análisis, selección de participantes o datos, instrumentos y análisis antes de recoger información. Revisa el funcionamiento de los instrumentos con tu director y organiza una matriz de datos sin identificadores innecesarios.")
            Punto("Si estudias experiencias", "Define cómo producirás o seleccionarás la información y cómo la interpretarás. Conserva un registro de decisiones analíticas y conecta tus interpretaciones con la evidencia disponible.")
            Punto("Si trabajas con textos", "En una monografía, ordena las fuentes por problemas conceptuales y relaciones entre argumentos. En una revisión, documenta además cómo encontraste y seleccionaste los estudios.")
            Punto("Si sistematizas una práctica", "Delimita una situación de la experiencia, identifica fuentes y registros, reconstruye lo ocurrido y examina qué factores ayudan a explicar los resultados. Conecta los aprendizajes con la teoría y futuras prácticas.")
            Punto("Comprueba la coherencia", "Un estudio correlacional, por ejemplo, permite estudiar asociaciones, pero por sí solo no demuestra causalidad. La conclusión debe corresponder al alcance de tu diseño.")
        }
        SeccionTrabajoGrado("Organiza tu trabajo y las asesorías", IconosAcademicosGui.Groups) {
            Punto("Tu director", "Orienta las decisiones académicas; tú eres responsable de estudiar, escribir y ejecutar el trabajo. Acuerda encuentros y lleva avances concretos, dudas y decisiones pendientes.")
            Punto("Un plan manejable", "Divide cada entrega en tareas semanales pequeñas: buscar fuentes, leer, escribir, revisar y corregir. Reserva tiempo para observaciones y trámites.")
            Punto("Trabajar en equipo", "Acuerden responsabilidades, autoría y fechas. Mantengan un registro compartido de versiones y decisiones. Consulten al Programa si cambia la composición del equipo.")
            Punto("Jurados", "Recibe sus comentarios como parte de la revisión académica. Organiza una tabla personal con observación, respuesta y cambio realizado; consulta al director cuando haya desacuerdos.")
        }
        SeccionTrabajoGrado("Investiga con responsabilidad", IconosAcademicosGui.ShieldCheck) {
            Punto("Antes de recoger información", "Consulta los avales que corresponden a tu diseño. Protege la participación voluntaria, el consentimiento cuando proceda y la confidencialidad. Acuerda cómo se guardarán y usarán los datos.")
            Punto("Integridad", "Cita las fuentes, no inventes información ni resultados, conserva registros y respeta los acuerdos de propiedad intelectual. Si debes cambiar el método, consulta al director antes de hacerlo.")
            Punto("Al comunicar", "Evita identificar participantes innecesariamente; presenta las limitaciones y diferencia los hallazgos de tus interpretaciones. La Resolución 60-2019 aborda ética y autoría en los arts. 20 y 21.")
        }
        SeccionTrabajoGrado("Prepara tu sustentación", IconosAcademicosGui.School) {
            Punto("Ensaya", "Organiza una exposición con pregunta, objetivos, fundamento, método y aporte. Para el proyecto, explica lo que harás; para el informe, muestra lo que encontraste y cómo llegaste a tus conclusiones.")
            Punto("Tiempo", "La resolución establece una presentación de 20 a 25 minutos, seguida de observaciones de los jurados y 10 minutos para participación del público (art. 13). Practica con cronómetro.")
            Punto("Responde con criterio", "Escucha cada pregunta, explica el razonamiento detrás de tus decisiones y reconoce lo que tu investigación no puede responder. Registra las recomendaciones y verifica los plazos oficiales.")
        }
        SeccionTrabajoGrado("Antes de entregar: autoevaluación", IconosAcademicosGui.EmojiEvents) {
            listOf(
                "La pregunta es concreta y pertinente para Psicología.",
                "Los objetivos, la metodología y los resultados esperados guardan coherencia.",
                "El alcance es viable y las fuentes están correctamente citadas.",
                "Revisé los requisitos éticos, de autoría y de presentación con mi director.",
                "El documento está revisado y conozco las fechas y trámites del Programa."
            ).forEachIndexed { i, pregunta -> Punto("${i + 1}", pregunta) }
            Texto("Esta autoevaluación orienta tu preparación; no certifica la aprobación de una etapa.")
        }
        TarjetaTematicaGui(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Fuentes y alcance", style = TipografiaGui.cuerpo, fontWeight = FontWeight.Bold, color = scheme.onSurface)
                Texto("Orientación elaborada a partir del Manual del proceso de trabajo de grado (apartados 1–5, monografía, investigación cuantitativa y sistematización) y la Resolución 60-2019 (arts. 2–6, 9–13, 18, 20–22).")
                Texto("Los documentos no coinciden en todos los trámites. Esta guía toma la resolución aportada como referencia normativa y el manual como apoyo formativo. Confirma fechas, formatos y requisitos vigentes con la Dirección del Programa. Los ejemplos y consejos son ilustrativos.")
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun DatoGuiaTG(valor: String, etiqueta: String, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(valor, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        Text(etiqueta, style = TextoChico, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ModalidadGuiaTG(titulo: String, utilidad: String, enfoque: String, ejemplo: String, producto: String) {
    Surface(shape = EstiloGui.radio10, color = MaterialTheme.colorScheme.surfaceContainerHigh, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(titulo, style = TipografiaGui.cuerpo, fontWeight = FontWeight.Bold, color = colorTinta())
            Texto(utilidad)
            Punto("Cómo funciona", enfoque)
            Punto("Ejemplo", ejemplo)
            Punto("Qué producirías", producto)
        }
    }
}

@Composable
private fun PasoGuiaTG(semestre: String, titulo: String, tarea: String, comprobacion: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(shape = EstiloGui.radio10, color = MaterialTheme.colorScheme.primaryContainer) {
            Box(Modifier.size(34.dp), contentAlignment = Alignment.Center) {
                Text(semestre, style = TextoEtiqueta, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(titulo, style = TipografiaGui.cuerpo, fontWeight = FontWeight.Bold, color = colorTinta())
            Texto(tarea)
            Punto("Comprueba", comprobacion)
        }
    }
}
