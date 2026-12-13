# PsicoRuta — Fase 04/36: sistema tipográfico

## Alcance

Continuación de la fase 03. Las ocho referencias muestran títulos fuertes, módulos compactos y texto secundario diferenciado. Se adopta la familia sans predeterminada de Android/Compose, sin incorporar archivos de fuentes ni dependencias: las capturas no permiten identificar con certeza una familia exacta. La tipografía es independiente del color de línea y del modo claro/oscuro.

## Roles nuevos

| Rol | Tamaño (sp) | Interlineado aproximado (sp al tamaño base) | Peso |
|---|---:|---:|---|
| Título de pantalla | 24 | 30 | Bold |
| Subtítulo de pantalla | 14 | 20 | Normal |
| Título de módulo | 17 | 22 | SemiBold |
| Título de fila | 14 | 19 | SemiBold |
| Cuerpo | 13 | 19 | Normal |
| Cuerpo amplio | 14 | 20 | Normal |
| Secundario | 12 | 17 | Normal |
| Encabezado de tabla | 12 | 16 | SemiBold |
| Celda de tabla | 12 | 16 | Normal |
| Etiqueta | 11 | 15 | Medium |
| Estado | 12 | 16 | SemiBold |
| Acción | 14 | 20 | SemiBold |
| Cifra destacada | 32 | 38 | Bold |
| Cifra estadística | 24 | 29 | Bold |

Los 15 estilos de Material 3 se definen explícitamente en `Type.kt`. `Theme.kt` ya usa la propiedad `Typography`, por lo cual no necesita cambios. Los estilos en `TipografiaGui` sirven para construir las pantallas de fases posteriores. El interlineado en em sigue el tamaño al aplicar `copy(fontSize = ...)`. No se fuerza fontScale ni se utiliza un color de texto fijo.

## Compatibilidad

`EstiloGui` mantiene sus nueve constantes tipográficas históricas, incluidas las de 10 sp; solo cambia su fuente a `EscalaTipografica`. La migración de estos tamaños pequeños, estilos locales, títulos de pantalla, números de avance y tablas se hará al rediseñar las pantallas correspondientes. Los tamaños y pesos heredados de Material sí cambian inmediatamente; revisar especialmente etiquetas, botones, diálogos, el título de prácticas y la pantalla de grado. No se garantiza aún equivalencia visual ni se introducen las cuatro pantallas nuevas en esta fase.

## Validación

- Cuatro pruebas unitarias añadidas para jerarquía, roles Material, interlineado y compatibilidad.
- Revisar en dispositivo: escala de fuente normal, 1.3x y 2x; nombres largos y acentos; temas claro/oscuro; textos no recortados; evitar alturas fijas que oculten texto. No reducir fontScale para forzar ajuste.
- Ejecutar `./gradlew :app:testDebugUnitTest :app:assembleDebug` en un entorno con SDK Android 37 y dependencias del proyecto. No ejecutado en el entorno de entrega por ausencia de SDK Android.
- Los archivos protegidos de fase 02 se cotejan con sus huellas; no hay cambios de datos, navegación o reglas académicas.

## Aplicación

Descomprimir este ZIP en la raíz del proyecto después de las fases 01–03. Contiene únicamente los archivos nuevos o modificados de fase 04. `EstiloGui.kt` incluye las modificaciones de fase 03 para no revertirlas. Siguiente: perfeccionamiento del tema Organizacional.
