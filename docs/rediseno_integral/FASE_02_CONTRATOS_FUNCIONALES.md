# PsicoRuta — Fase 02/36: inventario y contratos funcionales

Estado: inventario estático completado. No se han ejecutado pruebas Android ni se ha modificado la aplicación.

## 1. Base y alcance

Fuente: `PsicoRuta-main (2).zip`, commit indicado por el archivo ZIP `7522a245a8cc829e362106025441ffe8a1b7f74a`. Continuación de `FASE_01_AUDITORIA.md`. El objetivo de esta fase es fijar una línea base verificable antes de iniciar la implementación visual en fase 03. Los contratos describen el comportamiento que se debe conservar; los criterios de aceptación no son resultados de pruebas ejecutadas.

Se adopta como regla que el rediseño no altera las reglas académicas, datos locales, formatos de respaldo ni el identificador de la app. Si se identifica un error funcional, se documentará y corregirá de forma separada, con una prueba específica. Los valores y textos académicos oficiales no se deducen de las imágenes de referencia.

## 2. Inventario de recorridos y contratos de aceptación

Rutas de la capa Android relativas a `app/src/main/java/com/renea/psicologiauv/`. Identificadores C01–C25 para registrar regresiones durante las fases siguientes.

| ID | Recorrido / operación | Fuente | Criterio de aceptación |
|---|---|---|---|
| C01 | Primer inicio y bienvenida | `gui/MainActivity.kt`, `gui/PantallaEditar.kt`, `data/PreferenciasApp.kt` | Aviso de independencia, aceptación persistente, bienvenida y posibilidad de posponerla siguen disponibles. |
| C02 | Perfil principal | `PantallaEditar.kt`: `PantallaPerfil`, `TarjetaPerfilHero`, `ModuloAccesosRapidos` | Nombre, código, línea profesional, accesos académicos, acciones y enlaces actuales continúan disponibles. |
| C03 | Edición del perfil | `gui/ControlV.kt`: `guardarPerfil`, `cambiarLineaEstudiante` | Guardar publica el nuevo perfil confirmado; cancelar no escribe. Los cambios sobreviven a reinicio. |
| C04 | Temas | `ui/theme/TemaLinea.kt`, `Theme.kt`, `PreferenciasApp.kt` | Conservar cinco líneas y modo institucional/neutro; sistema, claro y oscuro mantienen su significado. Navegar no cambia preferencias. |
| C05 | Navegación | `MainActivity.kt`: `PantallasApp`, `PsicologiaUVApp` | Atrás vuelve al destino previo; inicio vuelve al perfil; conservar estado por destino y evitar duplicar el destino activo. |
| C06 | Horario | `PantallaEditar.kt`: `ModuloHorarioEstudiante`, `MatrizHorarioSemanal`; `data/RepositorioHorarios.kt` | Todas las sesiones reconocidas se muestran por día; horario, grupo, espacio y acceso al detalle siguen disponibles. |
| C07 | Agenda y tareas | `gui/ModuloTareas.kt`, `aplicacion/AgendaLocal.kt`, `data/RepositorioTareas.kt` | Crear, editar, eliminar, consultar tareas y adjuntos; conservar identificador, fecha, asignatura y compañero. |
| C08 | Pensum | `gui/PantallaPensum.kt`: `CuboSemestres`, `CaraCuboSemestre`, `PanelFiltrosCompacto` | Selector, filtros, materias, códigos, créditos y notas siguen accesibles; conservar el semestre al regresar. |
| C09 | Editar materia | `PantallaPensum.kt`: `DialogoEditarAsignatura`; `ControlV.editarMateria` | Conservar restricciones de edición por tipo, notas numéricas y especiales y validaciones; recalcular tras guardar. |
| C10 | Complementarios | `PantallaPensum.kt`: `BarraProgresoComplementariosPensum`, diálogos de complemento; `ControlV` | Mantener consulta, adición, edición y eliminación; no contar complementarios como créditos de carrera indiscriminadamente. |
| C11 | Electivas | `PantallaPensum.kt`: `BarrasElectivasPensum`, `DialogoElectivasCompacto`; `ProgramaM` | Dos espacios complementarios y cuatro profesionales; usar posiciones reales del modelo incluso después de importación. |
| C12 | Idiomas | `PantallaPensum.kt`: `BarrasIdiomasPensum`; `PantallaAvance.kt`: diálogos de idioma | Dos barras horizontales independientes; conservar consulta y edición; no inventar porcentaje parcial. |
| C13 | Avance académico | `gui/PantallaAvance.kt`: `calcularDatosAvance`, `TarjetaHeroeProgreso`, `PanelSemestre` | Créditos, promedio, estadísticas, semestres y áreas siguen derivándose del modelo; cambios se reflejan sin reiniciar. |
| C14 | Estado manual de semestre | `PantallaAvance.kt`, `ControlV.cambiarEstadoSemestre` | Mantener los estados manuales y retorno al cálculo automático; guardar y restaurar. |
| C15 | Prácticas Intro | `gui/PantallaPracticasIntro.kt`: `PantallaPracticasIntro`, `LineaRow` | Texto introductorio y Evaluar permanecen; botón y mensaje de cumplimiento derivan de `ProgramaM`. |
| C16 | Evaluación de prácticas | `gui/PantallaPracticas.kt`: `calcularDatosPracticas`, `IndicadorModuloPracticas`, `BannerEstado` | Conservar básicos, profesionalización, grupos de líneas, electivas, requisitos y acceso a detalles/edición. |
| C17 | Modalidades de prácticas | `PantallaPracticas.kt`: `TarjetaNivelMateria`, `BarrasLineasProfesionalesPracticas`; `ProgramaM` | Cinco modalidades evaluables, niveles I–III; cambiar modalidad consultada no cambia perfil. |
| C18 | Trabajo de grado | `gui/PantallaTrabajoGrado.kt`: `RequisitoInicial`, `HitoCompacto` | Mantener requisitos, cuatro hitos, contenido de cada etapa y consulta del reglamento. |
| C19 | Reglamento | `gui/PantallaReglamentoTrabajoGrado.kt` | Preservar secciones, contenido, expansión y Ver más; regreso a trabajo de grado. |
| C20 | Candidato a grado | `gui/PantallaGrado.kt`, `ProgramaM.cumpleRequisitosGrado` | Todos los requisitos mantienen sus resultados; ningún requisito se oculta por rediseño. |
| C21 | Importación SIRA | `gui/PantallaEditar.kt`: `TarjetaSira`, `TarjetaNoSincronizadas`, `TarjetaSemestresElectivas`; `aplicacion/FlujoSira.kt` | Lectura, revisión cuando proceda, confirmación, errores, resumen y actualización del perfil; cancelar no aplica una revisión. |
| C22 | Respaldo y restauración | `gui/PantallaEditar.kt`: `TarjetaCopiaSeguridad`; `aplicacion/DocumentosAcademicos.kt`, `data/Serializador.kt` | Exportar JSON válido, restaurarlo y conservar perfil anterior si la lectura/guardado falla. Agenda independiente del respaldo de perfil. |
| C23 | Informe PDF y enlaces | `data/ImprimirPDF.kt`, `Descargas.kt`; `PantallaEditar.kt` | Generación/guardado del informe y accesos institucionales conservan sus destinos y tratamiento de errores. |
| C24 | Restablecimiento y recuperación | `ControlV.restablecerPerfil`, `PerfilAcademico`, `SesionApp` | Mantener confirmación del restablecimiento y posibilidad de reintentar carga; nunca reemplazar silenciosamente un perfil ilegible por plantilla. |
| C25 | Actualizaciones y agradecimientos | `ui/app/ActualizacionesPlay.kt`, `MainActivity.kt`, menú de perfil | Mantener flujo de actualizaciones y acceso a agradecimientos; no añadir dependencias por razones estéticas. |

