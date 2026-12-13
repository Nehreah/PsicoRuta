# Fase 03/36 — Sistema de dimensiones visuales

## Alcance
Se centralizan las medidas de Compose sin rediseñar pantallas antes de sus fases. `TokensVisuales.kt` contiene la escala histórica y los roles semánticos. `EstiloGui.kt` conserva sus firmas y los valores efectivos anteriores; las pantallas ya usan esta capa. No se modifica tipografía (fase 04), color (fases 05–10), navegación ni lógica académica.

## Contrato de dimensiones
| Rol | Medida |
|---|---:|
| Margen de pantalla | 12 dp; 24 dp a partir de 600 dp de ancho disponible |
| Separación de módulos | 12 dp; compacta 8 dp |
| Relleno de tarjeta | 12 dp; compacto 8 dp |
| Radios tarjeta / interna / fila | 16 / 12 / 10 dp |
| Bordes sutil / normal / destacado | 0.8 / 1 / 2 dp |
| Contenedor de icono encabezado | 44 dp; compacto 40 dp |
| Icono principal / secundario | 24 / 20 dp |
| Área táctil mínima / botón principal | 48 / 56 dp |
| Progreso normal / destacado | 8 / 10 dp |
| Separación de segmentos | 2 dp |

Los roles son independientes de la línea profesional y del modo claro/oscuro. Las filas informativas pueden ser compactas; si se vuelven interactivas, su superficie táctil debe respetar 48 dp. No confundir el tamaño del icono con el área táctil. `margenHorizontal` se aplicará con el ancho disponible real en las pantallas rediseñadas; no modifica todavía sus márgenes. El umbral de 600 dp es una decisión de diseño provisional para pantallas amplias. No fijar alturas de texto ni reducir escala del sistema. No se impone globalmente una forma Material para evitar alterar componentes no auditados.

## Validación
- Verificada la integridad de los 46 archivos del manifiesto de fase 02 contra el ZIP original; ninguno se incluye en este parche.
- Comparación de `EstiloGui.kt`: al revertir las sustituciones de dimensiones a sus literales originales, se obtiene exactamente el código fuente original. Todas las referencias a la escala existen.
- Se añaden cuatro pruebas unitarias JUnit de compatibilidad y roles. No ejecutadas: falta SDK Android configurado. Ejecutar `./gradlew :app:testDebugUnitTest :app:assembleDebug` (Windows: `gradlew.bat :app:testDebugUnitTest :app:assembleDebug`).
- Pendiente comprobación visual en dispositivo y adopción de los roles nuevos por pantalla. No se declara fidelidad visual alcanzada en esta fase.

## Entrega
Descomprimir en la raíz de PsicoRuta, sobrescribiendo únicamente `EstiloGui.kt`. El resto son archivos nuevos. Mantener los informes de fases 01 y 02 previamente entregados. No se requieren dependencias nuevas.
