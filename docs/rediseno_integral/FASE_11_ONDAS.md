# Fase 11/36 — Motor vectorial de ondas y profundidad

## Cambios
- `GeometriaOndas.kt`: curvas Bézier normalizadas y altura inferior adaptada al espacio disponible (29 %, máximo 260 dp).
- `OndasTematicas.kt`: dos capas inferiores con degradados a transparente; onda de encabezado asimétrica; seis paletas con sus variantes claras y oscuras. Se usa `drawWithCache` para conservar paths y pinceles mientras no cambien sus entradas.
- `DecoracionGui.kt`: mantiene las firmas históricas de `ondasGui` y `ondasPensum`; las llamadas existentes reciben la nueva decoración de encabezado.
- `MainActivity.kt`: sustituye la decoración global anterior por las dos ondas inferiores. Se conserva el fondo de la paleta activa, la configuración de insets y toda la navegación. Las ilustraciones temáticas antiguas permanecen en el código, pero dejan de dibujarse en el fondo global para acercarlo a las referencias.
- `OndasTematicasTest.kt`: cuatro casos JUnit para geometría, límites, tamaños inválidos y colores temáticos.

## Validación realizada
- Geometría Kotlin pura compilada con kotlinc y ejecutada en JVM: correcta (curvas normalizadas, límite, dimensiones inválidas).
- Comprobación estática de los 12 colores de onda: seis distintos por modo.
- SHA-256 de los 46 archivos protegidos con los parches 01–11 superpuestos: sin cambios.

## Pendiente
No hay SDK Android configurado: no se ha compilado la integración Compose ni ejecutado JUnit en Gradle. La comparación visual con las referencias requiere dispositivo/emulador. Las superficies, encabezados e iconos se refinarán en sus fases respectivas; el fondo puede quedar oculto por superficies opacas existentes. No se añadieron dependencias ni imágenes rasterizadas.

Aplicar el ZIP sobre el proyecto con las fases 01–10 ya aplicadas.