## 3. Invariantes académicos

Fuente: `core/academico/src/main/kotlin/com/renea/psicologiauv/model/ProgramaM.kt`, `Asignatura.kt`, `HorarioAcademico.kt`.

- `Asignatura.aprobo()` usa por defecto `nota > 2.9f` o `notaEspecial != null`. No sustituir por una comparación nueva en la UI. Las notas especiales no se deben convertir en números para promedios; 0 reinicia la calificación y elimina la marca especial mediante `cambiarNota`.
- `ProgramaM` sigue siendo la autoridad para promedios, avance, semestres, filtros, créditos, electivas e idiomas. La interfaz recibe resultados; no recrea las fórmulas.
- `estadosElectivasPensum()` entrega seis posiciones en orden: complementarias I–II, profesional I (402197M), profesionales II–IV. Los códigos provisionales pueden cambiar por importación.
- `requisitosInicioPracticasCompletos()` exige simultáneamente ocho requisitos, al menos 27 créditos de profesionalización, al menos cuatro de las seis electivas aprobadas y niveles completos de la modalidad seleccionada. El requisito general agrupa Clínica y Neuroclínica; el nivel de cada modalidad se evalúa por separado. El indicador general de grupo no representa porcentaje de tres niveles.
- No confundir el requisito de cuatro electivas para inicio de prácticas con `requisitoElectivas()` (al menos 12 créditos de electivas).
- Grado exige prácticas supervisadas I y II (402222M, 402224M), créditos de carrera (168), trabajo de grado I y II (402223M, 402225M), créditos complementarios (5) y ambos idiomas. Conservar métodos individuales y combinación final.
- `HorarioAcademico.gruposVigentes()` prioriza `matriculaSira` si no es nula, incluso si es vacía; en su ausencia usa materias no aprobadas con grupo del semestre calculado. `resolver()` filtra código conocido y grupo coincidente, ordena lunes a domingo, hora inicial, hora final, nombre. No filtrar sesiones por simple comparación con el semestre de la cabecera.
- En caso de datos desconocidos, distinguir información no disponible de una ausencia de sesiones o un incumplimiento confirmado.

