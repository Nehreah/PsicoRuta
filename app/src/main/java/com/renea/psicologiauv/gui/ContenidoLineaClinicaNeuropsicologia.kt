package com.renea.psicologiauv.gui

/** Contenido editorial provisional de dos modalidades de una misma línea informativa. */
internal fun contenidoLineaClinicaNeuropsicologia(): ContenidoLineaProfesional = ContenidoLineaProfesional(
    titulo = "Psicología Clínica y Neuropsicología",
    descripcion = "Aborda la salud mental, el bienestar psicológico y las relaciones entre los procesos cognitivos, emocionales y conductuales. Sus dos modalidades comparten fundamentos de evaluación, investigación y ética, pero tienen objetos de estudio y ámbitos de aplicación diferenciados.",
    campos = "• Promoción de la salud mental y prevención de dificultades psicológicas.\n• Evaluación y acompañamiento psicológico.\n• Evaluación del funcionamiento cognitivo.\n• Apoyo a procesos de rehabilitación neuropsicológica.",
    competencias = "• Escucha activa, observación y comunicación respetuosa.\n• Análisis de información psicológica y cognitiva.\n• Razonamiento clínico y reflexión sobre los límites de la propia competencia.\n• Confidencialidad, consentimiento informado y trabajo interdisciplinario.",
    actividades = "• Apoyar actividades de promoción y psicoeducación.\n• Colaborar en la organización y análisis de información de evaluación.\n• Participar en actividades de acompañamiento y seguimiento autorizadas.\n• Apoyar programas de estimulación o rehabilitación cognitiva según el contexto.\nEstas actividades son ejemplos generales y se realizan dentro del alcance formativo y bajo supervisión profesional; no implican diagnóstico ni intervención autónomos.",
    contextos = "Servicios de salud, centros de atención psicológica, programas de promoción de salud mental, centros de rehabilitación y equipos interdisciplinarios. Los lugares de práctica dependen de la oferta y los convenios del programa.",
    formacion = "Psicología clínica, neuropsicología, psicopatología, procesos cognitivos, evaluación psicológica, investigación y ética profesional. Estos son ejes generales de formación, no un listado oficial de asignaturas o prerrequisitos.",
    apartados = listOf(
        SeccionLineaProfesional("Psicología Clínica", "Se centra en comprender los procesos psicológicos asociados al bienestar y al malestar emocional, así como en su evaluación, prevención y atención. Considera la historia, las relaciones y el contexto de cada persona, y promueve intervenciones fundamentadas y éticas."),
        SeccionLineaProfesional("Neuropsicología", "Estudia las relaciones entre el cerebro, la cognición, las emociones y la conducta. Se interesa por funciones como la atención, la memoria, el lenguaje y las funciones ejecutivas, y por cómo sus cambios pueden afectar la vida cotidiana. Contribuye a la evaluación y rehabilitación cognitiva dentro de equipos profesionales.")
    )
)
