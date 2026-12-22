package com.renea.psicologiauv.data

import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.renea.psicologiauv.model.Asignatura
import com.renea.psicologiauv.model.Estudiante
import com.renea.psicologiauv.model.ProgramaM

internal class ImprimirPDF(private val descargas: Descargas) {

    private val anchoPagina = 595
    private val altoPagina = 842
    private val margenIzquierdo = 40f
    private val margenDerecho = 40f
    private val limiteInferior = 800f

    private val estiloTitulo = Paint().apply { textSize = 18f; isFakeBoldText = true }
    private val estiloSubtitulo = Paint().apply { textSize = 14f; isFakeBoldText = true }
    private val estiloTexto = Paint().apply { textSize = 12f }
    private val estiloTextoBold = Paint().apply { textSize = 12f; isFakeBoldText = true }
    private val estiloCabecera = Paint().apply { textSize = 12f; isFakeBoldText = true }
    private val estiloDatos = Paint().apply { textSize = 13f }

    private val colorFondoCabecera = 0xFFE0E0E0.toInt()
    private val colorFondoFilaPar = 0xFFF5F5F5.toInt()
    private val colorFondoFilaImpar = 0xFFFFFFFF.toInt()

    /**
     * Las 5 líneas profesionales que existen en el pénsum (Social,
     * Organizacional, Educativa, Clínica y NeuroClínica) se agrupan en 4
     * "líneas reales" a efectos de este informe: Clínica y NeuroClínica
     * cuentan como una sola línea (el estudiante debe completar los 3
     * niveles en UNA de las 4, y al menos 1 nivel en cada una de las otras
     * 3; si esa línea completa es Clínica o NeuroClínica, la otra del par
     * queda excluida por completo, no cuenta como "otra línea" aparte).
     */
    private val gruposLinea = listOf(
        listOf("Social"),
        listOf("Organizacional"),
        listOf("Educativa"),
        listOf("Clínica", "NeuroClínica")
    )

    private fun grupoDe(linea: String): List<String> =
        gruposLinea.find { it.contains(linea) } ?: listOf(linea)

    private fun etiquetaGrupo(grupo: List<String>): String = grupo.joinToString("/")

    fun generarYGuardar(programa: ProgramaM): DocumentoGuardado {
        val estudiante = checkNotNull(programa.estudiante)
        val documento = generarDocumento(programa, estudiante)
        val nombreArchivo = "informe_avance_${estudiante.codigo}.pdf"

        try {
            return descargas.escribir(nombreArchivo, "application/pdf", documento::writeTo)
        } finally {
            documento.close()
        }
    }

