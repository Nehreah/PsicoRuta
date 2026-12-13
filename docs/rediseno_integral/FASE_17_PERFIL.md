# Fase 17 — Perfil principal y accesos rápidos

## Implementación
- Nuevo `PerfilResumenGui`: identidad, código y edición personal en el encabezado; selector de línea en una fila independiente; avance y créditos en tarjeta interna interactiva. Anillo y barra reutilizan la geometría y los degradados de fase 14, con animación de 220 ms y valores semánticos reales.
- `AccesoPerfilGui` reutiliza las tarjetas y los iconos temáticos para Pensum, Prácticas y Trabajo de grado, además de los accesos a documentos y contactos. Las etiquetas no se limitan a dos líneas.
- Margen de perfil de 12 dp y separación de módulos de 8 dp, coherentes con los tokens. El selector de línea, los accesos externos y el consejo principal utilizan superficies temáticas. Los objetivos táctiles del nuevo resumen tienen al menos 48 dp, y los accesos cuadrados al menos 76 dp.
- Se preservan los botones flotantes, los flujos de importación SIRA, respaldo, exportación, borrado, consejería, horario, tareas y las rutas de navegación existentes. Las líneas mantienen sus colores identificativos en el selector, sin confundirlos con indicadores de cumplimiento.

## Decisiones
No se proporcionó una captura específica del perfil principal. Se adopta la gramática visual de las referencias de avance y prácticas: identidad arriba, acciones independientes y progreso compacto, sin inventar datos. El porcentaje conserva la conversión entera previa; los créditos se obtienen de los mismos métodos del programa. El horario y el módulo de tareas quedan para las fases 18 y 19. No se agrega navegación ni dependencia.

## Validación
- Base reconstruida aplicando los ZIP de fases 01–16 en orden sobre el proyecto original.
- Comparación estática de acciones de navegación, selección de línea y enlaces de documentos/contactos; bloque de horario y contenido posterior sin cambios respecto a fase 16; consejo de Pensum sin cambios.
- SHA-256 de los 46 archivos protegidos: correctas.
- Dos pruebas Compose de instrumentación agregadas para verificar datos visibles, acciones de línea/ajustes/avance independientes y acceso académico. No ejecutadas: no hay SDK Android configurado. Pendientes también compilación, escalas tipográficas, TalkBack, contraste efectivo, comparación gráfica en los seis temas y restauración en dispositivo.

## Aplicación
Descomprimir el ZIP en la raíz sobre la fase 16. Contiene cuatro archivos fuente/prueba nuevos o modificados y este informe. No incluye archivos intactos.
