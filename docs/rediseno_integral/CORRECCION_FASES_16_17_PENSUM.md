# Corrección de fases 16 y 17 y ajuste preliminar de Pensum

Base: proyecto original y parches 01–17 aplicados en orden. Este parche se aplica en la raíz después de fase 17. No reemplaza las fases anteriores.

## Referencias obligatorias
- Inicio: captura 152598.png: nombre/código, campana y ajustes, resumen unificado, consejo del semestre, horario y tareas plegados, consejería y texto institucional, ondas y barra de cuatro destinos.
- Pensum: captura 152607.png: encabezado libre, consejo, tabla compacta de cuatro columnas, requisitos del plan, electivas e idiomas en dos columnas.

## Cambios
- Inicio agregado como raíz USUARIO de la barra de navegación. Regresar a Inicio restablece el historial a un solo elemento. Los enlaces contextuales conservan el origen y las pantallas de detalle no muestran barra.
- Barra temática redondeada con cuatro destinos. La selección usa el esquema cromático activo, no el violeta fijo.
- Encabezado de Inicio separado de la tarjeta. Nombre/código reales, campana de avisos de agenda y configuración. El menú de ajustes recupera todas las acciones del antiguo FAB, incluida edición personal, importación, respaldo, reporte, agradecimientos y eliminación con confirmación. La opción Acerca de conserva su bandera original.
- La campana muestra tareas guardadas con fecha de hoy o anterior y solo muestra indicador si existen. No se implementan notificaciones push ni se cambia la persistencia de agenda.
- Resumen académico en una sola tarjeta: anillo con porcentaje, selector de línea, créditos y barra. En pantallas estrechas o fuente ampliada se apila para evitar recortes. El anillo y los créditos llevan a Avance.
- Consejo del semestre clicable: octavo abre Prácticas Intro, noveno Trabajo de Grado; otros semestres Pensum. Se retiran accesos redundantes del cuerpo. Horario, tareas y consejería conservan acciones.
- Pensum: se elimina la tarjeta exterior del encabezado; se conservan filtros, selector, tabla compacta y edición. Se añaden descripciones a los requisitos y estados separados de idiomas. «En curso» se basa en grupo registrado y ausencia de nota; la barra únicamente registra aprobación, sin porcentajes inventados. Las fases 20–21 completarán el refinamiento visual.
- Se mantienen las 12 configuraciones cromáticas existentes y no se modifican reglas del core.

## Validación
- 85 comprobaciones de historial ejecutadas en Kotlin/JVM con enumerado de destinos equivalente.
- Pruebas unitarias e instrumentadas actualizadas para cuatro pestañas y acciones del encabezado; no ejecutadas en Android.
- No hay SDK Android configurado: compilación Compose y comparación de capturas pendientes. El parche no equivale a una APK probada.
- No se introduce ninguna dependencia.
