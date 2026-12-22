# Reglas académicas e importación SIRA

Este documento consolida las reglas de negocio vigentes en `:core:academico` y su verificación automática.

## 1. Escala de notas y marcas especiales
- **Rango numérico:** `0.0` a `5.0`, aceptando separador `,` o `.` en el intérprete único (`InterpreteNota.kt`).
- **Marcas especiales:** `C.U`, `E.X` y `A.P` (aceptadas con o sin puntos al escribir; se normalizan a `C.U`, `E.X`, `A.P`). Cuentan como aprobadas para créditos y requisitos, pero **se excluyen** del promedio ponderado (`calcularPromedioPonderado`).
- **Reinicio:** `0` reinicia la calificación numérica y limpia la marca especial.

## 2. Créditos, áreas y candidatura a grado
- Total de la carrera: **168 créditos** distribuidos en FDI, FPCA y FII (incluidos **5 créditos complementarios**).
- **Requisitos de candidatura a grado (`ProgramaM.cumpleRequisitosGrado()`):**
  1. Práctica Profesional Supervisada I (`402222M`) aprobada.
  2. Práctica Profesional Supervisada II (`402224M`) aprobada.
  3. 168 créditos aprobados.
  4. Trabajo de Grado I y II aprobados.
  5. 5 créditos complementarios + 2 niveles de idioma aprobados.
- `ProgramaM.resumenAvance()` entrega la proyección única (`ResumenAvance`) consumida por la interfaz y el informe PDF.

## 3. Importación SIRA en dos pasos y horario
- **Extracción y propuesta:** `ImportadorNotas` + `AnalizadorNotas` interpretan el PDF en el dispositivo y construyen una `PropuestaSira` sin mutar el perfil.
- **Copia privada:** Al confirmar la importación, `AlmacenPdfSiraLocal` guarda de forma atómica el último PDF original aceptado en almacenamiento privado y actualiza `PerfilLocalVersionado` incluso si las notas no cambiaron.
- **Horario:** Se resuelve con las matrículas vigentes del último período reconocido en el tabulado cruzadas contra `Horarios SIRA.json`. Los registros con hora `«—»` se clasifican como sesiones pendientes sin inventar `00:00`, y los rangos inválidos (`inicio >= fin`) se descartan.

## 4. Pruebas asociadas
- `:core:academico:test` (`CalculoPromediosTest`, `InterpreteNotaTest`, `ProgramaMTest`, etc.).
- `:app:testDebugUnitTest` (`ImportadorNotasTest`, `ImportacionSiraTest`, `FormatoRealSiraTest`, `RepositorioHorariosTest`, `Fase3IntegridadTest`).
