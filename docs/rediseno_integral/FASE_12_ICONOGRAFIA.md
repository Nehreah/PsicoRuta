# Fase 12/36 — Iconografía y encabezados

## Implementación
- `IconografiaTematica.kt`: resolución exhaustiva de los seis degradados ya definidos en las paletas. Pictograma blanco sobre fondo opaco en ambos modos.
- `EncabezadosGui.kt`: insignia de 44 dp, pictograma de 24 dp, radio 12 dp, tipografía común y onda existente. El título admite varias líneas y se identifica como encabezado para accesibilidad. Los iconos decorativos no duplican el texto en TalkBack.
- `EstiloGui.kt`: se extrae la implementación anterior del encabezado; `IconoGui` conserva su API y colores semánticos.
- `IconosAcademicosGui.kt`: 12 vectores adicionales (calendario, reloj, espacio, capas, estadísticas, escudo, globo, casa, objetivo, consejo, tendencia y libro). Conserva los 11 existentes y el grosor de trazo de 1,65 unidades. Sin recursos rasterizados ni dependencias nuevas.
- Migración de los cuatro encabezados compartidos existentes: Prácticas Intro, Evaluación de prácticas, Trabajo de grado y Reglamento. Los encabezados específicos de las demás pantallas se migrarán en sus fases. No se modifica la navegación ni la lógica académica.
- Tres pruebas JUnit de unicidad, contraste no textual y dirección de los canales del degradado.

## Validación
- Revisión estática: las cuatro llamadas al encabezado usan la firma común; seis paletas intactas; 46 archivos protegidos sin cambios.
- Contraste sRGB calculado de blanco frente a los doce extremos de los degradados: mínimo 4,42:1 (Neuroclínica), superior a 3:1 para iconos. No se trata de una medición de capturas.
- Se mantienen las dimensiones comunes en todas las variantes; se conserva el tratamiento semántico de estados en `IconoGui`.

## Pendiente
No hay SDK Android: no se compiló Compose ni se ejecutaron las pruebas JUnit o visuales en dispositivo. La fidelidad final debe contrastarse con capturas; las tarjetas y demás componentes se migrarán en fases siguientes. Las cuatro nuevas pantallas informativas aún no se implementan (fases 24–28).

Aplicar sobre el proyecto con fases 01–11 ya aplicadas. El ZIP incluye únicamente archivos nuevos o modificados de esta fase.
