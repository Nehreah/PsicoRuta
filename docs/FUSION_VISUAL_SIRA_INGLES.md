# Fusión de PsicoRuta — rediseño visual, SIRA e inglés

Aplicar en la raíz del proyecto (donde está settings.gradle.kts). Contiene únicamente archivos nuevos o modificados respecto a PsicoRuta-main(1).zip, no el proyecto completo. No aplicar después los ZIP anteriores: podrían sobrescribir la fusión.

Se recuperaron y aplicaron, en orden, la fase 36 acumulada, corrección de inicio, semestres horizontales, densidad visual y etapa 02 (01–07). Se fusionó PantallaEditar.kt con los cambios de SIRA y se conservó PantallaConsejeria, requerida por MainActivity.

Inglés: catálogo de ocho códigos, cuatro niveles; I y II son requisitos, III y IV solo aparecen si se importan. Créditos del SIRA tienen prioridad, catálogo como respaldo. Sin importar, los dos espacios tienen nombre, código vacío, cero créditos internos y semestre -1 (guion en la UI). El número 99 legado se migra a -1. Los semestres de la matriz se amplían a partir del 11 según los periodos SIRA y las asignaturas ubicadas. Se conservan las diez posiciones en una fila del avance y se añaden filas si procede. Se conservan las correcciones de identidad y materias sin sincronizar.

Fuente de códigos: Universidad del Valle, circular 2021-07-15-10546-I, página 2: https://registro.univalle.edu.co/wp-content/uploads/2024/08/2021-07-15-10546-I-Circular-Proceso-matricula-cursos-de-suficiencia-en-una-lengua-extranjera-semestre-2021-II.pdf

Verificación: 29 pruebas ejecutadas en Kotlin/JVM con adaptadores mínimos para anotaciones y Log; no equivale a compilación Android/Compose ni a instrumentación. No se dispone de Android SDK ni PDF SIRA real. No se ha validado una compilación completa del APK; los cambios locales no incluidos en los ZIP recuperados no se pueden comprobar. Conservar copia o commit antes de reemplazar. Para revertir, recuperar dicho commit o los archivos anteriores.

## Archivos incluidos
- `app/src/androidTest/java/com/renea/psicologiauv/gui/BarraNavegacionAcademicaGuiTest.kt`
- `app/src/androidTest/java/com/renea/psicologiauv/gui/InicioAplicacionGuiTest.kt`
- `app/src/androidTest/java/com/renea/psicologiauv/gui/ReglamentoGradoGuiTest.kt`
- `app/src/androidTest/java/com/renea/psicologiauv/gui/RutaTrabajoGradoGuiTest.kt`
- `app/src/main/assets/data/Asignaturas de inglés.json`
- `app/src/main/assets/data/estudiante.json`
- `app/src/main/assets/data/estudiante_virtual_melson.json`
- `app/src/main/java/com/renea/psicologiauv/aplicacion/DocumentosAcademicos.kt`
- `app/src/main/java/com/renea/psicologiauv/aplicacion/PerfilAcademico.kt`
- `app/src/main/java/com/renea/psicologiauv/data/ImprimirPDF.kt`
- `app/src/main/java/com/renea/psicologiauv/data/Serializador.kt`
- `app/src/main/java/com/renea/psicologiauv/gui/AvanceAcademicoGui.kt`
- `app/src/main/java/com/renea/psicologiauv/gui/HorariosGui.kt`
- `app/src/main/java/com/renea/psicologiauv/gui/InicioAplicacionGui.kt`
- `app/src/main/java/com/renea/psicologiauv/gui/MainActivity.kt`
- `app/src/main/java/com/renea/psicologiauv/gui/NavegacionAcademica.kt`
- `app/src/main/java/com/renea/psicologiauv/gui/NavegacionAcademicaGui.kt`
- `app/src/main/java/com/renea/psicologiauv/gui/PantallaAvance.kt`
- `app/src/main/java/com/renea/psicologiauv/gui/PantallaEditar.kt`
- `app/src/main/java/com/renea/psicologiauv/gui/PantallaPensum.kt`
- `app/src/main/java/com/renea/psicologiauv/gui/PantallaPracticas.kt`
- `app/src/main/java/com/renea/psicologiauv/gui/PantallaReglamentoTrabajoGrado.kt`
- `app/src/main/java/com/renea/psicologiauv/gui/ReglamentoGui.kt`
- `app/src/main/java/com/renea/psicologiauv/gui/RequisitosPensumGui.kt`
- `app/src/main/java/com/renea/psicologiauv/gui/RutaTrabajoGradoGui.kt`
- `app/src/main/java/com/renea/psicologiauv/gui/TablaPensumGui.kt`
- `app/src/test/java/com/renea/psicologiauv/AsignaturaTest.kt`
- `app/src/test/java/com/renea/psicologiauv/NavegacionAcademicaHistorialTest.kt`
- `app/src/test/java/com/renea/psicologiauv/PerfilAcademicoTest.kt`
- `app/src/test/java/com/renea/psicologiauv/SemestreSiraTest.kt`
- `core/academico/src/main/kotlin/com/renea/psicologiauv/academico/sira/AnalizadorNotas.kt`
- `core/academico/src/main/kotlin/com/renea/psicologiauv/academico/sira/IdentidadSira.kt`
- `core/academico/src/main/kotlin/com/renea/psicologiauv/academico/sira/ImportacionSira.kt`
- `core/academico/src/main/kotlin/com/renea/psicologiauv/academico/sira/ReglaIngles.kt`
- `core/academico/src/main/kotlin/com/renea/psicologiauv/model/Asignatura.kt`
- `core/academico/src/main/kotlin/com/renea/psicologiauv/model/EdicionMateria.kt`
- `core/academico/src/main/kotlin/com/renea/psicologiauv/model/Estudiante.kt`
- `core/academico/src/main/kotlin/com/renea/psicologiauv/model/NotaImportada.kt`
- `core/academico/src/main/kotlin/com/renea/psicologiauv/model/ProgramaM.kt`
- `core/academico/src/test/kotlin/com/renea/psicologiauv/academico/AsignaturasImportadasSiraTest.kt`
- `core/academico/src/test/kotlin/com/renea/psicologiauv/academico/IdentidadSiraTest.kt`
- `core/academico/src/test/kotlin/com/renea/psicologiauv/academico/InglesSiraTest.kt`
- `core/academico/src/test/kotlin/com/renea/psicologiauv/model/EdicionMateriaTest.kt`
- `docs/IMPORTACION_IDENTIDAD_SIRA.md`
- `docs/correcciones_etapa_02/ENTREGA.md`
