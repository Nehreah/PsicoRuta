# PsicoRuta — Fase 01/36: auditoría de la base visual

Estado: inspección estática completada; validación ejecutable pendiente.

## 1. Línea base y alcance

- Archivo fuente: `PsicoRuta-main (2).zip`, verificado con `unzip -tq` sin errores.
- SHA-256: `76f79a8c38d5b557f69c029dc7229880af80865b09494b07f774f4b3413551e1`.
- Módulos Gradle: `:app`, `:core:academico`; 37 archivos Kotlin en `app/src/main/java`.
- Namespace y application ID: `com.renea.psicologiauv`. Versión BenTen (10), minSdk 24, compileSdk/targetSdk 37, AGP 9.3.1, Kotlin 2.2.10 (catálogo), Gradle wrapper 9.5.0. Se registran las versiones declaradas, no su compatibilidad ejecutada.
- Referencias del usuario: ocho imágenes de horario, reglamento, trabajo de grado, prácticas desplegadas/plegadas, introducción, avance y pensum. El morado es exclusivo del tema Organizacional. Se mantiene el resto de temas, y se incorporarán cuatro destinos informativos desde Prácticas Intro.
- Esta fase no modifica Kotlin, recursos, dependencias, preferencias ni datos. El ZIP contiene exclusivamente este informe nuevo.

## 2. Inventario de arquitectura visual

Rutas Kotlin de la aplicación relativas a `app/src/main/java/com/renea/psicologiauv/`.

| Archivo | Responsabilidad comprobada | Acción prevista |
|---|---|---|
| `ui/theme/TemaLinea.kt` | `TemaLineaConfig`, `obtenerTemaLinea`, ilustración Canvas por línea | Ampliar tokens semánticos; conservar resolución y recursos de cada línea |
| `ui/theme/Theme.kt` | `LocalTemaLinea`, `LocalControlTema`, esquemas claro/oscuro, ajuste de contraste | Mantener proveedores, mejorar superficies, contraste y variantes |
| `ui/theme/Color.kt` | Constantes de color, aprobado/no aprobado | Auditar usos directos y separar color semántico de acento |
| `ui/theme/Type.kt` | Solo personaliza `bodyLarge` (13 sp, 19 sp de interlínea) | Definir jerarquía completa; migrar estilos locales con cuidado |
| `gui/EstiloGui.kt` | Tokens de tamaño, radios, elevaciones, `IconoGui`, `EncabezadoGui`, `TarjetaGui` | Extender lo existente antes de extraer componentes; evitar dos sistemas paralelos |
| `gui/DecoracionGui.kt` | `ondasGui`, `ondasPensum`; dos curvas de color plano y baja opacidad | Fondo vectorial con degradado y capas, distinguir encabezado y fondo global |
| `gui/IconosAcademicosGui.kt` | Catálogo de iconos | Mantener identificadores; unificar tamaño óptico y estilo |
| `gui/MainActivity.kt` | `PantallasApp`, `PsicologiaUVApp`, historial guardable, estado por destino, fondo global | Adaptar navegación sin perder BackHandler ni restauración de pantalla |
| `ui/common/Zoomable.kt`, `Estado.kt` | Utilidades comunes | Verificar usos antes de modificar; no confundir rediseño con lógica de estado |

### Temas existentes (valores base, no paletas finales)

| Línea | Primario | Fondo claro | Fondo oscuro |
|---|---|---|---|
| Clínica | #D4465B | #FDF1F3 | #221217 |
| Organizacional | #7A4FA3 | #F6F0FA | #1B1226 |
| Social | #41835A | #EFF7F1 | #111E15 |
| Neuroclínica | #2F76B9 | #EEF5FC | #0F1B2C |
| Educativa | #D88523 | #FDF8EE | #261C0F |
| Sin línea / institucional | #111114 | #FFFFFF | #0F0F12 |

Conservar las seis identidades y el modo claro/oscuro. No inferir que los valores exactos de una captura son los colores fuente. Mantener las ilustraciones vectoriales originales disponibles; decidir su presencia discreta al validar el fondo contra las referencias. El modo neutro cuenta con pruebas que verifican valores exactos de color.

## 3. Inventario de pantallas y diferencias

