# Fase 15 — Módulos desplegables

Base: ZIP original más los parches 01–14 aplicados en orden. Este parche es incremental.

## Implementación

- `ModulosDesplegablesGui.kt`: encabezado con rol de botón, descripción del estado y etiqueta de acción; contenido con expansión vertical desde arriba (220 ms), contracción (160 ms), aparición (180 ms) y desaparición (150 ms). Compose gestiona la escala de animación del sistema. El contenedor Column conserva el orden y espaciado de hijos.
- Prácticas: cuatro módulos inicialmente plegados; mantienen `rememberSaveable`, estados de cumplimiento, edición e información. Líneas de prácticas sigue siempre visible.
- Trabajo de grado: los cuatro hitos y las seis secciones de reglamento usan la transición común; Plazos y ciclo sigue inicialmente abierto. No se alteran los textos ni las reglas.
- Horario y tareas: conservan el plegado inicial y las acciones de detalle, importación, edición y gestión.
- Se mantiene la animación existente de otros elementos de PantallaEditar.

## Validación

- Inspección estática: ocho sitios de integración (cuatro de prácticas, dos componentes de grado/reglamento, uno de horario y uno de tareas). Los componentes de grado se instancian varias veces.
- Dos pruebas de instrumentación nuevas: alternancia y orden vertical del contenido; acción de información independiente.
- Se verificó SHA-256 de los 46 archivos protegidos.
- Pendiente: compilación Android, ejecución de instrumentación, TalkBack, escalado tipográfico, animaciones con escala cero y comparación visual en dispositivo. El entorno no dispone del SDK Android.

## Pruebas manuales de aceptación

1. Abrir Evaluación de prácticas: cuatro módulos plegados con indicador de cumplimiento; líneas de prácticas visible.
2. Desplegar y plegar cada módulo; comprobar que los contenidos aparecen en orden y no se superponen. Tocar información sin cambiar el estado del módulo; editar una asignatura.
3. Abrir trabajo de grado: comprobar los hitos, sus textos y el regreso desde reglamento. Plazos y ciclo inicialmente abierto; los demás plegados. Probar Ver más/menos.
4. Abrir horario y tareas: verificar estados vacío, carga y datos; pulsar una clase o tarea y comprobar los diálogos existentes.
5. Repetir cambios de estado rápidos, rotación del dispositivo, modo claro/oscuro, escala de animación cero y lectura con TalkBack.
