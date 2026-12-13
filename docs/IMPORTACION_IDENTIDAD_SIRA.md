# Importación automática de nombre y código estudiantil

Al seleccionar un tabulado PDF de SIRA desde la importación existente, el analizador busca los campos personales del encabezado, además de las asignaturas. El nombre y el código se incorporan a la propuesta de importación y se guardan junto con el horario y el resto del perfil en la misma operación. No se modifica el perfil si se cancela la revisión o falla la escritura.

## Formatos cubiertos

Ejemplos ficticios de texto extraído:

- `Código: 2345678 Nombre: Ana María López`
- `Código del estudiante: 2345678` y `Nombre del estudiante: Ana María López`, incluso con valores en la siguiente línea.
- `Estudiante: 2345678 - Ana María López`.

El nombre se normaliza al importar: cada palabra comienza en mayúscula y el resto queda en minúscula (incluidas partículas como De y La). Se respetan las tildes, la ñ, los guiones y los apóstrofos. Por ejemplo, `ÁNGELA DE LA CRUZ` pasa a `Ángela De La Cruz`. El formato se aplica al volver a importar, no a los datos editados manualmente. El código sigue siendo un entero positivo, como en el modelo existente (se admiten de seis a nueve dígitos; los ceros iniciales no se conservan). La extracción se restringe al encabezado anterior al primer periodo o fila de asignatura, dentro de las primeras 45 líneas. Si falta un dato, no cumple la validación o existen valores contradictorios para ese campo, se conserva el valor del perfil. No se toman códigos de asignaturas, documentos de identidad ni campos de programa explícitamente etiquetados. La importación sigue requiriendo asignaturas reconocibles.

## Archivos modificados

- `core/academico/src/main/kotlin/com/renea/psicologiauv/academico/sira/IdentidadSira.kt`: analizador nuevo.
- `core/academico/src/main/kotlin/com/renea/psicologiauv/academico/sira/ImportacionSira.kt`: integración y resumen de cambios.
- `app/src/main/java/com/renea/psicologiauv/gui/PantallaEditar.kt`: aviso de actualización.
- `core/academico/src/test/kotlin/com/renea/psicologiauv/academico/IdentidadSiraTest.kt`: diez pruebas.
- `app/src/test/java/com/renea/psicologiauv/PerfilAcademicoTest.kt`: prueba nueva de persistencia y recuperación ante fallo de escritura.

## Verificación

Se ejecutaron 16 métodos de prueba del analizador, importador y perfil mediante Kotlin/JVM local, con sustitutos mínimos temporales para las anotaciones de serialización, JUnit y Log de Android, y el paquete local de coroutines. Todos pasaron. No se incluyeron los sustitutos en el proyecto. No se compiló un APK ni se ejecutó la interfaz Android: el entorno carece de SDK Android y dependencias Gradle instaladas. El ZIP original no incluye un tabulado PDF real de SIRA, por lo que los formatos del encabezado se probaron con textos simulados. Para validar en el entorno Android habitual, ejecutar `./gradlew :core:academico:test :app:testDebugUnitTest` y probar la importación de un tabulado real.
