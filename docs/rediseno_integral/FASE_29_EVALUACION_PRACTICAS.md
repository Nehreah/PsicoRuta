# Fase 29/36 — Evaluación de prácticas profesionales

Referencias: 152613.png (plegada), 152615.png (desplegada). Base: proyecto original con fases 01–28 y parche de corrección 16–17/Pensum.

## Cambios
- `ModuloEvaluacionPracticasGui`: superficie temática común, icono con degradado, indicador de cumplimiento al estar plegado, botón de información y transición vertical existente.
- Cuatro módulos inicialmente plegados (`rememberSaveable(false)`), independientes. La sección Líneas de prácticas permanece visible, con una tarjeta destacada y encabezado temático; el rediseño detallado de sus selectores corresponde a la fase 30.
- Las filas de asignaturas básicas presentan bordes individuales, indicador accesible y acceso a edición cuando existe una asignatura asociada.
- Se conservan nueve segmentos de profesionalización, cuatro líneas y seis electivas. Las etiquetas pueden ocupar más de una línea y se amplían las áreas de interacción vertical. Se mantiene el criterio de una asignatura aprobada por línea y la equivalencia clínica/neuroclínica para ese requisito general.
- Banner de candidatura con borde semántico. Se conserva el texto y la función original de cálculo.
- En anchos inferiores a 320 dp disponibles para el encabezado o escala de fuente superior a 1,1, la cápsula se ubica debajo del título para evitar comprimirlo. No se alteran los cálculos ni los datos.

## Validación
- SHA-256 de los 46 archivos protegidos: 46 correctos.
- Inspección estática: cuatro llamadas al módulo común y cuatro estados iniciales plegados. La sección de líneas de prácticas no se envuelve en el módulo plegable.
- Dos pruebas de instrumentación nuevas: alternancia del módulo con estado y contenido, independencia de módulos y acción de información.
- Sin nuevas dependencias. No se ejecutaron las pruebas de instrumentación, compilación Android ni capturas de emulador: SDK Android no configurado en el entorno. La fidelidad visual requiere pruebas reales.

## Aplicación
Descomprimir este parche en la raíz del proyecto después de la fase 28. Contiene exclusivamente archivos nuevos o modificados de esta fase.