    private fun generarDocumento(programa: ProgramaM, estudiante: Estudiante): PdfDocument {
        val documento = PdfDocument()
        try {
            var numeroPagina = 1
            var pagina = documento.startPage(nuevaPaginaInfo(numeroPagina))
            var canvas = pagina.canvas
            var y = 50f

            fun saltoDePaginaSiHaceFalta(espacioNecesario: Float = 30f): Boolean {
                if (y > limiteInferior - espacioNecesario) {
                    documento.finishPage(pagina)
                    numeroPagina++
                    pagina = documento.startPage(nuevaPaginaInfo(numeroPagina))
                    canvas = pagina.canvas
                    y = 50f
                    return true
                }
                return false
            }

            // --- TÍTULO CENTRADO ---
            val titulo = "INFORME DE AVANCE ACADÉMICO"
            val anchoTitulo = estiloTitulo.measureText(titulo)
            val xTitulo = (anchoPagina - anchoTitulo) / 2
            canvas.drawText(titulo, xTitulo, y, estiloTitulo)
            y += 40f

            // --- DATOS DEL ESTUDIANTE ---
            canvas.drawText("DATOS DEL ESTUDIANTE", margenIzquierdo, y, estiloSubtitulo)
            y += 25f

            // Línea 1: Estudiante y Código
            canvas.drawText("Estudiante: ${estudiante.nombre}", margenIzquierdo, y, estiloDatos)
            val textoCodigo = "Código: ${if (estudiante.codigo > 0) estudiante.codigo else "N/A"}"
            // Mismo criterio que el banner "Candidato a prácticas" de la app.
            val aptoPracticas = programa.requisitosInicioPracticasCompletos()
            val textoApto = "Apto para prácticas: ${if (aptoPracticas) "Sí" else "No"}"
            val textoCodigoApto = "$textoCodigo   $textoApto"
            val anchoNombre = estiloDatos.measureText("Estudiante: ${estudiante.nombre}")
            val anchoCodigoApto = estiloDatos.measureText(textoCodigoApto)
            if (margenIzquierdo + anchoNombre + 15f + anchoCodigoApto <= anchoPagina - margenDerecho) {
                canvas.drawText(textoCodigoApto, anchoPagina - margenDerecho - anchoCodigoApto, y, estiloDatos)
                y += 25f
            } else {
                // Nombre muy largo: el código queda en la línea y "Apto" pasa a la siguiente.
                val anchoCodigo = estiloDatos.measureText(textoCodigo)
                canvas.drawText(textoCodigo, anchoPagina - margenDerecho - anchoCodigo, y, estiloDatos)
                y += 20f
                val anchoApto = estiloDatos.measureText(textoApto)
                canvas.drawText(textoApto, anchoPagina - margenDerecho - anchoApto, y, estiloDatos)
                y += 25f
            }

            // Línea 2: Programa y Línea profesional
            val textoPrograma = "Programa: ${programa.nombre} (${programa.codigo})"
            canvas.drawText(textoPrograma, margenIzquierdo, y, estiloDatos)
            val lineaEstado = if (programa.requisitosPracticasLinea()) "Completa" else "Incompleta"
            val textoLinea = "Línea profesional: ${estudiante.linea} ($lineaEstado)"
            val anchoLinea = estiloDatos.measureText(textoLinea)
            canvas.drawText(textoLinea, anchoPagina - margenDerecho - anchoLinea, y, estiloDatos)
            y += 35f

            // --- TABLA 1: RESUMEN GENERAL ---
            val anchoTabla = 320f
            val xTabla = (anchoPagina - anchoTabla) / 2
            y = dibujarTablaResumenGeneral(canvas, programa, xTabla, y)
            y += 25f

            // --- TABLA DE REQUISITOS: PRÁCTICAS O GRADUARSE ---
            val practicasSupervisadasI = estudiante.asignaturas.find { it.codigo.trim() == "402222M" }
            val practicasSupervisadasII = estudiante.asignaturas.find { it.codigo.trim() == "402224M" }
            val yaCursoPracticas = (practicasSupervisadasI != null && (practicasSupervisadasI.nota > 0f || practicasSupervisadasI.notaEspecial != null))

            saltoDePaginaSiHaceFalta(200f)
            y = if (yaCursoPracticas) {
                dibujarTablaRequisitosGraduacion(canvas, programa, estudiante, y)
            } else {
                dibujarTablaRequisitosPracticas(canvas, estudiante, y)
            }
            y += 20f

            // --- TABLA DE ELECTIVAS (2 complementarias + 4 profesionales) ---
            saltoDePaginaSiHaceFalta(190f)
            y = dibujarTablaElectivas(canvas, programa, y)
            y += 20f

            // --- MATERIAS CURSADAS POR SEMESTRE ---
            saltoDePaginaSiHaceFalta()
            canvas.drawText("MATERIAS CURSADAS POR SEMESTRE", margenIzquierdo, y, estiloSubtitulo)
            y += 25f

            val cursadasPorSemestre = estudiante.asignaturas
                .filter { (it.nota > 0f || it.notaEspecial != null) && it.semestre != 99 && !it.esIdioma() && it.semestre >= 0 }
                .groupBy { it.semestre }
                .toSortedMap()

            if (cursadasPorSemestre.isEmpty()) {
                canvas.drawText("Todavía no hay materias con nota registrada.", margenIzquierdo + 10f, y, estiloTexto)
                y += 20f
            } else {
                val anchoCodigoCol = 70f
                val anchoNombreCol = 280f
                val anchoNotaCol = 80f
                val anchoTotal = anchoCodigoCol + anchoNombreCol + anchoNotaCol + 20f
                val margenTabla = (anchoPagina - anchoTotal - margenIzquierdo - margenDerecho) / 2 + margenIzquierdo

                cursadasPorSemestre.forEach { (semestre, materias) ->
                    saltoDePaginaSiHaceFalta(40f)

                    val etiquetaSemestre = if (semestre == 0) "ACTIVIDADES COMPLEMENTARIAS" else "SEMESTRE $semestre"
                    val anchoTexto = estiloSubtitulo.measureText(etiquetaSemestre)
                    val xCentrado = (anchoPagina - anchoTexto) / 2
                    canvas.drawText(etiquetaSemestre, xCentrado, y, estiloSubtitulo)
                    y += 20f

                    canvas.drawLine(margenTabla, y, margenTabla + anchoTotal, y, Paint().apply { strokeWidth = 1f })
                    y += 6f

                    val paintFondo = Paint().apply { color = colorFondoCabecera; style = Paint.Style.FILL }
                    val paintBorde = Paint().apply { strokeWidth = 1f; style = Paint.Style.STROKE }

                    fun dibujarCabeceraSemestre() {
                        canvas.drawRect(margenTabla, y - 14f, margenTabla + anchoTotal, y + 4f, paintFondo)
                        canvas.drawRect(margenTabla, y - 14f, margenTabla + anchoTotal, y + 4f, paintBorde)
                        var xCab = margenTabla + 5f
                        canvas.drawText("CÓDIGO", xCab, y, estiloCabecera)
                        xCab += anchoCodigoCol + 5f
                        canvas.drawText("ASIGNATURA", xCab, y, estiloCabecera)
                        xCab += anchoNombreCol + 5f
                        canvas.drawText("NOTA", xCab, y, estiloCabecera)
                        y += 18f
                    }

                    dibujarCabeceraSemestre()

                    var filaIndex = 0
                    materias.forEach { materia ->
                        val lineasNombre = partirLineasPorAncho(materia.nombre, anchoNombreCol - 10f) {
                            estiloTexto.measureText(it)
                        }
                        val altoLineaExtra = 13f
                        val altoFila = 18f + (lineasNombre.size - 1) * altoLineaExtra
                        if (saltoDePaginaSiHaceFalta(altoFila + 8f)) {
                            canvas.drawText("$etiquetaSemestre (cont.)", margenTabla, y, estiloTextoBold)
                            y += 18f
                            dibujarCabeceraSemestre()
                        }

                        val colorFondo = if (filaIndex % 2 == 0) colorFondoFilaPar else colorFondoFilaImpar
                        val paintFondoFila = Paint().apply { color = colorFondo; style = Paint.Style.FILL }
                        val fondoInferior = y + 4f + (lineasNombre.size - 1) * altoLineaExtra
                        canvas.drawRect(margenTabla, y - 14f, margenTabla + anchoTotal, fondoInferior, paintFondoFila)
                        canvas.drawRect(margenTabla, y - 14f, margenTabla + anchoTotal, fondoInferior, paintBorde)

                        var x = margenTabla + 5f
                        canvas.drawText(materia.codigo, x, y, estiloTexto)
                        x += anchoCodigoCol + 5f

                        lineasNombre.forEachIndexed { indiceLinea, linea ->
                            canvas.drawText(linea, x, y + indiceLinea * altoLineaExtra, estiloTexto)
                        }
                        x += anchoNombreCol + 5f

                        val notaTexto = materia.textoNota()
                        canvas.drawText(notaTexto, x, y, estiloTexto)

                        y += altoFila
                        filaIndex++
                    }

                    y += 4f
                    canvas.drawLine(margenTabla, y, margenTabla + anchoTotal, y, Paint().apply { strokeWidth = 1f })
                    y += 14f

                    val promedio = programa.promedioSemestre(semestre)
                    if (promedio > 0f) {
                        val textoPromedio = "Promedio del semestre: ${"%.2f".format(promedio)}"
                        canvas.drawText(textoPromedio, margenTabla + 5f, y, estiloTextoBold)
                        y += 18f
                    }

                    y += 10f
                }
            }

            documento.finishPage(pagina)
            return documento

        } catch (e: Exception) {
            e.printStackTrace()
            documento.close()
            throw e
        }
    }

