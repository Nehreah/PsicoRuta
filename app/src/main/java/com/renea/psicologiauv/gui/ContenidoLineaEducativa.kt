package com.renea.psicologiauv.gui

/** Contenido editorial provisional, independiente del plan de estudios y de los requisitos. */
internal fun contenidoLineaEducativa(): ContenidoLineaProfesional = ContenidoLineaProfesional(
    titulo = "Psicología Educativa",
    descripcion = "Estudia los procesos psicológicos que intervienen en el aprendizaje, la enseñanza y la participación en contextos educativos. Busca comprender cómo las características de las personas, sus relaciones y las condiciones del entorno influyen en su desarrollo y bienestar.",
    campos = "• Aprendizaje y estrategias de estudio.\n• Orientación educativa y vocacional.\n• Inclusión, accesibilidad y diversidad.\n• Convivencia y acompañamiento estudiantil.",
    competencias = "• Escucha activa y comunicación con estudiantes y equipos educativos.\n• Observación y análisis de necesidades educativas.\n• Diseño y evaluación de estrategias de acompañamiento.\n• Trabajo interdisciplinario, confidencialidad y reflexión ética.",
    actividades = "• Apoyar la identificación de necesidades de aprendizaje y participación.\n• Colaborar en talleres de estrategias de estudio y adaptación académica.\n• Participar en proyectos de inclusión, orientación y convivencia.\n• Contribuir al seguimiento de programas de acompañamiento estudiantil.\nEstas actividades son ejemplos generales y se realizan según el contexto y bajo supervisión profesional.",
    contextos = "Instituciones escolares, universidades, programas de formación, servicios de orientación y proyectos educativos comunitarios. Los lugares de práctica dependen de la oferta y los convenios del programa.",
    formacion = "Psicología del desarrollo, psicología del aprendizaje, evaluación de necesidades educativas, investigación y ética profesional. Estos son ejes generales de formación, no un listado oficial de asignaturas o prerrequisitos.",
    apartados = listOf(
        SeccionLineaProfesional("Enfoque de trabajo", "Comprender las barreras y los recursos que influyen en el aprendizaje y la participación, sin reducir las dificultades a características individuales. Colaborar con estudiantes, familias y equipos educativos para favorecer entornos accesibles, inclusivos y respetuosos de la diversidad.")
    )
)