## 4. Persistencia y compatibilidad

| Elemento | Contrato comprobado en código |
|---|---|
| Perfil | `Serializador`: `filesDir/estudiante.json`, `AtomicFile`, JSON con `ignoreUnknownKeys`. No cambiar nombre, ubicación o formato por rediseño. |
| Perfil confirmado | `PerfilAcademico`: Mutex, sincronización de complementarias, resolución de horario, escritura previa a publicación. Un error de carga genera `NoDisponible`; un error de escritura no publica el perfil nuevo. |
| Preferencias | `psicoruta_ajustes`: `aviso_uso_aceptado`, `bienvenida_pendiente`, `tema_oscuro`, `tema_neutro`. Ausencia de `tema_oscuro` significa Sistema. |
| Tareas | `psicoruta_tareas` / `tareas_v1`, JSON, `commit()` con verificación; `AgendaLocal` serializa cambios mediante Mutex. El modelo conserva `id`, `codigoAsignatura`, `nombreAsignatura`, `nombre`, `descripcion`, `fecha`, `pdfUri`, `companero`. |
| Catálogos | Assets `data/estudiante.json`, `ElectivasProfesionales.json`, `DeporteFormativo.json`, `Horarios SIRA.json`. No reemplazar por datos inventados de la referencia. |
| SIRA | `FlujoSira` conserva estados Inicial, Leyendo, Revision, Guardando, Aplicado y Error. Si no hay decisiones pendientes puede aplicar automáticamente. Si la propuesta quedó obsoleta por cambios de perfil, la rechaza. No permitir cancelar una escritura en curso. |
| Navegación | Historial guardado por nombre de enum, estado por destino mediante `SaveableStateProvider`. No renombrar destinos existentes sin migración. |

