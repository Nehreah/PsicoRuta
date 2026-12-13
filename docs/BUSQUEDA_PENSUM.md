# Búsqueda de asignaturas en el pénsum

Paquete diferencial basado en PsicoRuta-requisitos-plan-desplegable.zip y compatible con PsicoRuta-correccion-nombres-asignaturas-SIRA.zip. Descomprimir en la raíz del proyecto, respetando las rutas. No requiere volver a importar SIRA.

- Lupa a la derecha del filtro, con el mismo círculo, tamaño y colores del tema.
- Diálogo con búsqueda inmediata por nombre o código completo o parcial, sin distinguir mayúsculas ni tildes. Incluye todos los semestres visibles, electivas e idiomas históricos. Los intentos en distintos semestres siguen siendo resultados distintos.
- Al seleccionar un resultado se cierra el diálogo, se abre su semestre y se resalta su fila. Los filtros del pénsum se limpian únicamente al seleccionar para asegurar que la fila sea visible; cerrar el diálogo no los modifica.
- La búsqueda utiliza la proyección de filas existente: no escribe en el perfil ni cambia cálculos académicos. Las filas históricas siguen siendo de solo lectura.

Verificación: 7 nuevas pruebas Kotlin/JVM ejecutadas contra las clases académicas de la versión anterior. Las pruebas Compose incluidas requieren Android Studio/emulador. No se ha compilado el APK completo en este entorno.
