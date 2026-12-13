# Actualización acumulada: fusión visual, SIRA, idiomas y Constitución Política

## Instalación
Extraer en la raíz del proyecto y aceptar reemplazos. Hacer un commit o copia previa. No volver a aplicar los cuatro paquetes anteriores: este ZIP contiene sus rutas con la versión más reciente. No es un proyecto completo ni un APK.

## Contenido acumulado
- Fusión del rediseño visual con SIRA e inglés, incluida la pantalla de Consejería.
- Idiomas excluidos de electivas complementarias; créditos por período; historial visual de idiomas por semestre sin duplicar registros de cálculo.
- Idiomas en la misma tabla que el resto de las asignaturas: sin encabezado especial ni etiqueta Historial SIRA, con las mismas columnas, tipografía, separadores y presentación de notas. Las tentativas históricas siguen siendo de solo lectura para no editar por error otro período.
- Catálogo editable `app/src/main/assets/data/Asignaturas de constitución política.json`, con el código existente `403063M`. Agregar objetos con las claves `nombre` y `codigo` para equivalencias confirmadas. El código base permanece reconocido aun si el catálogo no se puede leer.
- Los códigos del catálogo se sincronizan con una única plaza de Constitución Política (Obligatoria de ley); si hay varias equivalencias, se prioriza la aprobada y después el período más reciente. Una coincidencia solo por título se conserva como extracurricular, sin ocupar electivas complementarias ni validar la obligación de ley. La búsqueda ignora tildes, mayúsculas y diferencias de espacios.
- La importación recupera las plazas de electivas previamente ocupadas por Constitución Política. Se bloquea también su asignación manual por nombre o código base. Los códigos nuevos del JSON se reservan durante la importación.

## Validación
53 pruebas de lógica Kotlin/JVM con adaptadores mínimos de JUnit, Log y serialización, ejecutadas sobre el código académico. La prueba instrumentada de la tabla se actualizó para comprobar que el encabezado y la etiqueta especiales ya no existan; no se ejecutó porque no hay SDK Android. No se verificó la compilación integral del APK, ni un tabulado real de SIRA, ni cambios locales posteriores a los ZIP recibidos. Volver a importar el tabulado para reconstruir los historiales y recuperar electivas mal asignadas.
