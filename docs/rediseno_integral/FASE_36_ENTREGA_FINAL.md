# PsicoRuta — Fase 36/36: entrega consolidada

## Instalación
Este ZIP es un parche acumulativo, no un proyecto autónomo ni un APK. Su base es `PsicoRuta-main (2).zip`. Extraer el proyecto original y después extraer este ZIP en la raíz interior `PsicoRuta-main/` (donde están `settings.gradle.kts`, `gradlew` y `app/`), aceptando reemplazar los archivos. No hace falta aplicar por separado las fases 01–35 ni la corrección de Inicio. También puede superponerse a una copia que ya tenga los parches, siempre que no se deseen conservar cambios locales en las mismas rutas. Hacer un respaldo o commit previo. No reinstalar archivos de fases antiguas después de este parche.

## Alcance y resultados reproducidos en esta fase
- 36 parches (35 fases y la corrección 16/17, aplicada después de la fase 17) más el ZIP original, todos con CRC válido.
- 191 entradas de parches consolidadas en 135 rutas efectivamente diferentes de la base: 116 nuevas y 19 modificadas, antes de los tres documentos de cierre.
- 46/46 archivos protegidos coinciden con SHA-256 y con el original. No se incluyen archivos intactos, ni se requieren eliminaciones.
- Analizador sintáctico Kotlin PSI en app/src: Kotlin files=139 syntax errors=0. No valida tipos, símbolos, dependencias ni ejecución de Compose.
- Fuentes Kotlin del parche: 60 de producción, 23 de pruebas unitarias y 15 de instrumentación. Son archivos, no número de casos ejecutados.
- Se mantiene la configuración original de compilación; no se entrega APK nuevo. El APK histórico del repositorio no forma parte de este parche.
- El manifiesto TSV identifica la última fase que escribió cada ruta y su hash; la lista SHA-256 verifica el contenido de la entrega (salvo la propia lista).

## Funciones incluidas (alcance de implementación, no certificación dinámica)
Inicio según la referencia corregida, barra inferior con cuatro destinos, horario por día, agenda por fecha, Pensum con tabla y requisitos, avance académico, Prácticas Intro, cuatro rutas informativas (Social, Organizacional, Educativa, Clínica y Neuropsicología), evaluación de prácticas con cuatro módulos plegados y selector permanente de cinco modalidades, Trabajo de grado, reglamento, candidato a grado, configuración y formularios SIRA. Seis temas con variantes clara y oscura, fondos vectoriales y componentes reutilizables. Contenidos informativos de prácticas provisionales, editables en `app/src/main/java/com/renea/psicologiauv/gui/ContenidoLinea*.kt`.

## Validación requerida antes de publicar
Abrir el proyecto en Android Studio y sincronizar Gradle con el JDK y SDK compatibles con las versiones del repositorio (compileSdk/targetSdk 37). El entorno de entrega no dispone de un SDK Android configurado. Desde la raíz:

```sh
./gradlew :core:academico:test :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
./gradlew :app:connectedDebugAndroidTest
```

En Windows, sustituir `./gradlew` por `gradlew.bat`. La segunda orden necesita emulador o dispositivo conectado. Si el wrapper perdió su permiso al extraer el ZIP original en Linux/macOS, ejecutar `chmod +x gradlew`.

Ejecutar los 18 casos manuales del documento `FASE_02_CONTRATOS_FUNCIONALES.md` usando datos de prueba. Comparar las referencias visuales de Inicio, Pensum, Avance, Prácticas Intro, Prácticas (plegada y desplegada), Trabajo de grado, Reglamento y Horario. Revisar los 12 temas/modos y escalas de fuente normal y ampliada. Comprobar importación SIRA, respaldo y restauración, persistencia de perfil, edición de notas, navegación de retorno, agenda y documentos adjuntos. Medir accesibilidad con TalkBack, rendimiento y tamaño del APK.

## Limitaciones y decisiones
La fase 35 corrigió la asociación de electivas y la apertura del listado de profesionalización; la batería Kotlin/JVM ampliada no concluyó. Esta fase repite verificación de empaquetado, huellas y sintaxis, no ejecuta JUnit, lint, instrumentación ni Android. Las adaptaciones por ancho y accesibilidad pueden diferir de las referencias, y la fidelidad artística no se ha verificado con capturas renderizadas. Los avisos de Inicio se derivan de tareas locales, sin push externo. No publicar como versión funcional validada hasta superar las pruebas de compilación y dispositivo.

El 100 % corresponde a las fases de implementación y empaquetado previstas, no al 100 % de las pruebas de aceptación.