    /**
     * Dibuja una tabla con el título "REQUISITOS PRÁCTICAS" que incluye:
     * - Las 3 asignaturas de la línea elegida
     * - Ética del Ejercicio Profesional
     * - Evaluación y Diagnóstico Psicológico
     * - Práctica de Fundamentación Profesional I
     * - Práctica de Fundamentación Profesional II
     * - Créditos de profesionalización (ej: "Créditos de profesionalización 24/27")
     * - Una fila por cada una de las OTRAS 3 líneas (agrupando Clínica/NeuroClínica como una sola)
     *
     * Las palabras NO se cortan, la tabla se ajusta automáticamente.
     */
    private fun dibujarTablaRequisitosPracticas(
        canvas: android.graphics.Canvas,
        estudiante: Estudiante,
        y: Float
    ): Float {
        var yActual = y

        // Título de la tabla (cambiado a "REQUISITOS PRÁCTICAS")
        canvas.drawText("REQUISITOS PRÁCTICAS", margenIzquierdo, yActual, estiloSubtitulo)
        yActual += 20f

        // Obtener las asignaturas de la línea del estudiante
        val lineaEstudiante = estudiante.linea
        val materiasLinea = estudiante.asignaturas
            .filter { it.lineaProfesional == lineaEstudiante && it.aprobo() }
            .sortedBy { it.semestre }
            .take(3)  // Tomar solo las 3 primeras

        // Obtener Ética del Ejercicio Profesional (402203M)
        val etica = estudiante.asignaturas
            .find { it.codigo == "402203M" }
            ?.takeIf { it.aprobo() }

        // Obtener Evaluación y Diagnóstico Psicológico (402204M)
        val diagnostico = estudiante.asignaturas
            .find { it.codigo == "402204M" }
            ?.takeIf { it.aprobo() }

        // Obtener Práctica de Fundamentación Profesional I (402212M)
        val fundamentacionI = estudiante.asignaturas
            .find { it.codigo == "402212M" }
            ?.takeIf { it.aprobo() }

        // Obtener Práctica de Fundamentación Profesional II (402221M)
        val fundamentacionII = estudiante.asignaturas
            .find { it.codigo == "402221M" }
            ?.takeIf { it.aprobo() }

        // Construir la lista de materias a mostrar
        val materiasMostrar = mutableListOf<Pair<String, String>>()

        // Agregar las materias de la línea
        materiasLinea.forEach { materia ->
            materiasMostrar.add(
                materia.nombre to materia.textoNota()
            )
        }

        // Si hay menos de 3 materias de línea, agregar placeholders
        while (materiasMostrar.size < 3) {
            materiasMostrar.add("---" to "---")
        }

        // Agregar Ética y Diagnóstico
        materiasMostrar.add(
            (etica?.nombre ?: "Ética del Ejercicio Profesional") to
                    (etica?.textoNota() ?: "No cursada")
        )
        materiasMostrar.add(
            (diagnostico?.nombre ?: "Evaluación y Diagnóstico Psicológico") to
                    (diagnostico?.textoNota() ?: "No cursada")
        )

        // Agregar Práctica de Fundamentación Profesional I y II
        materiasMostrar.add(
            (fundamentacionI?.nombre ?: "Práctica de Fundamentación Profesional I") to
                    (fundamentacionI?.textoNota() ?: "No cursada")
        )
        materiasMostrar.add(
            (fundamentacionII?.nombre ?: "Práctica de Fundamentación Profesional II") to
                    (fundamentacionII?.textoNota() ?: "No cursada")
        )

        // Agregar una materia aprobada de cada una de las OTRAS 3 líneas
        val grupoPropio = grupoDe(lineaEstudiante)
        val otrosGrupos = gruposLinea.filter { it != grupoPropio }

        otrosGrupos.forEach { grupo ->
            val etiquetaLinea = etiquetaGrupo(grupo)

            val materiaAprobada = estudiante.asignaturas
                .filter { it.lineaProfesional in grupo && it.aprobo() }
                .minByOrNull { it.semestre }

            if (materiaAprobada != null) {
                materiasMostrar.add(
                    materiaAprobada.nombre to materiaAprobada.textoNota()
                )
            } else {
                materiasMostrar.add(
                    "No hay asignatura aprobada en la línea de $etiquetaLinea" to ""
                )
            }
        }

        // Calcular créditos de profesionalización
        // Asignaturas donde lineaProfesional es diferente de "No" (es decir, tienen una línea asignada)
        val asignaturasProfesionalizacion = estudiante.asignaturas
            .filter { it.lineaProfesional != "No" && it.lineaProfesional.isNotBlank() }
        val creditosAprobados = asignaturasProfesionalizacion
            .filter { it.aprobo() }
            .sumOf { it.creditos }
        val creditosConstante = 27  // Constante definida

        // Agregar la fila de créditos de profesionalización
        materiasMostrar.add(
            "Créditos de profesionalización" to "$creditosAprobados/$creditosConstante"
        )

        // Calcular dimensiones de la tabla - usando el ancho completo de la página
        // para que no se corten las palabras
        val anchoNombreCol = 480f  // Aumentado para evitar cortes
        val anchoNotaCol = 80f
        val anchoTotal = anchoNombreCol + anchoNotaCol + 20f
        val margenTabla = (anchoPagina - anchoTotal - margenIzquierdo - margenDerecho) / 2 + margenIzquierdo

        // Dibujar la tabla
        val paintFondo = Paint().apply { color = colorFondoCabecera; style = Paint.Style.FILL }
        canvas.drawRect(margenTabla, yActual - 14f, margenTabla + anchoTotal, yActual + 4f, paintFondo)

        val paintBorde = Paint().apply { strokeWidth = 1f; style = Paint.Style.STROKE }
        canvas.drawRect(margenTabla, yActual - 14f, margenTabla + anchoTotal, yActual + 4f, paintBorde)

        // Cabeceras
        var xActual = margenTabla + 5f
        canvas.drawText("ASIGNATURA", xActual, yActual, estiloCabecera)
        xActual += anchoNombreCol + 5f
        canvas.drawText("NOTA", xActual, yActual, estiloCabecera)
        yActual += 18f

        // Dibujar filas - SIN CORTAR palabras
        var filaIndex = 0
        materiasMostrar.forEach { (nombre, nota) ->
            val colorFondoFila = if (filaIndex % 2 == 0) colorFondoFilaPar else colorFondoFilaImpar
            val paintFondoFila = Paint().apply { color = colorFondoFila; style = Paint.Style.FILL }
            canvas.drawRect(margenTabla, yActual - 14f, margenTabla + anchoTotal, yActual + 4f, paintFondoFila)
            canvas.drawRect(margenTabla, yActual - 14f, margenTabla + anchoTotal, yActual + 4f, paintBorde)

            // Nombre SIN truncar - se muestra completo
            xActual = margenTabla + 5f
            canvas.drawText(nombre, xActual, yActual, estiloTexto)

            // Nota
            xActual = margenTabla + anchoNombreCol + 5f + (anchoNotaCol - estiloTexto.measureText(nota)) / 2
            canvas.drawText(nota, xActual, yActual, estiloTexto)

            yActual += 18f
            filaIndex++
        }

        yActual += 15f
        return yActual
    }

