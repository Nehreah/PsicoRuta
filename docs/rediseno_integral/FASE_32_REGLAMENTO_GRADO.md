# Fase 32 — Reglamento y candidato a grado

Base: fases 01–31 y corrección de Inicio/Pensum aplicada después de fase 17.

- Reglamento: seis acordeones temáticos con iconos vectoriales, encabezado degradado al expandir, bordes, flechas y botón «Ver más/menos». Plazos y ciclo comienza abierto; los otros cinco plegados. La opción de ampliación conserva su estado al plegar el módulo. Se mantienen literalmente los textos normativos existentes, sin verificar ni actualizar la normativa externa.
- Candidato: encabezado temático, tarjeta semántica y lista de los cinco criterios que ya utiliza `ProgramaM.cumpleRequisitosGrado()`. Los contadores de créditos proceden del modelo. No se añaden requisitos ni se modifica el módulo académico. El diseño de candidato se deriva del lenguaje visual de las referencias, pues no hay captura específica de esta pantalla.
- `SeccionTrabajoGrado` se traslada a `ReglamentoGui.kt` sin cambiar su firma; los hitos de fase 31 permanecen intactos.

## Verificación
- Seis apartados del reglamento conservados; literales normativos contrastados con la versión previa.
- 46 huellas SHA-256 protegidas verificadas.
- Tres pruebas de instrumentación añadidas (acordeones, ampliación, candidatura y requisitos). No ejecutadas.
- Sin nuevas dependencias. No se dispone de SDK Android configurado; compilación, pruebas y comparación visual pendientes.

Aplicar el ZIP sobre la raíz del proyecto después de fase 31.
