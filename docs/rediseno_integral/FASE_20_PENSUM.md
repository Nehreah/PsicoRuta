# Fase 20/36 — Pensum

Base: fases 01–19 y corrección de Inicio, navegación y Pensum aplicada después de la fase 17. Referencia visual definitiva: captura 152607.png.

## Cambios
- Encabezado libre: icono académico temático, selector de semestre con título de 22 sp, resumen de asignaturas/créditos, estado con punto y filtro circular con indicador de filtros activos.
- Panel de filtros bajo el encabezado; se conservan las opciones, los callbacks, el selector de semestre, el gesto horizontal, los datos derivados y el diálogo de edición.
- Consejo destacado con degradado y flecha de navegación en semestres 8 y 9. Se mantiene la orientación y el destino de cada consejo; la tarjeta completa es pulsable cuando hay destino.
- Tabla reutilizable `TablaPensumGui`: proporciones 59/20/8/13 para asignatura/código/créditos/nota, cabecera temática, separadores, celdas de 11 sp (código 10 sp) con interlineado de 13 sp y padding vertical de 3 dp. Sin truncamiento explícito ni altura fija; las filas pueden crecer con texto largo. Se conservan notas numéricas, marcas especiales e icono de aprobación.
- Título de requisitos con rol tipográfico de módulo. Las tarjetas de requisitos conservan la corrección anterior; su acabado se aborda en fase 21.
- Se mantiene la barra inferior de cuatro destinos acordada en la corrección de fases 16–17, aunque la referencia individual de Pensum no la muestra.

## Validación
- Comprobación SHA-256 de los 46 archivos protegidos: sin cambios.
- Dos pruebas de instrumentación nuevas: columnas y selección de asignatura; marcas especiales y aprobación.
- No se ejecutó compilación Android ni instrumentación: SDK Android no disponible. Tampoco se verificaron capturas reales o comportamiento táctil en dispositivo. La densidad de las filas es deliberada; en la auditoría de accesibilidad debe verificarse selección táctil y escalas grandes de fuente.
- No se modifican reglas académicas, datos, dependencias ni navegación global.

## Instalación
Descomprimir el ZIP en la raíz del proyecto con las fases anteriores y el parche correctivo aplicados. Reemplazar únicamente los archivos indicados.
