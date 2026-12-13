# Fase 30/36 — Selector de líneas y niveles de prácticas

## Cambios
- Sustitución del selector horizontal desplazable por cinco cápsulas: Educ, Soci, Orga, Clini y Neur, con iconos y selección temática. En pantallas estrechas o con texto ampliado, se distribuyen en varias filas.
- Tres cápsulas de nivel fijas, con estado de aprobación basado en `Asignatura.aprobo()` y acceso al diálogo de detalle original. Clínica y NeuroClínica mantienen identificadores independientes.
- Se identifica el nivel mediante el sufijo romano del nombre de la asignatura, no mediante su posición. Se conservan las posiciones de niveles ausentes; se deshabilita su acceso cuando no hay una asignatura identificada. Si hay coincidencias duplicadas no se elige una arbitrariamente.
- El módulo permanece abierto y la instrucción se mantiene al final. La selección es local y se guarda en el estado de la pantalla, no se escribe en el perfil ni modifica el tema. Se conserva el cálculo de candidatura existente.
- Áreas táctiles de al menos 48 dp, semántica de selección y estado, y botón de información independiente.

## Validación
- Kotlin/JVM: 22 comprobaciones ejecutadas y superadas sobre la función de identificación, incluyendo nombres reales de los dos perfiles incluidos, reordenamiento, faltantes y duplicados.
- SHA-256: los 46 archivos del inventario protegido coinciden con la base.
- Se añadieron 4 pruebas JUnit y 2 pruebas de instrumentación. No se han ejecutado esas suites ni la compilación Android por ausencia de SDK configurado.
- No se añaden dependencias. La fidelidad visual y la accesibilidad en un dispositivo aún no están validadas.

## Aplicación
Descomprimir en la raíz del proyecto después de la fase 29. El ZIP solo contiene los archivos nuevos o modificados de esta fase.
