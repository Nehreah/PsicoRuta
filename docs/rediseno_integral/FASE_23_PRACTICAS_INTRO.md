# Fase 23/36 — Prácticas Intro

Base: ZIP original + fases 01–17 + corrección 16/17/Pensum + fases 18–22. Referencia: 152611.png.

Se sustituye la introducción sin marco por una tarjeta con icono y separador. El módulo «Lo primero» conserva su texto y tiene una cabecera degradada y cuatro filas en el orden original. Las filas tienen bordes, iconos vectoriales, flecha decorativa y altura mínima táctil. Se mantiene el botón Evaluar centrado, el estado real de requisitos con tarjeta destacada, la barra inferior de cuatro destinos y el fondo vectorial global. Se usan tokens, tipografía y paleta activa; no se añaden imágenes ni dependencias. El contenido puede desplazarse y crecer con la escala de texto.

`LineaInformativaPracticas` identifica cuatro destinos informativos independientes del tema y de la línea académica seleccionada. El callback opcional `onLineaSeleccionada` se deja sin conectar en MainActivity hasta la fase 24: en esta entrega no hay rutas nuevas, ni acciones ficticias, ni cambio de tema al pulsar las filas. Se conserva `onEvaluar` y la llamada original a `ProgramaM.requisitosInicioPracticasCompletos()`; no se cambia la evaluación. Se conserva el botón verde cuando el criterio original se satisface.

Validación: verificación SHA-256 de los 46 archivos protegidos y del contenido del ZIP. Cuatro pruebas de instrumentación añadidas (despacho de cuatro destinos, Evaluar con requisitos pendientes y dos estados), no ejecutadas. No hay SDK Android configurado; compilación y comparación visual en dispositivo pendientes.
