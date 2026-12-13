# Directorio de servicios universitarios

Consulta de fuentes institucionales: 13 de diciembre de 2026. Alcance principal: campus Meléndez, Cali. Las otras sedes pueden tener condiciones distintas. No se incorporan tarifas ni horarios fijos para evitar que información transitoria quede obsoleta. Los botones abren las páginas oficiales; no se solicitan permisos nuevos ni se transmiten datos del perfil.

## Fuentes y ubicación

- Mapa institucional y nomenclatura (E19/318 Biblioteca, D14/389 Restaurante, C5/390 CDU, C22 piscinas, D7/384 Salud, A2/306 Desarrollo Humano): https://univalle.edu.co/la-universidad/mapa-del-campus ; https://eime.univalle.edu.co/images/documentos/programas/Publico/mapa-completo-zonificacion-univalle.pdf
- Restaurante y acceso: https://vicebienestar.univalle.edu.co/restaurante-universitario/como-acceder-al-servicio
- Biblioteca: https://biblioteca.univalle.edu.co/servicios/presenciales ; https://biblioteca.univalle.edu.co/
- CDU, cultura y recreación (C5, oficina 1007): https://vicebienestar.univalle.edu.co/cultura-recreacion-y-deporte
- Salud, citas y ubicación San Fernando: https://vicebienestar.univalle.edu.co/servicio-medico-estudiantil ; https://vicebienestar.univalle.edu.co/servicio-medico-estudiantil/solicitud-de-citas
- Servicio psicológico: https://vicebienestar.univalle.edu.co/index.php/servicio-medico-estudiantil/servicio-psicologico
- Desarrollo Humano: https://vicebienestar.univalle.edu.co/desarrollo-humano-y-promocion-socioeconomica
- Monitorías: https://vicebienestar.univalle.edu.co/desarrollo-humano-y-promocion-socioeconomica/fomento-al-empleo
- DEXIA (E18, espacio 106): https://dexia.univalle.edu.co/acompanamiento-integral/ecosistema-de-acompanamiento-estudiantil
- RedCAAL (E18, espacio 2020): https://redcaal.univalle.edu.co/campus-melendez
- Inclusión (D17 zona lateral según página institucional; confirmar atención): https://vicebienestar.univalle.edu.co/index.php/politica-discapacidad-e-inclusion/acompanamiento

## Integración

Se añade una llamada a DirectorioBienestarGui en PantallaConsejeria, antes de Accesos rápidos. El resto de PantallaEditar.kt se conserva. Los datos editables están en ServiciosBienestar.kt. Se reutilizan las superficies, iconos, tipografía y acordeones temáticos existentes. El directorio agrupa once servicios en tres categorías cerradas por defecto. No se modifica la navegación ni el modelo académico.

## Validación

Se compiló el catálogo de datos con Kotlin/JVM y se ejecutaron seis comprobaciones (cantidad, identificadores únicos, cobertura de categorías, campos no vacíos, URLs institucionales HTTPS y nomenclaturas principales). No se compiló la aplicación Android ni se ejecutó la prueba instrumentada de interfaz. Confirmar funcionamiento y apariencia en los temas disponibles. Los enlaces conducen a los canales oficiales para verificar las condiciones vigentes.
