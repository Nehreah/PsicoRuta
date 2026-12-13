# Fase 14 — Indicadores de progreso

Base: ZIP original más fases 01–13 aplicadas en orden. Entrega incremental, solo archivos nuevos o modificados.

## Implementación
- `GeometriaProgreso.kt`: normalización de fracciones, relleno por unidad de créditos y geometría de arcos, sin dependencias Android.
- `IndicadoresProgresoGui.kt`: barra lineal, segmento, arco completo/semicírculo y etiqueta Cumple/No cumple. Las seis paletas suministran sus extremos en modo oscuro; en claro se deriva el degradado del acento oscuro de cada esquema. Se ajustan los extremos temáticos para buscar un contraste de al menos 3:1 contra la pista. Los colores semánticos explícitos conservan su color.
- `PantallaAvance.kt`: anillo principal, barra de créditos y barras por área migradas; se conserva la animación y los datos del modelo.
- `PantallaPensum.kt`: segmentos de complementarios, electivas y dos niveles de idiomas migrados sin inventar porcentajes ni cambiar acciones.
- `PantallaPracticas.kt`: segmentos de líneas, electivas y profesionalización, semicírculo de créditos y estados de módulos migrados. 24/27 conserva ocho segmentos llenos; 25/27 o 26/27 muestran el noveno parcial, sin cambiar el cumplimiento. La barra de cada línea sigue siendo binaria: al menos un nivel aprobado equivale a un requisito satisfecho, no a la finalización de los tres niveles. Las acciones de los segmentos permanecen en sus modificadores.
- `IndicadoresProgresoTest.kt`: cuatro pruebas JUnit para límites, segmentos, geometría y paletas.

## Validación realizada
- Kotlin/JVM: compilación de GeometriaProgreso.kt y ejecución de 11 comprobaciones de límites/segmentos y 96 combinaciones de geometría, todas correctas.
- SHA-256: 46/46 archivos protegidos de la fase 02 intactos.
- No se alteran Gradle, datos, persistencia, navegación o reglas académicas.

## Validación pendiente
- Compilación Android/Compose, ejecución de JUnit, contraste renderizado, interacción de TalkBack y revisión de capturas en las doce variantes. No hay SDK Android configurado en este entorno. Los colores y dimensiones se contrastarán visualmente en la auditoría posterior; los objetivos táctiles compactos se revisarán durante las fases específicas de Pensum y Prácticas.
- Las etiquetas y distribución definitiva de idiomas, prácticas y avance quedan para sus fases específicas.
