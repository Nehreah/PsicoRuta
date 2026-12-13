# Fase 33 — Configuración, formularios, diálogos e importación SIRA

Base: ZIP original y fases 01–32, aplicando la corrección de Inicio y Pensum después de la fase 17.

## Cambios
- DialogoTematicoGui centraliza las superficies y colores de AlertDialog de Material 3 en 21 llamadas de siete archivos; conserva sus callbacks, ranuras, iconos y formas explícitas.
- Configuración del perfil desplazable, campos con radios consistentes y menú con iconografía temática. Borrar datos se distingue mediante los colores de error del tema; mantiene su confirmación.
- Tarjetas temáticas de copia JSON, importación SIRA, asignaturas sin sincronizar y elección de semestre de electivas. Los accesos a SIRA y respaldo conservan sus callbacks; se ajusta el tamaño táctil de cerrar y se elimina el límite de dos líneas de sus acciones.
- Formularios de tareas con campos de ancho completo y radios comunes.
- Se aclara que el respaldo es local (sin prometer cifrado) y que se deben revisar los datos importados. No cambia el parser, la persistencia, el selector de archivos ni el flujo de SIRA.
- Se agregan dos pruebas instrumentadas para confirmación y cancelación del componente compartido.

## Verificación y límites
- Comprobación estática de las 21 llamadas: todas incluyen los parámetros obligatorios y usan parámetros admitidos por el componente.
- SHA-256: los 46 archivos de BASELINE_PROTEGIDA.sha256 conservan su contenido.
- Sin dependencias nuevas. No se ha ejecutado Gradle/Android ni las pruebas instrumentadas; SDK Android no configurado. No se acredita fidelidad gráfica en dispositivo.
- Se conserva la presentación de los diálogos personalizados no migrados y las acciones de bienvenida; no hay una referencia específica de esta fase, por lo que se aplica el estándar temático común.

Aplicar este parche encima de la fase 32; no contiene archivos de fases anteriores que no hayan cambiado.