    /**
     * Dibuja la tabla "ELECTIVAS" con las 6 posiciones del pénsum:
     * 2 electivas complementarias y 4 electivas profesionales.
     * Si la electiva no se ha cursado se muestra "-" como nombre/nota;
     * si se cursó, se muestra su nombre y su nota (numérica o cualitativa).
     */
    private fun dibujarTablaElectivas(
        canvas: android.graphics.Canvas,
        programa: ProgramaM,
        y: Float
    ): Float {
        var yActual = y
        val asignaturas = programa.estudiante?.asignaturas.orEmpty()

        fun cursada(a: Asignatura) = a.nota > 0f || a.notaEspecial != null

        // Complementarias: las 2 posiciones del pénsum (en orden de la lista).
        val complementarias = asignaturas
            .filter { it.componente.equals("Electiva complementaria", ignoreCase = true) }
            .take(2)

        // Profesionales: Electiva Profesional I (402197M) + II, III y IV.
        val profesionales = listOfNotNull(asignaturas.find { it.codigo.trim() == "402197M" }) +
                programa.electivasProfesionalesIIaIV()

        fun filaDe(prefijo: String, a: Asignatura?): Pair<String, String> =
            if (a != null && cursada(a)) "$prefijo: ${a.nombre}" to a.textoNota()
            else "$prefijo: -" to "-"

        val filas = mutableListOf<Pair<String, String>>()
        for (i in 0 until 2) filas.add(filaDe("Complementaria ${i + 1}", complementarias.getOrNull(i)))
        for (i in 0 until 4) filas.add(filaDe("Profesional ${i + 1}", profesionales.getOrNull(i)))

        // Créditos aprobados entre las 6 electivas (máximo 6 x 3 = 18).
        val creditosElectivas = (complementarias.take(2) + profesionales.take(4))
            .filter { it.aprobo() }
            .sumOf { it.creditos }
        filas.add("Créditos aprobados (Mínimo requerido: 12)" to "$creditosElectivas/18")

        canvas.drawText("ELECTIVAS", margenIzquierdo, yActual, estiloSubtitulo)
        yActual += 20f

        val anchoNombreCol = 480f
        val anchoNotaCol = 80f
        val anchoTotal = anchoNombreCol + anchoNotaCol + 20f
        val margenTabla = (anchoPagina - anchoTotal - margenIzquierdo - margenDerecho) / 2 + margenIzquierdo

        val paintFondo = Paint().apply { color = colorFondoCabecera; style = Paint.Style.FILL }
        val paintBorde = Paint().apply { strokeWidth = 1f; style = Paint.Style.STROKE }
        canvas.drawRect(margenTabla, yActual - 14f, margenTabla + anchoTotal, yActual + 4f, paintFondo)
        canvas.drawRect(margenTabla, yActual - 14f, margenTabla + anchoTotal, yActual + 4f, paintBorde)

        var xActual = margenTabla + 5f
        canvas.drawText("ASIGNATURA", xActual, yActual, estiloCabecera)
        xActual += anchoNombreCol + 5f
        canvas.drawText("NOTA", xActual, yActual, estiloCabecera)
        yActual += 18f

        filas.forEachIndexed { filaIndex, (nombre, nota) ->
            val colorFondoFila = if (filaIndex % 2 == 0) colorFondoFilaPar else colorFondoFilaImpar
            val paintFondoFila = Paint().apply { color = colorFondoFila; style = Paint.Style.FILL }
            canvas.drawRect(margenTabla, yActual - 14f, margenTabla + anchoTotal, yActual + 4f, paintFondoFila)
            canvas.drawRect(margenTabla, yActual - 14f, margenTabla + anchoTotal, yActual + 4f, paintBorde)

            canvas.drawText(nombre, margenTabla + 5f, yActual, estiloTexto)
            val xNota = margenTabla + anchoNombreCol + 5f + (anchoNotaCol - estiloTexto.measureText(nota)) / 2
            canvas.drawText(nota, xNota, yActual, estiloTexto)

            yActual += 18f
        }

        yActual += 15f
        return yActual
    }

