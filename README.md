# PsicoRuta UV

Aplicación Android para estudiantes de la carrera de **Psicología** de la **Universidad del Valle (UV)**, desarrollada de forma nativa con **Kotlin** y **Jetpack Compose**.

La versión actual conserva la interfaz clásica: Perfil es la pantalla principal, con accesos a Pensum, Avance, Prácticas y Trabajo de grado. Por dentro, el núcleo académico está separado de Android y el guardado y la importación tienen una capa de aplicación propia. El módulo Historia fue retirado; Agradecimientos sigue disponible en el menú flotante de Perfil.

> **Proyecto independiente**: esta aplicación fue creada de forma independiente para facilitar el acceso a la información académica y ayudar a los estudiantes a gestionar y planificar su trayectoria universitaria.
>
> **Aviso de independencia institucional:** PsicologiaUV es un proyecto independiente y **no es una aplicación oficial de la Universidad del Valle, ni está afiliada, patrocinada, aprobada o avalada por dicha institución**, salvo que exista una autorización expresa que indique lo contrario. El nombre de la Universidad del Valle y las referencias a sus programas, normativas o sistemas se utilizan únicamente con fines informativos. La aplicación no reemplaza los canales, documentos ni las fuentes oficiales de la Universidad; se recomienda verificar allí cualquier información académica o normativa antes de tomar decisiones.

---

## Descargar para Android