## 5. Ampliación acordada: cuatro destinos informativos

El código actual de `PantallaPracticasIntro` recibe `programa` y `onEvaluar`; `LineaRow` no recibe callback. Esta ampliación se ejecutará en fases 24–28, no en fase 02.

| Fila existente | Destino propuesto (nombre aún no implementado) | Contenido general provisional |
|---|---|---|
| Social | `LINEA_SOCIAL` | Procesos grupales, comunidad, participación, intervención psicosocial. |
| Organizacional | `LINEA_ORGANIZACIONAL` | Comportamiento laboral, selección, competencias, bienestar y cultura. |
| Educativa | `LINEA_EDUCATIVA` | Aprendizaje, inclusión, orientación y acompañamiento educativo. |
| Clínica o Neuropsicología | `LINEA_CLINICA_NEURO` | Dos secciones diferenciadas: salud mental y funcionamiento cognitivo. |

Contratos nuevos N01–N06:

- N01: las cuatro filas son controles accesibles de navegación; cada una abre exclusivamente su destino.
- N02: Atrás retorna a Prácticas Intro y conserva su contexto; Inicio retorna al perfil.
- N03: abrir o cerrar cualquier pantalla no guarda cambios de perfil, línea, tema ni preferencias.
- N04: acceso con requisitos cumplidos o incumplidos. Evaluar sigue abriendo `PRACTICAS`, no una pantalla de información.
- N05: plantilla común con contenidos independientes y editables; descripción, campos, competencias, actividades orientativas, contextos y formación. Señalar carácter general, no oficial; no inventar convenios ni requisitos de la Universidad.
- N06: los cuatro destinos son informativos; no reemplazan las cinco modalidades de evaluación. Mismo sistema de diseño que el resto de la app y tema activo.

## 6. Matriz de regresión para implementación

Todos los casos siguientes están pendientes de ejecución. Usar perfiles sintéticos o copias de prueba, no datos personales reales. Registrar fase, caso, dispositivo/configuración, resultado, evidencia y defecto.

| Caso | Preparación y acción | Resultado esperado | Contratos |
|---|---|---|---|
| R01 | Instalación limpia, aceptar aviso, posponer bienvenida, reiniciar | Estado persistente y acceso al perfil | C01–C03 |
| R02 | Abrir Pensum, seleccionar semestre 9, abrir consejo de trabajo de grado, reglamento, Atrás dos veces | Retorno al mismo semestre | C05,C08,C18,C19 |
| R03 | Editar una nota aprobada, una reprobada, una especial y reiniciarla a 0; volver a Avance | Coincidencia con `ProgramaM` sin datos obsoletos | C09,C13,C16,C20 |
| R04 | Editar electiva con código real, complemento e idioma; reabrir | Posiciones, estados, créditos y datos correctos | C10–C12 |
| R05 | Cambiar estado manual de semestre y restaurar automático | Estado correcto tras reinicio | C14 |
| R06 | Matrícula con múltiples sesiones en un día, sábado/domingo, espacios ausentes y grupos distintos | Todas y solo las sesiones reconocidas, orden correcto y detalle accesible | C06 |
| R07 | Horario vacío, catálogo no disponible y perfil con carrera completada | Estados adecuados, sin sesiones inventadas | C06 |
| R08 | Crear tarea, editar fecha/descripción, abrir adjunto válido, eliminar, reiniciar | Persistencia y vínculo correctos | C07 |
| R09 | Abrir Prácticas con perfil incompleto; desplegar/cerrar cuatro módulos; elegir modalidades | Indicadores reales; último módulo siempre abierto, texto al final; perfil inalterado | C15–C17 |
| R10 | Perfil de prueba que cumple todos los requisitos; retirar uno de cada tipo | El estado general cambia conforme al modelo | C16,C17,C20 |
| R11 | Abrir las cuatro pantallas nuevas con perfil no elegible, volver y pulsar Evaluar | Cuatro destinos correctos, retorno contextual, acceso a evaluación | N01–N06 |
| R12 | Repetir R11 en seis identidades y claro/oscuro; comparar perfil/preferencias antes y después | Tema conservado y datos idénticos | C04,N03,N06 |
| R13 | Importar PDF válido sin revisión; otro con decisiones; cancelar y probar PDF ilegible | Actualización solo cuando se aplica; errores recuperables | C21 |
| R14 | Exportar JSON, modificar perfil, restaurar copia; probar archivo corrupto | Recupera copia válida; fallo conserva perfil confirmado; tareas no se borran | C22,C24 |
| R15 | Exportar PDF, abrir enlaces, probar error de escritura | Acciones y manejo de errores conservados | C23 |
| R16 | Rotar, recrear actividad y regresar en rutas secundarias | Estado guardable sin duplicación de destinos | C05,N02 |
| R17 | Probar fuente grande, TalkBack y anchuras 320/360/412/600 dp | Sin recorte de acciones; objetivos táctiles suficientes; estados no dependen solo del color | C04–C20,N01–N06 |
| R18 | Probar actualización, bienvenida ya aceptada y menú de agradecimientos | Flujos originales conservados | C01,C25 |

