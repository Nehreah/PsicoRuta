# Guía pedagógica de trabajo de grado

Parche incremental para el proyecto actualizado con `PsicoRuta-etapas-trabajo-grado.zip` y el rediseño visual acumulado. Extraer en la raíz y aceptar reemplazos. No modifica los datos académicos ni requiere reimportar SIRA.

## Integración
- `MainActivity.kt`: nuevo destino secundario GUIA_TRABAJO_GRADO, que utiliza el historial y los botones de navegación ya existentes. No agrega pestañas principales.
- `PantallaTrabajoGrado.kt`: agrega un botón debajo de Ver reglamento completo, sin alterar las cuatro etapas.
- `PantallaGuiaTrabajoGrado.kt`: pantalla independiente, desplazable, con componentes temáticos existentes; las secciones se abren bajo demanda. Sin nuevas dependencias ni archivos de imágenes.

## Fundamento
Contenido original de orientación basado en el Manual del proceso de trabajo de grado aportado (pp. 3–11, 12–18 y 18–23: propósito, acompañamiento, fases, monografía, enfoque cuantitativo y sistematización) y en la Resolución 60-2019 (arts. 2–6, 9–13, 18, 20–22). No se incorpora ni redistribuye el manual. La resolución aporta cinco modalidades y dos jurados; se evita trasladar como vigentes los trámites del manual que difieren de la resolución. Los ejemplos y las recomendaciones pedagógicas son orientativos, no requisitos oficiales. No se ha verificado la vigencia normativa posterior.

## Verificación
- Cinco comprobaciones de historial ejecutadas con el objeto NavegacionAcademica original y una proyección JVM del enum sin iconos.
- Se añaden pruebas unitarias de navegación y de interfaz Compose (pendientes de ejecutar con Gradle/SDK Android).
- Sin SDK Android disponible en este entorno: compilación completa, ejecución en dispositivo, revisión visual y pruebas instrumentadas pendientes.
- Si MainActivity.kt recibió cambios locales posteriores a los ZIP disponibles, fusionar los tres puntos del nuevo destino en lugar de sobrescribirlos.
