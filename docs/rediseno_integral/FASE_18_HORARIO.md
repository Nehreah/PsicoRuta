# Fase 18 — Horario semanal

Base: fases 01–17 y Correccion_16_17_Pensum. Referencia: 152623.jpg.

- Lista vertical de días con sesiones, orden lunes a domingo y luego horas de inicio, fin y nombre. No se descartan sesiones de días desconocidos.
- Panel lateral de día y contador, acento vertical por sesión, divisores internos, metadatos adaptables y nombres sin límite de líneas. El día actual se distingue mediante borde y etiqueta Hoy.
- Se omiten días vacíos para seguir la referencia. La cantidad de sesiones del encabezado procede de la lista real; no se reproduce el contador ficticio de la imagen.
- Conserva el módulo plegado inicialmente, el diálogo de detalles, gestión de tareas, importación y estados especiales. No se modifica el repositorio ni las reglas académicas.
- La paleta activa determina colores; no se incluyen recursos gráficos ni dependencias nuevas.

## Validación

Las 46 huellas de archivos protegidos coinciden. Se añadieron cuatro pruebas unitarias de agrupación y una prueba de interfaz. Compilación Android y ejecución de pruebas pendientes; no se dispone de SDK Android. El intento de compilación JVM auxiliar no concluyó. No se ha validado visualmente en dispositivo.

Aplicar el ZIP después de la corrección de Inicio y Pensum, en la raíz del proyecto.
