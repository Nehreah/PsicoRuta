# Registro de cambios consolidados

- **Fase 1 · Horario visual:** Columna de día compacta (`36–44 dp`) con salto automático a cabecera superior con fuente ampliada y cápsula de acento para «Hoy».
- **Fase 2 · Mi PDF de SIRA:** Copia privada inmutable del último PDF de SIRA aceptado, `PerfilLocalVersionado` en `estudiante.json`, descarga offline en Descargas y visualización por `FileProvider`.
- **Fase 3 · Integridad:** Clasificación de sesiones pendientes (`«—»`) y validación de rangos horarios; concurrencia por clave en `ControlV`; aislamiento de agenda por perfil; acciones Abrir/Reemplazar/Quitar en adjuntos PDF; validación de respaldo JSON; intérprete único de notas (`InterpreteNota.kt`) en los cuatro editores.
- **Fase 4 · Diseño y Apariencia:** Extracción del módulo `:core:diseno`; panel unificado «Apariencia» (`Sistema`/`Claro`/`Oscuro` + `Seguir mi línea` o paleta fija) con vista previa y migración idempotente.
- **Fase 5 · MVVM y paquetes:** `AgendaViewModel` con `rememberSaveable` en el editor de tareas; extracción de `ModuloHorarioEstudiante` a `gui/horario/`; pruebas de arquitectura de paquetes (`ArquitecturaPaquetesTest`).
- **Fase 6 · Dominio e informe PDF:** Extracción de `calcularPromedioPonderado` y `ResumenAvance` en `:core:academico`; ajuste de nombres largos por ancho y cabeceras repetidas al paginar en `ImprimirPDF`.
- **Fase 7 · Candidata:** Muestra de prueba movida a `app/src/test/resources/data/`; exclusión de `app/release/` en `.gitignore`; compilación release con R8 verificada.
- **Fase 8 · Documentación y sitio:** Alineación a **AGPL-3.0**, consolidación de `docs/` y sitio web de 5 páginas.
- **Brisa 12 · Renovación de experiencia:** Ilustraciones temáticas en Inicio, horario y mapa de Meléndez; navegación del campus y del cuaderno **Guía y mi proyecto** por etapas; revisión previa del flujo de importación SIRA; informe PDF renovado y selector de línea en Prácticas. La paleta de apoyo mantiene el id `institucional` y pasa a mostrarse como **Neutro** en la app, la guía web y la documentación. Suites unitarias: 409 pruebas aprobadas (75 del núcleo académico, 2 de diseño y 332 de la app).
