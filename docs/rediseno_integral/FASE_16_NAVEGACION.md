# Fase 16 — Navegación académica

## Alcance
Se integra una barra inferior temática con Pensum, Prácticas (introducción) y Trabajo de grado. Usa iconos vectoriales de la fase 12, tokens de dimensiones y tipografía de fases 03–04 y MaterialTheme para las doce variantes. Cada destino tiene semántica de pestaña y selección exclusiva, un mínimo de 60 dp de alto y etiquetas que pueden envolver. La barra ocupa espacio en Scaffold y gestiona los insets laterales e inferiores; el contenido consume el padding de Scaffold en lugar de reservar dos veces la barra del sistema.

## Decisiones
- Barra visible solo en las tres pantallas raíz académicas. Perfil, Avance, Grado, evaluación de prácticas y Reglamento conservan pantalla completa. Los cuatro futuros detalles de líneas profesionales podrán abrirse sin barra.
- Se conserva el perfil como entrada y sus atajos actuales. El botón superior de inicio vuelve al perfil; el botón adicional de retroceso aparece en detalles y recorridos contextuales. Ambos tienen área táctil de 48 dp.
- Cambiar de pestaña sustituye el recorrido por Perfil → pestaña elegida; pulsar la activa no lo altera. Los enlaces contextuales conservan historial (p. ej. Pensum → Trabajo de grado → Reglamento); Atrás restaura el origen. Se conserva SaveableStateHolder por destino, sin cambiar estados académicos.
- No se introduce una dependencia de navegación ni se altera la persistencia del estudiante.

## Validación
- Reconstrucción de la base original y aplicación de ZIP 01–15 en orden.
- 39 comprobaciones de la lógica de historial ejecutadas mediante Kotlin/JVM, usando una réplica mínima de los nombres del enum de producción (sin iconos Compose).
- Cuatro pruebas JUnit de historial y una de instrumentación Compose añadidas; no ejecutadas en Android.
- Verificación SHA-256: 46/46 archivos protegidos intactos.
- Pendiente: compilación Android, prueba de rotación y restauración, comprobación del estado de semestre y filtros al alternar pestañas, TalkBack, escala tipográfica, navegación de gestos y tres botones, y comparación visual de los seis temas en claro/oscuro. El entorno carece del SDK Android configurado.

## Aplicación
Descomprimir el ZIP de fase 16 en la raíz sobre la fase 15. Incluye exclusivamente cinco archivos nuevos/modificados más este informe.
