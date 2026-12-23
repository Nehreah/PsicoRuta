# PsicoRuta UV — Arquitectura actual

La aplicación conserva la interfaz clásica de Perfil, Pensum, Avance, Prácticas y Trabajo de grado. El cambio principal está en quién ejecuta las operaciones: las pantallas muestran el estado confirmado y delegan la lectura, las reglas y el guardado. Historia, sus subpantallas, visores e imágenes fueron retirados. Agradecimientos y los cuatro hitos de Trabajo de grado se conservan.

## Módulos y responsabilidades

```mermaid
flowchart LR
    GUI["Interfaz clásica · gui/"] --> APP["Sesión y operaciones · aplicacion/"]
    APP --> CORE["Núcleo académico · :core:academico"]
    DATA["Adaptadores Android · data/"] -. "implementan contratos de perfil y agenda" .-> APP
    DATA --> CORE
```

| Área | Responsabilidad |
| --- | --- |
| [`:core:academico`](../core/academico/) | Módulo Kotlin/JVM. Contiene `Estudiante`, `Asignatura`, `ProgramaM`, las reglas de matrícula y horario, el análisis del texto de SIRA y las propuestas de importación. Se puede compilar y probar sin Android. |
| [`aplicacion/`](../app/src/main/java/com/renea/psicologiauv/aplicacion/) | `SesionApp` compone las dependencias y expone `PerfilAcademico`, `AgendaLocal`, `FlujoSira` y `DocumentosAcademicos`. Aquí se coordinan la lectura, validación, persistencia y publicación del estado. |
| [`data/`](../app/src/main/java/com/renea/psicologiauv/data/) | Adaptadores de almacenamiento, preferencias y catálogos de Android; extracción de texto con PDFBox; generación de informes y escritura en Descargas. `DocumentosAcademicos` usa estos adaptadores para orquestar los flujos de archivos. |
| [`gui/`](../app/src/main/java/com/renea/psicologiauv/gui/) y [`ui/`](../app/src/main/java/com/renea/psicologiauv/ui/) | `MainActivity` contiene la navegación clásica; `ControlV` adapta el estado y las acciones de la sesión a las pantallas. `ui/` conserva los temas, componentes compartidos y el adaptador de actualizaciones flexibles de Play. |

### Principios SOLID aplicados

- **Responsabilidad única:** reglas académicas, estado de aplicación, almacenamiento e interfaz se mantienen separados. Por ejemplo, `ImportadorNotas` extrae texto del PDF y `AnalizadorNotas` interpreta ese texto.
- **Abierto/cerrado:** las reglas y catálogos pueden evolucionar en el núcleo sin incorporar cálculos al composable ni cambiar el formato de la pantalla.
- **Sustitución:** los dobles de almacenamiento usados en pruebas respetan el mismo contrato que los adaptadores locales. En el perfil, `null` representa un archivo ausente; un archivo ilegible se comunica como error.
- **Segregación:** `AlmacenPerfil` y `AlmacenTareas` cubren operaciones distintas. Los documentos y las preferencias tienen sus propios responsables.
- **Inversión de dependencias:** `PerfilAcademico` y `AgendaLocal` reciben sus contratos, y `SesionApp.Factory` conecta las implementaciones de Android. El módulo académico queda libre de dependencias de Android y Compose.

## Recorridos de la interfaz

| Desde | Qué se encuentra |
| --- | --- |
| **Perfil** | Identidad, línea profesional y tema; accesos a Pensum, Prácticas y Trabajo de grado; el indicador de progreso abre Avance. También aparecen Horario, Tareas y Consejería. |
| **Menú flotante de Perfil** | Importar datos, Copia de seguridad, Generar reporte, Borrar datos y Agradecimientos. |
| **Pensum** | Selector y filtros de semestre, materias y requisitos. El consejo de octavo abre Prácticas y el de noveno abre Trabajo de grado. |
| **Prácticas y Trabajo de grado** | Prácticas lleva a la evaluación de requisitos; Trabajo de grado muestra el requisito inicial, la orientación sobre dirección, los cuatro hitos y el Reglamento. |

El botón de casa vuelve a Perfil; Atrás usa el historial de pantallas. Pensum conserva el semestre y los filtros al regresar. La interfaz mantiene el fondo por línea profesional, el modo claro u oscuro (también el del sistema) y la opción de paleta fija **Neutro** (id histórico `institucional`).

## Datos y operaciones

### Perfil, agenda y compatibilidad

