# Fase 21/36 — Requisitos del plan

Base: fase 20, con la corrección de Inicio y navegación aplicada. Referencia: 152607.png.

- Extrae las tres tarjetas de PantallaPensum a RequisitosPensumGui, con encabezado, iconografía temática, superficies y espaciados uniformes.
- Créditos complementarios: contador en cápsula que abre la información original; conserva un segmento interactivo por crédito definido en el plan (cinco en la referencia), y las acciones existentes de consulta y registro. No modifica datos ni reglas.
- Electivas: conserva las dos posiciones complementarias y las cuatro profesionales, con códigos de selección originales. Los datos ausentes no desplazan otras posiciones. En pantallas estrechas o texto ampliado se distribuyen en dos filas de tres.
- Idiomas: dos barras independientes horizontales, divisor vertical y estados con texto e iconos. Aprobación numérica o especial = completado; grupo matriculado sin nota = en curso; demás casos = pendiente. Se conserva el criterio anterior; la barra refleja créditos aprobados, por lo que un nivel en curso no recibe un porcentaje inventado. No se añade ningún dato de avance.
- Se mantienen las acciones originales y la barra de navegación acordada. Objetivo táctil vertical de 48 dp en segmentos y controles; el ancho disponible de los seis segmentos debe verificarse en dispositivo. Se prioriza accesibilidad sobre coincidencia exacta de altura.

## Validación
- Función de estado compilada y ejecutada con Kotlin/JVM: 12/12 combinaciones de aprobación, nota y grupo.
- SHA-256 de 46 archivos protegidos: intactos.
- Cuatro pruebas JUnit y tres pruebas de instrumentación creadas, no ejecutadas.
- No se pudo compilar Android ni probar Compose, accesibilidad real o fidelidad visual: SDK no disponible.
- Sin nuevas dependencias.

## Instalación
Descomprimir sobre la raíz del proyecto después de la fase 20. El ZIP incluye únicamente archivos nuevos o modificados en esta fase.
