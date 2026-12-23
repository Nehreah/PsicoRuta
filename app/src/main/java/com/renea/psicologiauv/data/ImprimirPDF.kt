package com.renea.psicologiauv.data

import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.renea.psicologiauv.model.Asignatura
import com.renea.psicologiauv.model.Estudiante
import com.renea.psicologiauv.model.ProgramaM

internal class ImprimirPDF(private val descargas: Descargas) {

    private val anchoPagina = 595
    private val altoPagina = 842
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
        val pdf = PdfDocument()
        try {
            Informe(pdf).dibujar(programa, estudiante)
            return pdf
        } catch (error: Throwable) {
            pdf.close()
            throw error
        }
    }

    private inner class Informe(val pdf: PdfDocument) {
        private val tinta = 0xFF112C45.toInt()
        private val gris = 0xFF496174.toInt()
        private val azul = 0xFF126393.toInt()
        private val verde = 0xFF096955.toInt()
        private val claro = 0xFFF0F5F9.toInt()
        private val borde = 0xFFDCE6EF.toInt()
        private val pintura = Paint(Paint.ANTI_ALIAS_FLAG)
        private var numero = 0
        private lateinit var pagina: PdfDocument.Page
        private val canvas get() = pagina.canvas
        private var y = 0f
        private val fin = 784f

        private fun fuente(tam: Float, negrita: Boolean = false): Paint = pintura.apply {
            textSize = tam
            isFakeBoldText = negrita
        }

        private fun texto(s: String, x: Float, base: Float, tam: Float = 10f,
                          color: Int = tinta, bold: Boolean = false, derecha: Boolean = false) {
            val p = fuente(tam, bold)
            p.color = color
            canvas.drawText(s, if (derecha) x - p.measureText(s) else x, base, p)
        }

        private fun fondo(x: Float, top: Float, ancho: Float, alto: Float, color: Int, radio: Float = 0f) {
            pintura.color = color
            canvas.drawRoundRect(x, top, x + ancho, top + alto, radio, radio, pintura)
        }

        private fun lineas(s: String, ancho: Float, tam: Float) =
            partirLineasPorAncho(s, ancho) { fuente(tam).measureText(it) }

        private fun nueva(seccion: String) {
            if (numero > 0) pdf.finishPage(pagina)
            pagina = pdf.startPage(nuevaPaginaInfo(++numero))
            fondo(40f, 33f, 5f, 13f, azul, 2f)
            texto("PsicoRuta", 52f, 44f, 12f, tinta, true)
            texto(seccion, 555f, 44f, 9f, azul, true, true)
            fondo(40f, 797f, 515f, 0.7f, borde)
            texto("Informe académico   /   Uso informativo", 40f, 815f, 9f, gris)
            texto("Página $numero", 555f, 815f, 9f, gris, true, true)
            y = 66f
        }

        // Cada columna conserva su ancho. Si una fila no cabe, se repiten título y encabezados.
        private fun tabla(titulo: String, subtitulo: String, cab: List<String>, anchos: List<Int>,
                          filas: List<List<String>>, seccion: String = "RESUMEN ACADÉMICO") {
            fun fila(celdas: List<String>, encabezado: Boolean, soloMedir: Boolean = false): Float {
                val bloques = celdas.mapIndexed { i, s -> lineas(s, anchos[i] - 18f, 10f) }
                val alto = (if (cab.size == 4) 18f else 20f) + 13f * (bloques.maxOf { it.size } - 1)
                if (soloMedir) return alto
                if (encabezado) fondo(40f, y, 515f, alto, claro, 4f)
                else fondo(40f, y + alto - 0.5f, 515f, 0.5f, borde)
                var x = 40f
                bloques.forEachIndexed { i, bloque ->
                    val derecha = i == bloques.lastIndex
                    val pos = if (derecha) x + anchos[i] - 9f else x + 9f
                    val color = when {
                        encabezado -> gris
                        celdas[i] == "En curso" -> azul
                        celdas[i] == "Pendiente" -> 0xFF89500D.toInt()
                        else -> tinta
                    }
                    bloque.forEachIndexed { j, s ->
                        texto(s, pos, y + (if (cab.size == 4) 12f else 13.5f) + j * 13f, if (encabezado) 9f else 10f,
                            color, encabezado || derecha, derecha)
                    }
                    x += anchos[i]
                }
                y += alto
                return alto
            }
            fun cabecera(cont: Boolean) {
                texto(if (cont) "$titulo  ·  continuación" else titulo, 40f, y + 13f, 14f, tinta, true)
                texto(subtitulo, 555f, y + 13f, 10f, azul, true, true)
                y += 22f
                fila(cab, true)
            }
            val alturas = filas.map { fila(it, false, true) }
            val total = 42f + alturas.sum()
            if (y + minOf(total, 42f + alturas.take(2).sum()) > fin ||
                (total <= fin - 66f && y + total > fin)) nueva(seccion)
            cabecera(false)
            filas.forEachIndexed { i, celdas ->
                if (y + alturas[i] > fin) {
                    nueva(seccion)
                    cabecera(true)
                }
                fila(celdas, false)
            }
            y += if (cab.size == 4) 14f else 19f
        }

        fun dibujar(p: ProgramaM, e: Estudiante) {
            nueva("RESUMEN ACADÉMICO")
            try {
                val r = p.resumenAvance()
                val estado = proyectarPracticas(p)
                texto("Avance académico", 40f, 85f, 24f, tinta, true)
                val codigo = e.codigo.takeIf { it > 0 }?.toString() ?: "Sin código"
                y = 107f
                val identidad = listOf("${e.nombre}   ·   $codigo",
                    "${p.nombre} (${p.codigo})   /   Línea profesional: ${e.linea}")
                identidad.forEachIndexed { i, dato ->
                    lineas(dato, 515f, 11f).forEach {
                        texto(it, 40f, y, 11f, if (i == 0) tinta else gris)
                        y += 15f
                    }
                }
                y += 3f
                val cifras = listOf("Avance de carrera" to "%.1f%%".format(r.porcentajeCarrera),
                    "Créditos aprobados" to "${r.creditosAprobados} / ${r.creditosCarrera}",
                    "Créditos faltantes" to r.creditosFaltantes.toString(),
                    "Promedio general" to if (r.promedioGeneral > 0) "%.2f".format(r.promedioGeneral) else "—")
                cifras.forEachIndexed { i, (etiqueta, valor) ->
                    val x = 40f + i * 133f
                    texto(etiqueta, x, y + 10f, 9.5f, gris)
                    texto(valor, x, y + 33f, 18f, tinta, true)
                }
                fondo(40f, y + 43f, 515f, 4f, borde, 2f)
                val avance = r.porcentajeCarrera.toFloat().coerceIn(0f, 100f)
                if (avance > 0f) fondo(40f, y + 43f, 515f * avance / 100f, 4f, azul, 2f)
                y += 62f
                val detalle = lineas(estado.detalle, 481f, 10f)
                val alto = 48f + detalle.size * 13f
                val acento = when {
                    estado.mostrarGrado || p.requisitosInicioPracticasCompletos() -> verde
                    estado.titulo.startsWith("Candidato") -> azul
                    else -> 0xFF89500D.toInt()
                }
                fondo(40f, y, 515f, alto, claro, 7f)
                fondo(40f, y + 8f, 3f, alto - 16f, acento, 2f)
                texto("PRÁCTICAS PROFESIONALES", 55f, y + 15f, 8f, acento, true)
                texto(estado.titulo, 55f, y + 33f, 14f, tinta, true)
                detalle.forEachIndexed { i, s -> texto(s, 55f, y + 48f + i * 13f, 10f, gris) }
                y += alto + 16f

                val materias = e.asignaturas
                fun nota(a: Asignatura?) = when {
                    a == null -> "Pendiente"
                    a in estado.enCurso -> "En curso"
                    a.sinNota() -> "Pendiente"
                    else -> a.textoNota()
                }
                fun registro(a: Asignatura?, nombre: String) = listOf(a?.nombre ?: nombre, nota(a))
                fun buscar(c: String) = materias.find { it.codigo.trim() == c }
                val columnas = listOf("Asignatura o requisito", "Nota o estado")
                val ancho = listOf(405, 110)
                if (estado.mostrarGrado) {
                    val filas = practicasSupervisadas.mapIndexed { i, c ->
                        registro(buscar(c), "Práctica profesional supervisada ${i + 1}")
                    } + (1..2).map { nivel ->
                        val opciones = materias.filter { it.nivelIdiomaReal() == nivel }
                        registro(opciones.firstOrNull { it.aprobo() } ?: opciones.firstOrNull { it in estado.enCurso }
                            ?: opciones.firstOrNull { !it.sinNota() } ?: opciones.firstOrNull(), "Idiomas $nivel")
                    } + listOf(listOf("Créditos complementarios", "${p.creditosComplementariosAprobados()} / ${p.creditosComplementarios}"))
                    tabla("Requisitos de grado", "Estado actual", columnas, ancho, filas)
                } else {
                    val filas = mutableListOf<List<String>>()
                    listOf("402203M", "402204M", "402212M", "402221M").forEach { filas.add(registro(buscar(it), it)) }
                    val linea = materias.filter { it.lineaProfesional == e.linea && e.linea !in listOf("No", "Ninguna", "") }
                    if (linea.isEmpty()) filas.add(listOf("Elegir línea profesional", "Pendiente"))
                    else linea.sortedBy { it.semestre }.take(3).forEach { filas.add(registro(it, it.nombre)) }
                    val avances = p.avanceLineasProfundizacion()
                    listOf("Social", "Organizacional", "Educativa", "Clínica/NeuroClínica").forEach { grupo ->
                        val opciones = grupo.split("/")
                        if (e.linea !in opciones) {
                            val a = materias.find { it.nombre == avances[grupo]?.asignatura && it.aprobo() }
                                ?: estado.enCurso.find { it.lineaProfesional in opciones }
                            filas.add(registro(a, "Una asignatura de $grupo"))
                        }
                    }
                    filas.add(listOf("Créditos de profesionalización (mínimo 27)", "${p.creditosDeProfesionalizacion()} aprobados"))
                    tabla("Requisitos de prácticas", if (p.nivelesCompletosLineaSeleccionada()) "Línea completa"
                        else "Línea pendiente", columnas, ancho, filas)
                }
                val comp = materias.filter { it.componente.equals("Electiva complementaria", true) }
                val prof = listOf(buscar("402197M")) + p.electivasProfesionalesIIaIV()
                val electivas = comp.take(2) + prof.take(4)
                val creditos = electivas.filterNotNull().filter { it.aprobo() }.sumOf { it.creditos }
                val cantidad = p.estadosElectivasPensum().count { it }
                val filas = (0..5).map { i ->
                    val a = if (i < 2) comp.getOrNull(i) else prof.getOrNull(i - 2)
                    val tipo = if (i < 2) "Complementaria ${i + 1}" else "Profesional ${i - 1}"
                    listOf(tipo, a?.takeIf { !it.sinNota() || it in estado.enCurso }?.nombre ?: "—", nota(a))
                }
                tabla("Electivas", "$cantidad de 6 aprobadas   ·   $creditos créditos",
                    listOf("Tipo", "Asignatura", "Nota o estado"), listOf(119, 296, 100), filas)
                if (!estado.mostrarGrado && y < fin)
                    texto("Para iniciar prácticas se requieren al menos cuatro electivas aprobadas.", 40f, y - 5f, 9.5f, gris)

                val historial = materias.filter { !it.sinNota() && it.semestre >= 0 && it.semestre != 99 && !it.esIdioma() }
                    .groupBy { it.semestre }.toSortedMap()
                val seccion = "TRAYECTORIA ACADÉMICA"
                if (estado.enCurso.isNotEmpty() || historial.isNotEmpty()) nueva(seccion)
                fun cursos(titulo: String, dato: String, lista: List<Asignatura>, actual: Boolean) {
                    tabla(titulo, dato, listOf("Código", "Asignatura", "Créditos", if (actual) "Estado" else "Nota"),
                        listOf(80, 296, 62, 77), lista.map {
                            listOf(it.codigo, it.nombre, it.creditos.toString(), if (actual) "En curso" else it.textoNota())
                        }, seccion)
                }
                if (estado.enCurso.isNotEmpty()) cursos("Matrícula vigente",
                    "${estado.enCurso.size} en curso", estado.enCurso, true)
                historial.entries.reversed().forEach { (semestre, lista) ->
                    val promedio = p.promedioSemestre(semestre)
                    cursos(if (semestre == 0) "Actividades complementarias" else "Semestre $semestre",
                        if (promedio > 0f) "Promedio   %.2f".format(promedio) else "", lista, false)
                }
                if (historial.isEmpty()) {
                    if (y > fin - 24f) nueva(seccion)
                    texto("Todavía no hay asignaturas con nota registrada por semestre.", 40f, y + 12f, 10f, gris)
                }
            } finally {
                pdf.finishPage(pagina)
            }
        }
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
