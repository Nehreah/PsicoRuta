# Corrección de extracción SIRA

Instalar sobre el proyecto actualizado. Este paquete solo contiene archivos nuevos o modificados; no reemplaza el rediseño ni las reglas de idiomas y Constitución Política.

- Identidad: se reconoce `Estudiante : código -- nombre`, incluso si el orden interno del PDF ubica el encabezado después de las filas. Se conserva el orden de apellidos y nombres tal como viene en SIRA. Se mantiene la normalización de iniciales.
- Nombres: se reconstruye la columna ASIGNATURA mediante las coordenadas de los caracteres en PDFBox, agrupando las líneas de cada fila. No se modifica el orden de los periodos ni las columnas de calificación. Si no hay una correspondencia inequívoca, se conserva la lectura original.
- El analizador reconoce TM, FUN, COM y CRD del formato actual, además del formato anterior. No incorpora fragmentos de filas vecinas al nombre. Conserva las abreviaturas originales, números romanos y tildes.
- Verificación local: 54 pruebas de lógica Kotlin/JVM ejecutadas con el arnés disponible; extracción del PDF de ejemplo con PDFBox de escritorio 1.8.16: 53 filas recuperadas y 21 líneas reconstruidas. La identidad coincide. La compilación de Android y la ejecución con PDFBox-Android 2.0.27.0 quedan pendientes.
- El PDF original ni sus datos personales se incluyen en el ZIP. Las pruebas usan identidad ficticia.

Volver a importar el PDF. Los nombres de materias ya guardadas manualmente no se sobrescriben indiscriminadamente.