    /**
     * Dibuja una tabla con el título "REQUISITOS PARA GRADUARSE" que incluye:
     * - Práctica Profesional Supervisada I (código 402222M)
     * - Práctica Profesional Supervisada II (código 402224M)
     * - Idiomas I (buscada por nombre)
     * - Idiomas II (buscada por nombre)
     * - Créditos complementarios (formato "#/5")
     * - Relación de créditos de la carrera ("#/168") y créditos faltantes
     *
     * Idiomas es la única asignatura que se busca por nombre, las demás por código.
     */
    private fun dibujarTablaRequisitosGraduacion(
        canvas: android.graphics.Canvas,
        programa: ProgramaM,
        estudiante: Estudiante,
        y: Float
    ): Float {
        var yActual = y

        // Título de la tabla
        canvas.drawText("REQUISITOS PARA GRADUARSE", margenIzquierdo, yActual, estiloSubtitulo)
        yActual += 20f

        val asignaturas = estudiante.asignaturas

        // 1. Prácticas profesionales supervisadas (buscadas por código)
        val practicaI = asignaturas.find { it.codigo.trim() == "402222M" }
        val practicaII = asignaturas.find { it.codigo.trim() == "402224M" }

        // 2. Idiomas I y II (única asignatura buscada por nombre, no por código)
        val idiomasICandidatas = asignaturas.filter {
            it.nivelIdiomaReal() == 1
        }
        val idiomaI = idiomasICandidatas.firstOrNull { it.aprobo() }
            ?: idiomasICandidatas.firstOrNull { it.nota > 0f || it.notaEspecial != null }
            ?: idiomasICandidatas.firstOrNull()

        val idiomasIICandidatas = asignaturas.filter {
            it.nivelIdiomaReal() == 2
        }
        val idiomaII = idiomasIICandidatas.firstOrNull { it.aprobo() }
            ?: idiomasIICandidatas.firstOrNull { it.nota > 0f || it.notaEspecial != null }
            ?: idiomasIICandidatas.firstOrNull()

        // 3. Créditos complementarios
        val compAprobados = programa.creditosComplementariosAprobados()
        val compTotales = programa.creditosComplementarios

        // 4. Créditos de la carrera y créditos faltantes
        val creditosCursados = programa.creditosQueSirvenParaCarrera()
        val creditosCarrera = programa.creditosCarrera
        val creditosFaltantes = (creditosCarrera - creditosCursados).coerceAtLeast(0)

        fun notaTextoDe(materia: Asignatura?): String = when {
            materia == null -> "No cursada"
            materia.nota > 0f || materia.notaEspecial != null -> materia.textoNota()
            else -> "No cursada"
        }

        val filas = listOf(
            (practicaI?.nombre ?: "Práctica Profesional Supervisada I") to notaTextoDe(practicaI),
            (practicaII?.nombre ?: "Práctica Profesional Supervisada II") to notaTextoDe(practicaII),
            (idiomaI?.nombre ?: "Idiomas I") to notaTextoDe(idiomaI),
            (idiomaII?.nombre ?: "Idiomas II") to notaTextoDe(idiomaII),
            "Créditos complementarios" to "$compAprobados/$compTotales",
            "Créditos de la carrera" to "$creditosCursados/$creditosCarrera",
            "Créditos faltantes" to "$creditosFaltantes"
        )

        // Dimensiones de la tabla usando el ancho completo para evitar cortes
        val anchoNombreCol = 480f
        val anchoNotaCol = 80f
        val anchoTotal = anchoNombreCol + anchoNotaCol + 20f
        val margenTabla = (anchoPagina - anchoTotal - margenIzquierdo - margenDerecho) / 2 + margenIzquierdo

        val paintFondo = Paint().apply { color = colorFondoCabecera; style = Paint.Style.FILL }
        canvas.drawRect(margenTabla, yActual - 14f, margenTabla + anchoTotal, yActual + 4f, paintFondo)

        val paintBorde = Paint().apply { strokeWidth = 1f; style = Paint.Style.STROKE }
        canvas.drawRect(margenTabla, yActual - 14f, margenTabla + anchoTotal, yActual + 4f, paintBorde)

        // Cabeceras
        var xActual = margenTabla + 5f
        canvas.drawText("ASIGNATURA", xActual, yActual, estiloCabecera)
        xActual += anchoNombreCol + 5f
        canvas.drawText("NOTA", xActual, yActual, estiloCabecera)
        yActual += 18f

        // Filas
        var filaIndex = 0
        filas.forEach { (nombre, nota) ->
            val colorFondoFila = if (filaIndex % 2 == 0) colorFondoFilaPar else colorFondoFilaImpar
            val paintFondoFila = Paint().apply { color = colorFondoFila; style = Paint.Style.FILL }
            canvas.drawRect(margenTabla, yActual - 14f, margenTabla + anchoTotal, yActual + 4f, paintFondoFila)
            canvas.drawRect(margenTabla, yActual - 14f, margenTabla + anchoTotal, yActual + 4f, paintBorde)

            xActual = margenTabla + 5f
            canvas.drawText(nombre, xActual, yActual, estiloTexto)

            xActual = margenTabla + anchoNombreCol + 5f + (anchoNotaCol - estiloTexto.measureText(nota)) / 2
            canvas.drawText(nota, xActual, yActual, estiloTexto)

            yActual += 18f
            filaIndex++
        }

        yActual += 15f
        return yActual
    }