| Datos | Ubicación o formato |
| --- | --- |
| Perfil activo | `filesDir/estudiante.json`. `Serializador` usa `AtomicFile` y acepta campos JSON desconocidos. Conserva campos históricos como `horario`, `grupo`, `semestresManuales` y `notaEspecial`. |
| Respaldo manual | `estudiante_<código>.json` en Descargas. Incluye el perfil y sus asignaturas; excluye las tareas, adjuntos y preferencias. La restauración valida el archivo y pide confirmar el reemplazo. |
| Tareas | Preferencias `psicoruta_tareas`, clave `tareas_v1`. Cada tarea conserva su identificador y, al adjuntar un PDF, la URI con permiso persistente que concede el proveedor. |
| Preferencias de interfaz | `psicoruta_ajustes`: `aviso_uso_aceptado`, `bienvenida_pendiente`, `tema_oscuro` y `tema_neutro`. |

El perfil y la agenda serializan sus escrituras con un `Mutex` y publican los cambios por `StateFlow` después de guardar. Si falla la escritura, la pantalla sigue mostrando el estado confirmado. Borrar datos desde el menú restablece el perfil académico a su plantilla: las tareas, preferencias y archivos de Descargas se administran por separado.

### SIRA y horario

1. **Importar datos** abre el selector nativo. La aplicación extrae el texto del PDF en el dispositivo y prepara una propuesta con las calificaciones, créditos, grupos y periodos reconocidos.
2. Si quedan decisiones pendientes, las asignaturas sin coincidencia se pueden vincular a un cupo de electiva complementaria o guardar como extracurriculares, y las electivas sin periodo reconocido se pueden ubicar en un semestre. Cancelar la revisión no escribe el perfil.
3. La propuesta y las decisiones se aplican en una sola operación de guardado. Si no hay decisiones pendientes, se aplica directamente; si cambia el perfil durante la revisión, se pide seleccionar el PDF de nuevo.

El semestre académico y el horario son cálculos distintos. El horario usa las matrículas sin nota y con grupo del último periodo reconocido del tabulado, sin filas de cancelación vigentes. Si ese dato no se puede determinar o el respaldo es anterior, recurre al semestre en curso y a los grupos del perfil. Las sesiones se cruzan por código y grupo con el catálogo local [`Horarios SIRA.json`](../app/src/main/assets/data/Horarios%20SIRA.json).

### Descargas y Google Play

En Android 10 o posterior, `Descargas` publica el archivo mediante `MediaStore` al terminar la escritura. En Android 7–9 usa el permiso de almacenamiento y la escritura atómica; `FileProvider` permite abrir el PDF con un visor externo. La actualización flexible se gestiona aparte, mediante `ActualizacionesPlay` y `MainActivity`; véase la [guía de publicación](../PUBLICAR_EN_PLAY.md).

## Validación y límites conocidos

- `:core:academico`, `:core:diseno` y `:app` compilan con `assembleDebug`; las 409 pruebas unitarias (75 del núcleo académico, 2 de diseño y 332 de la app) finalizan correctamente. La APK de [descarga directa](PsicoRuta.apk) está firmada con la clave local de pruebas.
- En un emulador con Android 14 se instaló la actualización sobre la versión anterior y se conservaron el perfil, la nota, la tarea y las preferencias. La actualización flexible de Google Play solo se puede comprobar desde una pista de prueba de Play.
- La firma de publicación requiere el almacén de claves descrito en [`keystore.properties.example`](../keystore.properties.example); no se incluye una clave de release en el repositorio. Consulta la [guía de publicación](../PUBLICAR_EN_PLAY.md).
- Queda pendiente completar la importación SIRA a través del selector nativo en un dispositivo estable, validar Android 7–9 y revisar accesibilidad con TalkBack y fuente al 200 %. El recorrido de navegación clásico está cubierto por la prueba instrumentada [`NavegacionAcademicaTest`](../app/src/androidTest/java/com/renea/psicologiauv/NavegacionAcademicaTest.kt).

## Documentos históricos

- [Plan original de arquitectura y rediseño](PLAN_IMPLEMENTACION_PSICORUTA.md). La propuesta de pestañas Inicio/Pensum/Avance/Más es histórica; la sección de implementación registra la decisión de conservar la interfaz clásica.
- [Tema por línea profesional](REDISENO_VISUAL.md) y [normalización visual](REDISENO_VISUAL_FASE_2.md).
- Manuales y diagramas históricos de [Trabajo de grado](cambios_trabajo_grado/MANUAL_DE_CAMBIOS.md), [Horario](cambios_horario/MANUAL_DE_CAMBIOS.md), [Semestres SIRA](cambios_semestre_sira/MANUAL_DE_CAMBIOS.md) y [Actualizaciones Play](cambios_actualizaciones/MANUAL_DE_CAMBIOS.md).
- El borrador `Revisión articulo.odt` es un documento de investigación independiente de la documentación técnica de la app.