[**Ver página de descarga y sitio web**](https://nehreah.github.io/PsicoRuta/) · [**Política de privacidad**](https://nehreah.github.io/PsicoRuta/privacidad.html) · [**Descargar PsicoRuta UV (.apk)**](https://raw.githubusercontent.com/Nehreah/PsicoRuta/refs/heads/main/docs/descargas/PsicoRuta.apk)

Requiere Android 7.0 o posterior. Versión actual: **12 «Brisa»**. Esta APK está firmada con la clave de release del proyecto y se instala fuera de Google Play. Si tienes una instalación con otra firma, exporta tu perfil antes de cambiar de versión.

---

## Características principales

- **Malla curricular y pénsum interactivo**: visualización ordenada por semestres, seguimiento de materias (aprobadas, pendientes, matriculadas), créditos académicos y verificación de prerrequisitos.
- **Seguimiento de avance**: gráficos de anillo, créditos cursados frente al total y avance detallado por semestre y área curricular.
- **Gestión de Prácticas Profesionales**: control del cumplimiento de requisitos previos (Ética, Diagnóstico, Fundamentaciones) y avance por niveles (I, II, III).
- **Personalización por línea de profundización**: diseños visuales temáticos adaptados a cada línea profesional (**Clínica**, **Educativa**, **Organizacional**, **Social**, **Neuroclínica**) o paleta fija **Neutro**, con soporte completo para modo claro y modo oscuro.
- **Trabajo de grado**: consulta los requisitos de inicio, los cuatro hitos y el reglamento, y usa **Guía y mi proyecto** para orientar tu investigación y organizar un borrador personal por etapas. El consejo de noveno semestre enlaza a este recorrido; el de octavo abre Prácticas.
- **Candidatura a grado**: cálculo de los requisitos académicos para saber si se cumplen las condiciones de candidatura.
- **Datos y documentos**: desde el menú flotante de Perfil puedes importar el tabulado SIRA con una revisión previa antes de confirmar, exportar o restaurar el perfil en JSON y generar un informe PDF. Si SIRA requiere asignar una materia o ubicar una electiva, esas decisiones se revisan antes de guardar.
- **Horario y mapa de Meléndez**: consulta la matriz semanal según la matrícula reconocida del tabulado, revisa tu día o semana y ubica tus aulas en el mapa del campus con detalle temático, GPS y zoom interactivo.
- **Accesos rápidos**: consulta directa de normativas universitarias (Resolución 091, Acuerdo 009, malla oficial y enlaces institucionales).

---

## Stack tecnológico

| Tecnología | Rol en el proyecto |
|---|---|
| **Kotlin** | Lenguaje de desarrollo principal |
| **Jetpack Compose y Material 3** | Interfaz clásica y temas por línea profesional |
| **Kotlinx Serialization** | Persistencia y serialización de datos académicos |
| **PdfBox Android** | Procesamiento y generación de documentos PDF |
| **Android min SDK** | 24 (Android 7.0 Nougat) |
| **SDK de compilación y objetivo** | 37 |

---

## Cómo ejecutar el proyecto

### Requisitos previos

- [Android Studio](https://developer.android.com/studio) compatible con el Android Gradle Plugin del [catálogo del proyecto](gradle/libs.versions.toml).
- Java 25 para el daemon de Gradle, según [`gradle-daemon-jvm.properties`](gradle/gradle-daemon-jvm.properties).
- Plataforma Android SDK 37 instalada. Para ejecutar la app, un dispositivo o emulador con Android 7.0 o posterior.

### Pasos

1. Clona el repositorio:
   ```bash
   git clone https://github.com/Nehreah/PsicoRuta.git
   cd PsicoRuta
   ```

2. Abre el proyecto en Android Studio.

3. Sincroniza las dependencias con Gradle.

4. Ejecuta `:app` desde Android Studio o compila la APK de pruebas:

   ```bash
   ./gradlew :app:assembleDebug
   ```

   Gradle genera la APK en `app/build/outputs/apk/debug/app-debug.apk`. Para compilar y ejecutar las pruebas unitarias:

   ```bash
   ./gradlew :core:academico:test :app:testDebugUnitTest
   ```

---

## Estructura del proyecto

```
core/academico/                                # Modelos, reglas académicas y análisis del SIRA en Kotlin/JVM
core/diseno/                                   # Paletas, tipografía, tokens visuales y ondas de Compose
app/src/main/
├── java/com/renea/psicologiauv/
│   ├── aplicacion/                            # Operaciones de perfil, importación, tareas y documentos
│   ├── data/                                  # Adaptadores de Android para JSON, PDF y almacenamiento
│   ├── gui/                                   # Pantallas, navegación, ViewModels y diálogos
│   └── ui/                                    # Adaptadores de tema y actualización flexible de Play
├── assets/data/                               # Pensum y catálogos incluidos en la app
└── res/                                       # Textos, íconos y configuración de Android
```

## Documentación

- [Arquitectura actual y recorridos](docs/tecnica/arquitectura.md).
- [Reglas académicas e importación SIRA](docs/tecnica/reglas-academicas.md).
- [Catálogo de diseño y paletas](docs/tecnica/diseno.md).
- [Publicación y actualizaciones en Google Play](docs/mantenimiento/publicacion.md).
- Sitio web del proyecto: [portada](https://nehreah.github.io/PsicoRuta/), [guía de uso](https://nehreah.github.io/PsicoRuta/guia.html) y [política de privacidad](https://nehreah.github.io/PsicoRuta/privacidad.html); fuentes en [`docs/`](docs/README.md).

---

## Contribuciones

Las contribuciones son bienvenidas. Si tienes sugerencias de mejora o encuentras algún error en la información del pensum o las normativas, siéntete libre de abrir un *issue* o enviar un *pull request*.

---

## Agradecimientos especiales

Este proyecto no habría sido posible sin el compromiso, la solidaridad y el esfuerzo colectivo de personas fundamentales:

- **Juan Camilo Pavi (Beta tester estrella)**: Su aporte fue determinante en la evolución y maduración de la aplicación. Con un compromiso incansable, agudeza crítica y una dedicación excepcional, lideró la búsqueda exhaustiva de fallas y bugs, aportando la gran mayoría de las recomendaciones, ideas y mejoras que moldearon la experiencia de usuario. Gracias a su persistencia y mirada rigurosa, se logró consolidar un sistema robusto, óptimo y verdaderamente pensado para las necesidades reales del estudiantado.
- **Andrea González Sánchez**: Por su apoyo incondicional, acompañamiento y aliento constante a lo largo de toda la construcción del proyecto. Su ayuda fundamental, generosidad y aportes hicieron posible abrir el perfil de desarrollador bajo el cual se publicó oficialmente la aplicación para que hoy esté al alcance de la comunidad.

---

### El Movimiento Académico Estudiantil

Este proyecto nace y se articula como parte de una iniciativa fruto de la investigación académica y se ha denominado el **Movimiento Académico Estudiantil**.

> Si el movimiento social estudiantil busca transformar la sociedad a través de la movilización social, el **Movimiento Académico Estudiantil** busca transformar su entorno a través de la movilización y la producción académica: **el conocimiento y la técnica puestos al servicio del pueblo.**

Agradecemos profundamente y honramos la memoria de todas las compañeras y compañeros que han dado su vida y sus esfuerzos a favor de la transformación social, la justicia y el bienestar de la comunidad. Desde las aulas, el código y la academia, seguimos construyendo colectivamente.

---

## Licencia

Este proyecto está bajo la licencia **GNU Affero General Public License v3.0 (AGPL-3.0)** — consulta el archivo [LICENSE](LICENSE) para más detalles.

> Al distribuir, modificar o poner este proyecto a disposición de usuarios a través de una red, cualquier trabajo derivado debe publicarse también bajo la licencia AGPL-3.0 libre y abierta.
