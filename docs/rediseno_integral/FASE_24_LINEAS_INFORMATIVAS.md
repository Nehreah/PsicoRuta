# Fase 24/36 — Plantilla y navegación de líneas profesionales

Base: proyecto original con fases 01–23 y corrección 16/17/Pensum aplicada después de la fase 17.

Las cuatro filas de Prácticas Intro abren destinos independientes (LINEA_SOCIAL, LINEA_ORGANIZACIONAL, LINEA_EDUCATIVA, LINEA_CLINICA_NEURO). Se agregan al final del enumerado sin renombrar los destinos anteriores. El historial y SaveableStateProvider existentes conservan el regreso contextual. Las nuevas pantallas son detalles sin barra inferior; Atrás retorna a la introducción, Inicio al perfil. Evaluar mantiene su ruta anterior. No se modifica el tema, la selección profesional, el perfil ni el cálculo de requisitos.

Plantilla común: encabezado, descripción y campos visibles, cuatro acordeones inicialmente plegados con estado guardable, secciones adicionales para Clínica y Neuropsicología, nota de carácter provisional. Usa tokens, iconos, tarjetas, fondo y paleta existentes. Los textos se concentran en ContenidoLineasProfesionales.kt para su ampliación posterior; las fases 25–28 desarrollarán cada pantalla. No se atribuyen contenidos al programa oficial ni se incorporan convenios, requisitos o lugares de prácticas específicos.

Validación: 28 comprobaciones Kotlin/JVM ejecutadas con la lógica de navegación, mapeo y contenido reales y una réplica del enum extraída de MainActivity sin iconos Android. Tres pruebas JUnit y dos de instrumentación añadidas, no ejecutadas. 46 archivos protegidos verificados mediante SHA-256. No se dispone de SDK Android configurado: compilación integral, ejecución de pruebas Compose y fidelidad visual en dispositivo pendientes.
