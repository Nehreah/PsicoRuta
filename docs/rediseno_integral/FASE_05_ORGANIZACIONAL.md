# Fase 05 — Paleta Organizacional

## Alcance
Solo el esquema de Organizacional en modo claro y oscuro cambia. Se mantienen las otras cinco ramas y los colores semánticos de estado. Los valores son una aproximación manual a las referencias, no una extracción exacta. No se modifica la navegación, persistencia ni lógica académica.

| Rol | Oscuro | Claro |
|---|---|---|
| Fondo | #161321 | #F7F3FC |
| Superficie | #1B1827 | #FFFCFF |
| Acento funcional | #BD9AF5 | #69429A |
| Borde secundario | #4C405F | #CDC0DB |
| Contenedor | #211D30 | #F2ECF8 |

Los tokens de ondas, iconos y progreso quedan disponibles para fases 11–14; no se aplican aún a todos los componentes. Las pantallas con colores explícitos se revisarán individualmente. Los esquemas conservan la elección de tema existente.

## Validación
- 16 pares de texto y acción verificados con contraste sRGB, mínimo 6.74:1 (objetivo 4.5:1).
- 46 archivos protegidos coinciden con sus hashes de fase 02, incluyendo los parches 03–05.
- Cuatro pruebas JUnit nuevas; no ejecutadas por ausencia de SDK Android.
- Pendiente: compilar, ejecutar pruebas y comparar capturas en ambos modos.

## Instalación
Aplicar sobre la fase 04, descomprimiendo en la raíz del proyecto. Este parche contiene solo archivos nuevos o modificados de fase 05. No requiere dependencias nuevas.