| Pantalla / destino | Evidencia de código | Cambio requerido |
|---|---|---|
| Perfil (`USUARIO`) | `PantallaEditar.kt`, `PantallaPerfil`, accesos, perfil hero, selector, SIRA, respaldo | Unificar tarjetas y navegación; conservar acciones |
| Horario (dentro del perfil) | `ModuloHorarioEstudiante` y `MatrizHorarioSemanal`; matriz horizontal, orden por inicio/fin/nombre, diálogo de clase | Grupos verticales por día; columna de día ocupa todas sus sesiones; sin scroll horizontal obligatorio; conservar diálogo, tareas, importación, contador y caso de carrera completada |
| Agenda | `ModuloTareas.kt`, diálogo de tarea | Refinar presentación, conservar operaciones y vínculo con asignatura |
| Pensum (`PENSUM`) | `PantallaPensum.kt`: selector, `CaraCuboSemestre`, `MateriaCompacta`, filtros, diálogos, tres módulos de requisitos | Tabla compacta con columnas estables; conservar filtros, edición y requisitos |
| Idiomas (dentro del pensum) | `BarrasIdiomasPensum`: dos columnas y barras binarias de aprobado/no aprobado | Conservar disposición horizontal; distinguir estados conocidos sin inventar porcentajes. Mantener interacción e información |
| Avance (`AVANCE`) | `PantallaAvance.kt`: `TarjetaHeroeProgreso`, `AnilloProgreso`, `TarjetaEstadisticasAcademicas`, `PanelSemestre`, `EstadisticaMini` | Reorganizar jerarquía, dimensiones y progreso por área. Conservar edición de estado semestral y cálculo de datos |
| Prácticas Intro (`PRACTICAS_INTRO`) | `PantallaPracticasIntro.kt`: cuatro llamadas a `LineaRow`, sin callback de fila; `onEvaluar` sí existe | Filas con borde, icono, flecha, destino accesible; cuatro pantallas nuevas; conservar Evaluar |
| Prácticas evaluación (`PRACTICAS`) | `PantallaPracticas.kt`: módulos ya usan expansión y estados; `DatosPracticas`, `IndicadorModuloPracticas`, `BannerEstado` | Refinar sin reimplementar lógica; cuatro módulos cerrados inicialmente; líneas de prácticas siempre visibles; instrucción al final |
| Trabajo de grado (`TRABAJO_GRADO`) | `PantallaTrabajoGrado.kt`: `HitoCompacto`, `SeccionTrabajoGrado`, `RequisitoInicial`, estados guardables | Perfeccionar línea temporal, tarjeta de requisito y acceso al reglamento; conservar elección de director y detalles |
| Reglamento (`REGLAMENTO_TRABAJO_GRADO`) | `PantallaReglamentoTrabajoGrado.kt`, reutiliza secciones; estado `verMas` guardable | Acordeones, encabezados, jerarquía de texto y Ver más; no alterar contenido reglamentario |
| Candidato a grado (`GRADO`) | `PantallaGrado.kt` | Unificar estados y requisitos visuales |
| Configuración, bienvenida, importación, edición, respaldo | Integrados en perfil y diálogos; no son necesariamente destinos independientes | Adaptar componentes sin inventar rutas ni quitar funciones |

## 4. Hallazgos y riesgos

| ID | Prioridad | Hallazgo verificable | Criterio de cierre |
|---|---|---|---|
| V01 | Alta | El fondo global y los encabezados comparten ondas simples; el fondo global suma una ilustración de línea (`MainActivity.kt`, `EstiloGui.kt`) | Capas decorativas coherentes, sin competir con texto ni repetirse innecesariamente |
| V02 | Alta | Tipografía parcial y múltiples tamaños locales | Roles tipográficos definidos; tablas y tarjetas conservan lectura con fuente ampliada |
| V03 | Alta | El horario usa `horizontalScroll` en `MatrizHorarioSemanal` | Todos los días/sesiones accesibles verticalmente, orden y acciones originales intactos |
| V04 | Alta | `LineaRow` no dispone de `onClick`; `PantallasApp` solo tiene ocho destinos actuales | Cuatro destinos informativos navegables y retorno a Intro sin modificar tema/perfil |
| V05 | Alta | En prácticas, `BarrasLineasProfesionalesPracticas` calcula `cursada` con presencia de una clave en `avanceLineas`; la barra indica criterio binario, no porcentaje | Mantener semántica del criterio de al menos una asignatura aprobada por grupo; Organizacional y Clínica pueden cumplir aunque sus tres niveles no estén completos. Los niveles se muestran separadamente |
| V06 | Media | Idiomas usa `materia?.aprobo()` para rellenar la barra; no expresa explícitamente en curso | Representar estados académicos disponibles; no asignar avance arbitrario |
| V07 | Alta | `remember(programa, ...)` en prácticas y `remember(programa)` en avance cachean datos derivados | Verificar actualización tras edición/importación y evitar datos obsoletos; no afirmar que existe fallo sin prueba |
| V08 | Media | Botón global de inicio usa 30 dp y reinicia historial; BackHandler retira el último destino | Mantener inicio y retorno contextual; ampliar objetivos táctiles sin inflar visualmente iconos |
| V09 | Media | El contador de horario usa `horario.size`; referencia indica 8 pero muestra 6 sesiones | No fijar número de sesiones ni excluir días; calcular desde el conjunto realmente mostrado |
| V10 | Media | `PantallaEditar.kt` (3319 líneas), `PantallaPensum.kt` (2109) y `PantallaPracticas.kt` (1844) contienen numerosos componentes internos | Extraer de forma incremental solo lo compartido, sin refactorizaciones masivas |

