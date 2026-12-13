# Etapa 02 — Siete correcciones de interfaz

Base: ZIP original + fase 36 acumulativa + Corrección de densidad visual. Este parche contiene únicamente los cambios respecto a esa base. No modifica preferencias persistidas, reglas académicas, recursos de datos ni dependencias.

1. Aviso inicial y bienvenida: pantallas con cabecera ilustrada mediante vectores, ondas, tarjetas, confirmación obligatoria, cuadrícula 3+2 de líneas y acción de importación. Se usa el tema institucional neutro respetando la apariencia clara/oscura, incluso durante el cambio de línea. Se mantiene «Más tarde» y se conserva el texto del aviso previo. La ilustración PDF es vectorial simplificada, no una copia rasterizada de la referencia.
2. Configuración: interruptores de modo oscuro y tema neutro directamente en el menú. Se eliminan de Datos personales. Se reutiliza LocalControlTema y su persistencia original.
3. Horario: día en primary/onPrimary, sesiones en surface/onSurface, separadores outline, metadatos más contrastados. Se conservan las acciones y el indicador Hoy.
4. Navegación: cinco destinos de igual peso en este orden: Consejería, Pensum, Inicio, Prácticas, Trabajo de grado. Consejería es una pantalla con el contenido, correo y accesos rápidos previamente disponibles en el diálogo. No cambia la navegación contextual.
5. Inicio: se retira Consejería del cuerpo, se incorporan los requisitos después de Tareas, con tarjetas compactas, seis segmentos de electivas y niveles de idioma. Se trasladan las acciones y diálogos de información, edición y registro. Pensum conserva la tabla, filtros, consejo y edición de asignaturas. En ancho reducido o fuente ampliada, las electivas pueden repartirse para no recortar texto. Las dimensiones táctiles de algunos indicadores compactos son menores que 48 dp; comprobar en dispositivo.
6. Trabajo de grado y Reglamento: todos los acordeones empiezan cerrados; se reinicia el estado al salir y reentrar en la pantalla. Se mantienen descripciones, acciones, animaciones y normativa.
7. Matriz Pensum: 13 sp en encabezados, asignaturas, créditos y notas; 12 sp en códigos. Ancho relativo de columnas 55/24/8/13; las filas crecen cuando el texto lo necesita.

## Validación
- 142 archivos Kotlin de app/src analizados mediante PSI, sin errores de sintaxis.
- 46/46 archivos protegidos con huellas SHA-256 intactas.
- 58 comprobaciones de navegación Kotlin/JVM correctas sobre el objeto de navegación real con un enumerado mínimo de destinos sin Compose.
- Pruebas JUnit e instrumentación actualizadas o añadidas; no se ejecutaron las de Android. El SDK Android no está disponible en el entorno. No se ha confirmado compilación integral, renderizado, accesibilidad táctil o fidelidad exacta en dispositivo.

## Instalación
Descomprimir en la raíz de la versión ya actualizada con la fase 36 y el parche de densidad visual. Aceptar reemplazos. No aplicar al proyecto original sin los parches base.