    private fun dibujarTablaResumenGeneral(
        canvas: android.graphics.Canvas,
        programa: ProgramaM,
        x: Float,
        y: Float
    ): Float {
        var yActual = y
        val ancho = 320f

        canvas.drawText("RESUMEN GENERAL", x, yActual, estiloSubtitulo)
        yActual += 20f

        val paintFondo = Paint().apply { color = colorFondoCabecera; style = Paint.Style.FILL }
        canvas.drawRect(x, yActual - 14f, x + ancho, yActual + 4f, paintFondo)

        val paintBorde = Paint().apply { strokeWidth = 1f; style = Paint.Style.STROKE }
        canvas.drawRect(x, yActual - 14f, x + ancho, yActual + 4f, paintBorde)

        val anchoCol1 = ancho * 0.6f

        var xActual = x + 5f
        canvas.drawText("CONCEPTO", xActual, yActual, estiloCabecera)
        xActual += anchoCol1 + 5f
        canvas.drawText("VALOR", xActual, yActual, estiloCabecera)
        yActual += 18f

        val resumen = programa.resumenAvance()
        val filas = listOf(
            "Promedio general" to "%.2f".format(resumen.promedioGeneral),
            "Avance total" to "%.1f%%".format(resumen.porcentajeCarrera)
        )

        var index = 0
        filas.forEach { (concepto, valor) ->
            val colorFondo = if (index % 2 == 0) colorFondoFilaPar else colorFondoFilaImpar
            val paintFondoFila = Paint().apply { color = colorFondo; style = Paint.Style.FILL }
            canvas.drawRect(x, yActual - 14f, x + ancho, yActual + 4f, paintFondoFila)
            canvas.drawRect(x, yActual - 14f, x + ancho, yActual + 4f, paintBorde)

            xActual = x + 5f
            canvas.drawText(concepto, xActual, yActual, estiloTexto)
            xActual += anchoCol1 + 5f
            canvas.drawText(valor, xActual, yActual, estiloTextoBold)

            yActual += 18f
            index++
        }

        yActual += 10f
        return yActual
    }

