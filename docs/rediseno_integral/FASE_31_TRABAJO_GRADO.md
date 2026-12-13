# Fase 31/36 — Trabajo de grado

Base: fases 01–30 y corrección de Inicio, navegación y Pensum posterior a fase 17.
Referencia: 152618.png (ruta por semestres).

## Implementación
- Se conserva EncabezadoGui y las ondas del tema activo.
- Acceso a director y línea mediante tarjeta temática, con el mismo diálogo informativo existente.
- Requisito inicial con borde semántico y distintivo de aprobación. Se conserva la lista de pendientes y la consulta original al modelo.
- Cuatro hitos con cápsulas de semestre, título, descripción y control de plegado independiente. Se muestran abiertos inicialmente porque la referencia muestra las descripciones. La flecha indica el estado real.
- Línea vectorial continua dibujada sobre la altura real del hito, con tramos hasta los nodos primero y último y sin cálculo intrínseco de altura. Colores del tema activo.
- Encabezado adaptable a texto ampliado y anchos pequeños. Botón de reglamento con altura mínima de 48 dp.
- Se conservan los cuatro textos académicos, los componentes compartidos con Reglamento, la navegación y las reglas del modelo. El rediseño de Reglamento queda para fase 32.

## Validación
- Reconstrucción de la base y comprobación SHA-256: 46/46 archivos protegidos intactos.
- Prueba de instrumentación incorporada: contenido inicial visible, plegado independiente y reapertura.
- No se ejecutó compilación Android ni instrumentación: no hay SDK Android configurado en el entorno. La fidelidad visual requiere comprobación en dispositivo.
- Sin nuevas dependencias.

## Aplicación
Descomprimir en la raíz después de fase 30. Solo archivos de fase 31.
