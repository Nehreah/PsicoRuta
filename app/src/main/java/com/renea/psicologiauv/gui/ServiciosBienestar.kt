package com.renea.psicologiauv.gui

/** Datos informativos; las condiciones de acceso se consultan en el sitio oficial. */
internal enum class CategoriaBienestar(val titulo: String) {
    VIDA("Vida universitaria"), SALUD("Salud y apoyo personal"),
    PERMANENCIA("Apoyo económico y académico")
}

internal data class ServicioBienestar(
    val id: String,
    val categoria: CategoriaBienestar,
    val nombre: String,
    val ubicacion: String,
    val resumen: String,
    val acceso: String,
    val enlace: String,
    val accion: String = "Consultar servicio"
)

internal const val MAPA_CAMPUS_BIENESTAR = "https://univalle.edu.co/la-universidad/mapa-del-campus"
internal const val PORTAL_BIENESTAR = "https://vicebienestar.univalle.edu.co/"

internal val serviciosBienestar = listOf(
    ServicioBienestar("restaurante", CategoriaBienestar.VIDA, "Restaurante universitario", "D14 · antes 389",
        "Almuerzo universitario y compra de tiquetes. También hay servicio de entrega en San Fernando.",
        "El acceso estudiantil se habilita con Registro Académico. Consulta la compra de tiquetes, los comedores habilitados y los horarios antes de asistir.",
        "https://vicebienestar.univalle.edu.co/restaurante-universitario/como-acceder-al-servicio", "Tiquetes y acceso"),
    ServicioBienestar("biblioteca", CategoriaBienestar.VIDA, "Biblioteca Mario Carvajal", "E19 · antes 318",
        "Préstamo y consulta de libros, salas de estudio, recursos para investigación y servicios digitales.",
        "Consulta el catálogo, las condiciones de préstamo, las bases de datos y la disponibilidad de salas en el portal de Bibliotecas.",
        "https://biblioteca.univalle.edu.co/", "Catálogo y servicios"),
    ServicioBienestar("cdu", CategoriaBienestar.VIDA, "Centro Deportivo Universitario (CDU)", "C5 · antes 390 · zona C",
        "Gimnasio, escenarios deportivos y programas de actividad física; las piscinas están identificadas como C22.",
        "Revisa los horarios, condiciones de ingreso y el procedimiento de reserva de escenarios en Cultura, Recreación y Deporte.",
        "https://vicebienestar.univalle.edu.co/cultura-recreacion-y-deporte", "Escenarios y horarios"),
    ServicioBienestar("cultura", CategoriaBienestar.VIDA, "Cultura y recreación", "C5 · oficina 1007 (jefatura)",
        "Grupos artísticos, actividades recreativas, eventos culturales y espacios de participación.",
        "Consulta la programación y las inscripciones de cada actividad. La sede de cada actividad puede ser diferente de la oficina de coordinación.",
        "https://vicebienestar.univalle.edu.co/cultura-recreacion-y-deporte", "Programación e inscripción"),
    ServicioBienestar("salud", CategoriaBienestar.SALUD, "Servicio de Salud Estudiantil", "D7 · antes 384 · piso 2",
        "Atención médica, odontología y actividades de promoción y prevención según la oferta estudiantil.",
        "Solicita una cita por los canales oficiales: (602) 3212100, ext. 7686. El servicio es complementario a tu EPS. En San Fernando: edificio 100, calle 4B # 36-140.",
        "https://vicebienestar.univalle.edu.co/servicio-medico-estudiantil/solicitud-de-citas", "Solicitar cita"),
    ServicioBienestar("psicologia", CategoriaBienestar.SALUD, "Servicio Psicológico", "D7 · contacto de Salud Estudiantil",
        "Orientación psicológica y actividades de prevención y promoción de salud mental.",
        "Consulta las modalidades de atención y solicita una cita al (602) 3212100, ext. 7115 o 7686. Confirma el consultorio al agendar.",
        "https://vicebienestar.univalle.edu.co/index.php/servicio-medico-estudiantil/servicio-psicologico", "Conocer la atención"),
    ServicioBienestar("desarrollo", CategoriaBienestar.PERMANENCIA, "Desarrollo Humano y Promoción Socioeconómica", "A2 · antes 306 · Alirio Sardi Dorronsoro",
        "Acompañamiento psicosocial, subsidios económicos, becas de alimentación y programas de apoyo a la permanencia.",
        "Consulta las convocatorias, requisitos y fechas de postulación. Los apoyos no se conceden automáticamente; dependen de las condiciones de cada programa.",
        "https://vicebienestar.univalle.edu.co/desarrollo-humano-y-promocion-socioeconomica", "Convocatorias y apoyos"),
    ServicioBienestar("monitorias", CategoriaBienestar.PERMANENCIA, "Monitorías y fomento al empleo", "A2 · Desarrollo Humano",
        "Orientación sobre oportunidades de apoyo en docencia, investigación y gestión universitaria.",
        "Revisa los requisitos y los procesos de selección de las convocatorias antes de postularte.",
        "https://vicebienestar.univalle.edu.co/desarrollo-humano-y-promocion-socioeconomica/fomento-al-empleo", "Consultar oportunidades"),
    ServicioBienestar("dexia", CategoriaBienestar.PERMANENCIA, "Acompañamiento académico · DEXIA", "E18 · espacio 106",
        "Consejería Estudiantil, Estrategia ASES y otras rutas de acompañamiento a la trayectoria universitaria.",
        "Consulta el ecosistema de acompañamiento y elige el programa correspondiente a tu necesidad. Verifica sus condiciones de acceso.",
        "https://dexia.univalle.edu.co/acompanamiento-integral/ecosistema-de-acompanamiento-estudiantil", "Rutas de acompañamiento"),
    ServicioBienestar("redcaal", CategoriaBienestar.PERMANENCIA, "RedCAAL · Aprendizaje de idiomas", "E18 · espacio 2020",
        "Centro de recursos con clubes, asesorías y actividades de aprendizaje de lenguas extranjeras.",
        "Consulta la programación, los idiomas disponibles y las modalidades de inscripción.",
        "https://redcaal.univalle.edu.co/campus-melendez", "Actividades y recursos"),
    ServicioBienestar("inclusion", CategoriaBienestar.SALUD, "Discapacidad e inclusión", "D17 · zona lateral",
        "Rutas de acompañamiento y accesibilidad para apoyar la participación y permanencia universitaria.",
        "Consulta las rutas para estudiantes y la oferta de apoyos. Confirma la ubicación de la atención antes de desplazarte.",
        "https://vicebienestar.univalle.edu.co/index.php/politica-discapacidad-e-inclusion/acompanamiento", "Rutas de inclusión")
)
