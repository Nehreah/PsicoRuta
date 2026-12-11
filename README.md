# PsicologiaUV

Aplicación Android para estudiantes de la carrera de **Psicología** de la **Universidad del Valle (UV)**, desarrollada de forma nativa con **Kotlin** y **Jetpack Compose**.

> **Proyecto independiente**: esta aplicación fue creada de forma independiente para facilitar el acceso a la información académica y ayudar a los estudiantes a gestionar y planificar su trayectoria universitaria.
>
> **Aviso de independencia institucional:** PsicologiaUV es un proyecto independiente y **no es una aplicación oficial de la Universidad del Valle, ni está afiliada, patrocinada, aprobada o avalada por dicha institución**, salvo que exista una autorización expresa que indique lo contrario. El nombre de la Universidad del Valle y las referencias a sus programas, normativas o sistemas se utilizan únicamente con fines informativos. La aplicación no reemplaza los canales, documentos ni las fuentes oficiales de la Universidad; se recomienda verificar allí cualquier información académica o normativa antes de tomar decisiones.

---

## Descargar para Android

[**Descargar PsicoRuta UV (.apk)**](https://raw.githubusercontent.com/Nehreah/PsicoRuta/main/docs/PsicoRuta.apk)

Requiere Android 7.0 o posterior. Esta APK usa la firma local de pruebas y se instala fuera de Google Play. Si tienes una instalación con otra firma, exporta tu perfil antes de cambiar de versión.

---

## Características principales

- **Malla curricular y pénsum interactivo**: visualización ordenada por semestres, seguimiento de materias (aprobadas, pendientes, matriculadas), créditos académicos y verificación de prerrequisitos.
- **Seguimiento de avance**: gráficos de anillo, créditos cursados frente al total y avance detallado por semestre y área curricular.
- **Gestión de Prácticas Profesionales**: control del cumplimiento de requisitos previos (Ética, Diagnóstico, Fundamentaciones) y avance por niveles (I, II, III).
- **Personalización por línea de profundización**: diseños visuales temáticos adaptados a cada línea profesional (**Clínica**, **Educativa**, **Organizacional**, **Social**, **Neuroclínica**), con soporte completo para modo claro y modo oscuro.
- **Candidatura a grado**: monitoreo automatizado de los requisitos obligatorios para saber cuándo se está listo para el proceso de graduación.
- **Integración con SIRA y reportes PDF**: importación de calificaciones oficiales directamente desde el PDF del SIRA y exportación de informes académicos en PDF.
- **Horario y tareas**: consulta la matrícula por día o semana y organiza entregas por asignatura.
- **Accesos rápidos**: consulta directa de normativas universitarias (Resolución 091, Acuerdo 009, malla oficial y enlaces institucionales).

---

## Stack tecnológico

| Tecnología | Rol en el proyecto |
|---|---|
| **Kotlin** | Lenguaje de desarrollo principal |
| **Jetpack Compose & Material 3** | Interfaz de usuario moderna y reactiva |
| **Kotlinx Serialization** | Persistencia y serialización de datos académicos |
| **PdfBox Android** | Procesamiento y generación de documentos PDF |
| **Android min SDK** | 24 (Android 7.0 Nougat) |
| **Target SDK** | 37 |

---

## Cómo ejecutar el proyecto

### Requisitos previos

- [Android Studio](https://developer.android.com/studio) Hedgehog o superior
- JDK 17+
- Android SDK instalado

### Pasos

1. Clona el repositorio:
   ```bash
   git clone https://github.com/tu-usuario/PsicologiaUV.git
   ```

2. Abre el proyecto en Android Studio.

3. Sincroniza las dependencias con Gradle.

4. Ejecuta la aplicación en un dispositivo físico o emulador (Android 7.0+).

---

## Estructura del proyecto

```
core/academico/                                # Modelos, reglas académicas y análisis del SIRA en Kotlin/JVM
app/src/main/
├── java/com/renea/psicologiauv/
│   ├── aplicacion/                            # Operaciones de perfil, importación, tareas y documentos
│   ├── data/                                  # Adaptadores de Android para JSON, PDF y almacenamiento
│   ├── gui/                                   # Pantallas, navegación y diálogos de la interfaz clásica
│   └── ui/                                    # Temas y componentes compartidos de Compose
├── assets/data/                               # Pensum y catálogos incluidos en la app
└── res/                                       # Textos, íconos y configuración de Android
```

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

Este proyecto está bajo la licencia **GNU General Public License v3.0 (GPL-3.0)** — consulta el archivo [LICENSE](LICENSE) para más detalles.

> Al distribuir o modificar este proyecto, cualquier trabajo derivado debe publicarse también bajo la licencia GPL-3.0 libre y abierta.
