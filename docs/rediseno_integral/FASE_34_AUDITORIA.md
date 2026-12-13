# Fase 34 — Auditoría visual, accesibilidad y rendimiento

## Base y alcance
Se reconstruyó el ZIP original y se aplicaron los parches 01–33 en orden, incluida la corrección de las fases 16/17 después de la fase 17. Se verificaron las 46 entradas de BASELINE_PROTEGIDA.sha256. El analizador PSI de Kotlin inspeccionó 137 archivos `.kt` en app/src antes de los cambios; no detectó errores sintácticos. Esto no equivale a resolución de símbolos ni compilación de Compose.

## Hallazgos y correcciones

| ID | Hallazgo | Decisión |
|---|---|---|
| A34-01 | Diez destinos interactivos de semestre en una fila de 290 dp implican anchos menores de 48 dp, además de altura mínima de 40 dp. | 48 dp de altura; 10 columnas desde 516 dp, 5 desde 256 dp, 2 o 1 en anchos menores o escala ampliada. Se mantienen los diez destinos y sus acciones. |
| A34-02 | Seis electivas en 280 dp con separación de 6 dp dejan menos de 48 dp por control. | Seis desde 318 dp, tres desde 156 dp, dos o una si es necesario; mismas etiquetas y códigos. |
| A34-03 | Filas táctiles del pensum muy compactas, sin altura mínima al ampliar texto. | Altura mínima de 48 dp para escala mayor de 1.2. En escala normal se conserva densidad solicitada; no se declara cumplimiento universal de objetivo táctil. |
| A34-04 | No existen capturas de ejecución ni mediciones de rendimiento. | Pendiente de Android; no afirmar equivalencia pixel a pixel, tiempos de renderizado o tamaño final. |
| A34-05 | Gradle usa compileSdk/targetSdk 37 y versiones explícitas del catálogo, preexistentes. | No modificar sin prueba de resolución/SDK; pendiente de fase 35. |

## Contraste estático de paletas
Cálculo WCAG de luminancia relativa sRGB para pares opacos declarados en los seis archivos de paleta; umbral 4.5:1 para texto normal. No incluye transparencias, mezclas de superficie, degradados, tipografía, foco ni render final.

| Tema | Variante | Pares | Mínimo | Debajo de 4.5 |
|---|---|---:|---:|---:|
| Clinica | Oscuro | 11 | 6.09:1 | 0 |
| Clinica | Claro | 11 | 5.06:1 | 0 |
| Educativa | Oscuro | 11 | 6.09:1 | 0 |
| Educativa | Claro | 11 | 5.06:1 | 0 |
| Institucional | Oscuro | 11 | 6.09:1 | 0 |
| Institucional | Claro | 10 | 5.06:1 | 0 |
| Neuroclinica | Oscuro | 11 | 6.09:1 | 0 |
| Neuroclinica | Claro | 11 | 5.06:1 | 0 |
| Organizacional | Oscuro | 11 | 6.09:1 | 0 |
| Organizacional | Claro | 11 | 5.06:1 | 0 |
| Social | Oscuro | 11 | 6.09:1 | 0 |
| Social | Claro | 11 | 5.06:1 | 0 |

Total: 131 pares resolubles. 0 por debajo del umbral.

## Revisión visual de código (no de capturas renderizadas)
- Inicio: barra de cuatro destinos, resumen, horario y agenda agrupados, configuración y avisos.
- Pensum: tabla de cuatro columnas, módulos de requisitos e idiomas independientes.
- Avance: anillo, estadísticas y diez destinos, ahora adaptables.
- Prácticas: cuatro rutas informativas independientes; cuatro módulos de evaluación y selector permanente con cinco modalidades y tres niveles.
- Trabajo de grado: ruta de cuatro hitos, seis secciones del reglamento y cinco requisitos de candidatura.
- Temas: seis paletas, ondas Canvas con drawWithCache, iconografía vectorial y superficies compartidas. No hay dependencias nuevas en esta fase.

## Pendientes de fase 35/36
1. Resolver dependencias y compilar `:app:assembleDebug`, `:app:testDebugUnitTest` y `:core:academico:test` (verificar nombres de tareas en Gradle). Ejecutar lint e instrumentación en dispositivo.
2. Comparar capturas de todas las referencias en los seis temas y modos claro/oscuro, a escala normal y aumentada; verificar barras, desplazamiento, insets, teclado y retorno.
3. Medir accesibilidad real con TalkBack y objetivos táctiles; revisar filas compactas y anchos extremos. No certificar WCAG con esta auditoría estática.
4. Medir rendimiento de arranque, desplazamiento y tamaño del APK; comprobar importación SIRA y copias de seguridad con datos de prueba.

Entorno: JDK y Kotlin disponibles; sin SDK Android configurado ni caché Gradle. Pruebas JUnit/instrumentación y compilación Android pendientes. Se preserva la configuración Gradle original. La decisión de dividir los semestres en filas para garantizar objetivos táctiles cambia la distribución de la referencia en móviles estrechos, no los datos ni acciones.
