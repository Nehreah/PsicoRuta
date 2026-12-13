package com.renea.psicologiauv.academico.sira

/** Datos personales opcionales: no se sustituyen valores por datos ausentes o ambiguos. */
internal data class IdentidadSira(val nombre: String?, val codigo: Int?)

/** Lee únicamente los campos etiquetados del encabezado, no las filas de asignaturas. */
internal object AnalizadorIdentidadSira {
    private val finEncabezado = Regex(
        """(?im)\bPER[IÍ]ODO\s*:|^\s*\d{5,7}[A-Z]\b|^\s*(?:C[ÓO]DIGO\s+GR\b|LISTADO\s+DE\s+ASIGNATURAS\b)"""
    )
    private const val NOMBRE = "(?:nombres?\\s+y\\s+apellidos?|apellidos?\\s+y\\s+nombres?|nombres?(?:\\s+(?:del?\\s+)?estudiante)?(?:\\s+completo)?|estudiante)"
    private const val CODIGO = "(?:c[óo]digo(?:\\s+(?:(?:del?\\s+)?estudiante|estudiantil))?)"
    private const val OTROS = "(?:programa(?:\\s+acad[eé]mico)?|plan(?:\\s+de\\s+estudios)?|sede|facultad|documento(?:\\s+de\\s+identidad)?|identificaci[óo]n|c[eé]dula|fecha(?:\\s+de\\s+impresi[óo]n)?|jornada|estado|semestre|modalidad|nivel|correo(?:\\s+electr[óo]nico)?|tel[eé]fono|nombre\\s+del\\s+programa|c[óo]digo\\s+del\\s+programa)"
    private val campos = Regex(
        """(?im)(?<![\p{L}\p{N}])($OTROS|$NOMBRE|$CODIGO)\h*(?::\h*|(?=\r?$))"""
    )
    private val campoNombre = Regex(NOMBRE, RegexOption.IGNORE_CASE)
    private val campoCodigo = Regex(CODIGO, RegexOption.IGNORE_CASE)
    private val codigoValido = Regex("""[0-9]{6,9}""")
    private val nombreValido = Regex("""\p{L}[\p{L}\p{M}.'’,-]*(?:\h+\p{L}[\p{L}\p{M}.'’,-]*)+""")
    // Cada palabra (también tras guiones o apóstrofos) empieza en mayúscula.
    private val inicialNombre = Regex("""(^|[\h.'’,-])(\p{L})""")
    private val combinado = Regex("""^([0-9]{6,9})(?:\h*[-–—]+\h*|\h+)(.+)$""")
    private val noDisponible = Regex("""(?i)\b(?:no disponible|no registra|sin nombre|sin datos|no definido|no aplica|desconocido)\b""")

    // PDFBox puede entregar el encabezado visual al final de la primera página.
    // Solo se acepta la etiqueta exacta al inicio de línea, con código y separador.
    private val estudianteCompleto = Regex(
        """(?im)^\h*Estudiante\h*:\s*([0-9]{6,9})\s*[-–—]+\s*([^\r\n]+)"""
    )

    fun extraer(texto: String): IdentidadSira {
        val pares = estudianteCompleto.findAll(texto).mapNotNull { m ->
            val codigo = leerCodigo(m.groupValues[1])
            val nombre = leerNombre(m.groupValues[2].trim().replace(Regex("""\h+"""), " "))
            if (codigo != null && nombre != null) IdentidadSira(nombre, codigo) else null
        }.distinct().toList()
        if (pares.isNotEmpty()) return pares.singleOrNull() ?: IdentidadSira(null, null)

        val inicio = texto.lineSequence().take(45).joinToString("\n")
        val encabezado = inicio.substring(0, finEncabezado.find(inicio)?.range?.first ?: inicio.length)
        val etiquetas = campos.findAll(encabezado).toList()
        val nombres = mutableListOf<String>()
        val codigos = mutableListOf<Int>()
        for ((i, etiqueta) in etiquetas.withIndex()) {
            val tipo = etiqueta.groupValues[1]
            val hasta = etiquetas.getOrNull(i + 1)?.range?.first ?: encabezado.length
            // El valor puede estar en la misma línea o en la siguiente, según PDFBox.
            val valor = encabezado.substring(etiqueta.range.last + 1, hasta)
                .trim().lineSequence().firstOrNull()?.trim().orEmpty()
                .replace(Regex("""\h+"""), " ")
            if (campoCodigo.matches(tipo)) {
                leerCodigo(valor)?.let(codigos::add)
            } else if (campoNombre.matches(tipo)) {
                if (tipo.equals("estudiante", ignoreCase = true)) {
                    val par = combinado.matchEntire(valor)
                    if (par != null) {
                        leerCodigo(par.groupValues[1])?.let(codigos::add)
                        leerNombre(par.groupValues[2])?.let(nombres::add)
                        continue
                    }
                    val soloCodigo = leerCodigo(valor)
                    if (soloCodigo != null) {
                        codigos.add(soloCodigo)
                        continue
                    }
                }
                leerNombre(valor)?.let(nombres::add)
            }
        }
        return IdentidadSira(
            nombre = nombres.distinctBy { it.lowercase() }.singleOrNull(),
            codigo = codigos.distinct().singleOrNull()
        )
    }

    private fun leerCodigo(valor: String): Int? = valor.takeIf(codigoValido::matches)
        ?.toIntOrNull()?.takeIf { it > 0 }

    private fun leerNombre(valor: String): String? = valor.takeIf {
        it.length <= 150 && nombreValido.matches(it) && !noDisponible.containsMatchIn(it)
    }?.lowercase()?.let { nombre ->
        inicialNombre.replace(nombre) { coincidencia ->
            coincidencia.groupValues[1] + coincidencia.groupValues[2].uppercase()
        }
    }
}
