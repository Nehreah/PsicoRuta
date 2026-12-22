# Registro de regresiones y calidad (Brisa 12 → candidata)

## Matriz R01–R15

| ID | Función | Evidencia principal | Estado |
| :--- | :--- | :--- | :--- |
| R01 | Inicio y configuración | `InicioAplicacionGuiTest`, `PerfilResumenGuiTest` | Cubierto |
| R02 | Navegación | `NavegacionAcademicaTest`, `NavegacionAcademicaHistorialTest` | Cubierto |
| R03 | Perfil local versionado | `PerfilAcademicoTest`, `PdfSiraAlmacenTest`, `SerializacionModeloTest` | Cubierto |
| R04 | Edición académica | `EdicionMateriaTest`, `EstudianteOperacionesTest`, `InterpreteNotaTest` | Cubierto |
| R05 | Créditos, avance y promedios | `ProgramaMTest`, `ProgramaMElectivasTest`, `CalculoPromediosTest` | Cubierto |
| R06 | Pénsum e idiomas | `BusquedaPensumTest`, `TablaPensumGuiTest`, `IdiomasSinElectivasTest` | Cubierto |
| R07 | Reglas SIRA | `ImportadorNotasTest`, `ImportacionSiraTest`, `FormatoRealSiraTest` | Cubierto |
| R08 | PDF real y descarga | `PdfSiraAlmacenTest`, `ImportacionInstrumentedTest` | Cubierto (unidad); selector nativo pendiente en emulador |
| R09 | Horario | `RepositorioHorariosTest`, `AgrupacionHorarioTest`, `Fase3IntegridadTest`, `HorariosGuiTest` | Cubierto |
| R10 | Agenda y adjuntos | `AgendaCronologicaTest`, `AgendaViewModelTest`, `Fase3IntegridadTest` | Cubierto |
| R11 | Apariencia y temas | `PaletaDisenoTest`, `AparienciaMigracionTest`, `Tema*Test`, `TokensVisualesTest` | Cubierto |
| R12 | Prácticas y grado | `NivelesPracticasTest`, `EvaluacionPracticasGuiTest`, `RutaTrabajoGradoGuiTest` | Cubierto |
| R13 | Respaldo, informe y borrado | `SerializacionModeloTest`, `ImprimirPdfAjusteTest`, `PdfSiraAlmacenTest` | Cubierto |
| R14 | Servicios y Play | `ActualizacionesPlay` | Verificación manual en pista interna de Play |
| R15 | Web y documentación | `docs/` (5 HTML + `README.md`) | Validado localmente en Fase 8 |

## Resultados de pruebas locales (Fase 7)
- `:core:academico:test`: aprobado.
- `:core:diseno:testDebugUnitTest` y `:core:diseno:lintDebug`: aprobados.
- `:app:testDebugUnitTest`: 305 pruebas ejecutadas (17 nuevas sobre la base), 301 aprobadas y 4 fallos previos heredados de la línea base (`AssetsJsonTest`, `EstudianteOperacionesTest`, `TipografiaGuiTest` ×2).
- `:app:lintDebug` y `:app:assembleRelease` (R8): aprobados (`BUILD SUCCESSFUL`).
