# Fase 22/36 — Mi avance académico

Base: ZIP original + fases 01–17 + corrección 16/17/Pensum + fases 18–21.
Referencia: captura 152609.png. Se implementa encabezado libre, resumen de créditos y anillo dentro de una tarjeta, consejo independiente, seis estadísticas, semestres y avance por área. Se usa la paleta activa y los componentes compartidos de fases anteriores. El semestre actual tiene fondo neutro contrastado; los completados y pendientes mantienen colores semánticos. En anchos reducidos o escalas de letra altas, el resumen se apila, los semestres se distribuyen en dos filas y las estadísticas pueden pasar a una columna. El retorno superior sigue a cargo de MainActivity.

No se alteran ProgramaM, reglas de aprobación, notas especiales, cálculo de promedio, créditos, edición manual de semestres ni consejos rotativos. Los valores de ejemplo no se incorporan al código de producción. Las barras por área mantienen el acento temático incluso al alcanzar 100 %, según la referencia de progreso y no de cumplimiento.

Validación: comprobación SHA-256 de archivos protegidos y estructura del ZIP; dos pruebas Compose añadidas pero no ejecutadas. No se dispone de SDK Android configurado; compilación, instrumentación y comparación de capturas pendientes. No se afirma coincidencia pixel a pixel.
