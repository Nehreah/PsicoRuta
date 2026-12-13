# Fase 13/36 — Tarjetas, bordes y profundidad

## Cambios
- `TarjetasTematicasGui.kt`: componente de superficie opaca con degradado vertical suave, recorte, borde y sombra. Usa exclusivamente los roles del `ColorScheme` activo y los tokens comunes. Tres variantes: principal (16 dp, borde 1 dp, sombra 1 dp), interna (12 dp, borde 0,8 dp, sin sombra), destacada (16 dp, borde 1 dp teñido por el acento, sombra 1 dp).
- Se conserva la API histórica `TarjetaGui` sin cambios: sus llamadas con colores o formas especiales no adquieren accidentalmente un tratamiento neutro. El componente nuevo no añade padding ni acciones por sí mismo; los llamadores conservan su estructura, interacciones y espaciado.
- Migración inicial: tarjetas de estadísticas y avance por área y componente de estadísticas pequeñas en `PantallaAvance.kt`; contenedor principal de tareas en `ModuloTareas.kt`. La variante destacada queda disponible para los rediseños posteriores.
- Sin modificar reglas de notas, créditos, semestres, tareas, navegación, persistencia, paletas ni colores semánticos de aprobación y error. No se añaden dependencias o recursos rasterizados.
- Cuatro pruebas JUnit para opacidad, contraste de texto en puntos del degradado, dimensiones y derivación del borde en las 12 variantes de tema.

## Validación y límites
Se reconstruyó el proyecto original aplicando los ZIP de las fases 01–12. Se verifica la huella de los 46 archivos protegidos. No hay SDK Android disponible; no se ejecutó la compilación Android ni JUnit. Las pruebas de contraste de Compose y la fidelidad en capturas quedan pendientes de ejecución. Las superficies con estados y las demás pantallas se migrarán cuando corresponda, evitando cambiar su apariencia sin revisión específica.

Aplicar el ZIP sobre la fase 12. Contiene únicamente los cinco archivos nuevos o modificados en esta fase.
