# Fase 19 — Agenda académica vertical

Base: fases 01–18, incluida la corrección de Inicio, navegación y Pensum posterior a fase 17.

## Cambios
- Módulo Tareas plegado inicialmente, conserva su encabezado y contador de todos los registros guardados. Los estados de carga y error no se presentan como cero tareas.
- Agenda vertical agrupada por fecha ISO ascendente; las tareas de hoy se identifican explícitamente, las vencidas se pueden mostrar con un interruptor (ocultas inicialmente) y las fechas inválidas se conservan al final para permitir su corrección.
- Tarjetas internas temáticas, divisores, barra de acento, nombre y asignatura completos, compañero y señal de PDF cuando existan.
- Selector de asignatura con contador y acceso al gestor original. Incluye asignaturas del horario y asignaturas históricas con tareas. El acceso desde una sesión del horario continúa abriendo el gestor correspondiente.
- No se modifican modelos, persistencia, permisos de PDF, lógica de guardado y eliminación, ni los diálogos originales de detalle y edición. No se incorpora apertura de PDF ni notificaciones nuevas.

## Decisiones de diseño
No existe referencia del módulo desplegado; la lista cronológica vertical sigue la estética del horario y las tarjetas ya implementadas. El encabezado sigue la referencia de Inicio. No se agrega una pantalla ni un destino de navegación nuevos. Se reutiliza el desplazamiento vertical de Inicio; no se introduce scroll horizontal.

## Validación
- Agrupación genérica compilada y ejecutada con Kotlin/JVM y la función de validación de fecha extraída sin cambios de AgendaLocal.kt: 6/6 comprobaciones (orden, hoy, vencidas, duplicados, inválidas, vacío).
- Cuatro pruebas JUnit incorporadas, pendientes de ejecución por Gradle.
- 46 archivos de la línea base protegida comprobados por SHA-256.
- Pendientes: compilación Android, comportamiento de diálogos y animación, TalkBack, comparación gráfica en doce variantes y tamaños de pantalla. No se dispone de SDK configurado en el entorno.

## Aplicación
Descomprimir sobre la raíz del proyecto una vez aplicada fase 18. Incluye solo archivos nuevos/modificados de la fase 19. No reemplaza parches anteriores.
