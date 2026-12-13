# Fase 35 — Regresiones e integración

## Alcance y evidencia
Reconstrucción independiente del ZIP original, fases 01–34 y corrección 16/17 aplicada inmediatamente después de la 17. Los 35 ZIP de entrada pasaron la comprobación CRC. El análisis sintáctico Kotlin PSI examinó 139 archivos de app/src después de corregir (0 errores sintácticos); las 46 huellas protegidas coinciden. No es una compilación ni valida tipos de Compose.

## Defectos corregidos

| ID | Defecto | Corrección |
|---|---|---|
| R35-01 | Los estados de electivas procedían del modelo, pero los clics se resolvían por el orden de todas las electivas profesionales. Si faltaba Profesional I, el clic de ese segmento podía abrir Profesional II. | Resolver las seis posiciones mediante las mismas funciones del núcleo, con código 402197M reservado a Profesional I y nulos en posiciones ausentes. No modificar reglas académicas. |
| R35-02 | Los segmentos de profesionalización buscaban el componente «Profesionalización», inexistente en las dos plantillas de datos. | Abrir el panel ya existente de asignaturas profesionales, con el mismo criterio de inclusión del cálculo de créditos. Al elegir una asignatura se cierra el panel y se abre su detalle; no asociar un segmento de créditos acumulados a una asignatura arbitraria. |

## Comprobación estática sobre los dos perfiles de ejemplo
No se copian los datos personales ni se modifican los archivos JSON. Se reprodujo en Python la selección de posiciones y se contrastaron los componentes declarados; esto no ejecuta Kotlin.

| Archivo | Materias de línea profesional | Coincidencias del filtro anterior | Profesional I |
|---|---:|---:|---|
| estudiante.json | 15 | 0 | Presente |
| estudiante_virtual_melson.json | 15 | 0 | Presente |

## Pruebas
- Tres pruebas JUnit añadidas: Profesional I ausente, fuera de orden y coherencia del listado profesional con el cómputo académico.
- Se intentó compilar una batería independiente de Kotlin/JVM con el núcleo real, navegación, horario, agenda, idiomas y progresos. Se agotó el tiempo de ejecución antes de generar el JAR; sin resultado de ejecución. No se declara ninguna prueba dinámica como superada.
- No hay SDK Android ni Gradle instalado/cacheado; la compilación Android, JUnit real, lint e instrumentación no fueron ejecutados.
- El panel de profesionalización mantiene su presentación previa de tarjetas horizontales. No se introduce una pantalla nueva ni se cambia el diseño de los segmentos.

## Matriz de regresión de fase 02
R02/R06/R08/R09/R11: inspección de rutas y lógica; falta ejecución real. R03/R04: se revisó la selección de electivas, faltan pruebas de edición y persistencia reales. R01/R05/R07/R10/R12–R18: pendientes de ejecución en Android. Ninguno de los 18 casos manuales se acredita como superado.

## Comandos de validación en una estación Android configurada
Desde la raíz del proyecto, usando las versiones del repositorio:

```sh
./gradlew :core:academico:test :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
./gradlew :app:connectedDebugAndroidTest
```

En Windows usar `gradlew.bat` en lugar de `./gradlew`. La segunda orden requiere dispositivo o emulador. Ejecutar además R01–R18 del informe de fase 02 con perfiles sintéticos. El entorno no permite certificar fidelidad visual, rendimiento, tamaño del APK ni resolución de dependencias. No publicar como versión validada hasta completar estas comprobaciones.