    private fun nuevaPaginaInfo(numeroPagina: Int) =
        PdfDocument.PageInfo.Builder(anchoPagina, altoPagina, numeroPagina).create()

    companion object {
        internal fun partirLineasPorAncho(
            texto: String,
            anchoMaximo: Float,
            medir: (String) -> Float
        ): List<String> {
            val limpio = texto.trim()
            if (limpio.isEmpty() || anchoMaximo <= 0f || medir(limpio) <= anchoMaximo) {
                return listOf(limpio)
            }
            val palabras = limpio.split(Regex("\\s+"))
            val lineas = mutableListOf<String>()
            var actual = StringBuilder()
            for (palabra in palabras) {
                val candidato = if (actual.isEmpty()) palabra else "$actual $palabra"
                if (medir(candidato) <= anchoMaximo) {
                    actual.clear()
                    actual.append(candidato)
                } else {
                    if (actual.isNotEmpty()) {
                        lineas += actual.toString()
                        actual.clear()
                    }
                    if (medir(palabra) <= anchoMaximo) {
                        actual.append(palabra)
                    } else {
                        var trozo = StringBuilder()
                        for (c in palabra) {
                            val cand = trozo.toString() + c
                            if (medir(cand) > anchoMaximo && trozo.isNotEmpty()) {
                                lineas += trozo.toString()
                                trozo = StringBuilder()
                            }
                            trozo.append(c)
                        }
                        actual = trozo
                    }
                }
            }
            if (actual.isNotEmpty()) lineas += actual.toString()
            return if (lineas.isEmpty()) listOf(limpio) else lineas
        }
    }
}