## 5. Contrato académico y de navegación

- `core/academico/src/main/kotlin/com/renea/psicologiauv/model/ProgramaM.kt` es la fuente de reglas. No sustituir sus cálculos por números de referencia.
- `requisitosInicioPracticasCompletos` combina ocho requisitos (cuatro básicos y cuatro grupos de líneas), al menos 27 créditos de profesionalización, al menos cuatro electivas y niveles I–III aprobados de la modalidad seleccionada.
- Clínica y Neuroclínica se agrupan en el requisito general de líneas; son independientes para los niveles de la modalidad de prácticas. No confundir las cuatro pantallas informativas con las cinco modalidades evaluables.
- `AsignaturaHorario` conserva código, nombre, grupo, día, horas originales, inicio, fin y espacio. No perder información de la sesión al rediseñar.
- `ProgramaM.datosIdiomas`, `avanceCarrera`, `avanceAreas` y `creditosQueSirvenParaCarrera` deberán seguir alimentando la UI según corresponda.
- Conservar `ControlV`, servicios de `aplicacion/`, repositorios, preferencias, importación SIRA, serialización, tareas, edición y respaldo. La revisión de contratos detallada será fase 02.
- Navegación: mantener historial `rememberSaveable` y `SaveableStateProvider`; añadir cuatro destinos sin renombrar los existentes. Atrás vuelve a Prácticas Intro, inicio lleva al perfil. La consulta informativa no selecciona una línea del perfil ni cambia tema. Acceso aun si no cumple requisitos.

## 6. Cuatro pantallas informativas nuevas (fases 24–28)

Una plantilla Compose compartida, cuatro destinos y contenido independiente, provisional y general, sin afirmar que describe el currículo oficial. Secciones: qué es, campos de aplicación, competencias, actividades orientativas de práctica, contextos y formación. La cuarta pantalla incluye dos secciones diferenciadas para clínica y neuropsicología. Usar el tema activo y las mismas tarjetas, tipografía, ondas y acordeones. No crear recursos pesados ni dependencias nuevas. El contenido debe poder editarse sin modificar navegación ni reglas académicas. Los nombres de rutas y archivos nuevos se fijarán al implementarlos.

## 7. Validación y pruebas

Pruebas existentes identificadas: `NavegacionAcademicaTest` (pensum → trabajo de grado → reglamento → retorno), `ImportacionInstrumentedTest`, `TemaLineaTest`, `ProgramaMTest`, `RepositorioHorariosTest`, `PerfilAcademicoTest`, `ProgramaMElectivasTest`, `EdicionMateriaTest`, entre otras. Conservarlas; añadir casos de nuevos destinos, tema inalterado, horarios agrupados, expansión inicial y actualización tras cambios.

Comandos de verificación propuestos en una estación con JDK compatible y SDK 37:

```sh
./gradlew :core:academico:test :app:testDebugUnitTest :app:assembleDebug
./gradlew :app:connectedDebugAndroidTest
```

Confirmar tareas disponibles con Gradle si la configuración cambia. Probar seis temas × dos variantes, anchuras de 320/360/411/600 dp, escalas de fuente 1.0/1.3/2.0, navegación gestual y por botones, contraste objetivo WCAG AA, objetivos táctiles de 48 dp, nombres largos, datos vacíos y horarios con varias sesiones. Capturar pantallas reales y compararlas con referencias en tamaños equivalentes; verificar funcionalidad, no solo apariencia. No usar las capturas como fondos ni introducir números académicos ficticios en producción.

**Limitación:** no se detectaron SDK Android, caché Gradle ni emulador configurados en el entorno de revisión. No se ejecutaron compilación, pruebas, APK ni comparaciones de capturas reales. La inspección fue estática; no equivale a certificación funcional. Se verificó la integridad del ZIP original.

## 8. Salida de fase y siguiente paso

Fase 01 completada en alcance estático: inventario, diferencias, riesgos y base de aceptación. Fase 02: inventario funcional y contratos de no regresión por pantalla, con escenarios de prueba antes de tocar estilos. Las fases 03–36 siguen el plan aprobado, incorporando los cuatro destinos informativos de Prácticas Intro. No hay cambios de código en esta fase. No es necesario reemplazar el proyecto completo; descomprimir este ZIP en la raíz agrega únicamente el informe bajo `docs/rediseno_integral/`.