## 7. Pruebas existentes que se deben preservar

- `NavegacionAcademicaTest`: recorrido de consejo de noveno semestre → trabajo de grado → reglamento → retorno al mismo semestre.
- `ImportacionInstrumentedTest`: prueba instrumental de importación.
- `TemaLineaTest`: resolución de líneas y valores de alto contraste del tema neutro.
- `PerfilAcademicoTest`: fallo de escritura conserva perfil confirmado; cambios simultáneos se aplican al perfil más reciente.
- `RepositorioHorariosTest`, `ProgramaMTest`, `ProgramaMElectivasTest`, `AsignaturaTest`, `SerializacionModeloTest`, `AssetsJsonTest`, `AsignaturasExtracurricularesTest`, `ReglaEspanolTest`, `ReglaDeporteFormativoTest`, `ResolverElectivasProfesionalesTest` y `SemestreSiraTest`.
- Núcleo: `ImportacionSiraTest`, `EdicionMateriaTest`.

Comandos para estación Android configurada con las versiones declaradas por el repositorio:

```sh
./gradlew :core:academico:test :app:testDebugUnitTest :app:assembleDebug
./gradlew :app:connectedDebugAndroidTest
```

No se han ejecutado en esta fase. La segunda orden requiere un dispositivo/emulador conectado.

## 8. Control de cambios y cierre

Se incluye `BASELINE_PROTEGIDA.sha256` con huellas SHA-256 de los archivos del núcleo académico, capa de aplicación, datos, assets académicos y configuración de construcción seleccionada, obtenidas del ZIP original. Desde la raíz del proyecto, ejecutar `sha256sum -c docs/rediseno_integral/BASELINE_PROTEGIDA.sha256` en un entorno con GNU coreutils (en macOS, `shasum -a 256 -c docs/rediseno_integral/BASELINE_PROTEGIDA.sha256`). Esta comprobación detecta modificaciones en los archivos originales listados, pero no detecta archivos nuevos ni acredita equivalencia funcional. Una diferencia legítima deberá justificarse y revisarse; no actualizar la huella original para ocultarla.

Entregable de fase 02: este informe y el manifiesto, ambos nuevos. No se incluyen ni modifican archivos Kotlin, assets, Gradle ni documentos de fase 01. Se ha elegido una matriz de pruebas manuales y automatizables, no pruebas instrumentales prematuras antes del rediseño. Siguiente fase: 03, tokens de dimensiones, radios, bordes y espaciados, a integrar con `EstiloGui.kt` sin duplicar sistemas visuales.
