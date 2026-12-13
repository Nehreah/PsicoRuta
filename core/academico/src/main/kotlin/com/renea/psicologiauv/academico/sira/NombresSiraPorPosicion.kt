package com.renea.psicologiauv.academico.sira

import kotlin.math.abs

/** Caracteres y coordenadas visuales de PDFBox, en puntos del PDF. */
data class GlifoSira(val texto: String, val x: Float, val y: Float, val ancho: Float)

/** Reconstruye la columna ASIGNATURA, sin incorporar texto de otras columnas. */
object NombresSiraPorPosicion {
    data class Fila(val codigo: String, val nombre: String)
    private data class Linea(val y: Float, val glifos: List<GlifoSira>)
    private data class Columnas(val y: Float, val codigo: Float, val grupo: Float, val nombre: Float, val tm: Float)
    private val codigo = Regex("""\d{5,7}[A-Za-z]""")
    // Formato del tabulado real: código, grupo, sede, nombre, TM, FUN, COM, CRD, CAL.
    // Se limita a la misma línea; la geometría aporta el nombre completo.
    private val filaTexto = Regex(
        """(?m)^(\h*(\d{5,7}[A-Za-z])\h+\d{1,2}\h+\d{2}\h+)([^\r\n]+?)(\h+(?:\d{2}\h+)?[A-Z]{1,3}(?:\h+[A-Z]{2}(?:\h+[A-Z]{2,4})?)?\h+\d{1,2}(?:\h+(?:[0-5][.,]\d{1,2}|C\.U|E\.?X|A\.P))?\h*(?=$|\h+\d{4}-\d{2}-\d{2}|\h+CANCELACI))"""
    )
    private fun lineas(glifos: List<GlifoSira>): List<Linea> {
        val grupos = mutableListOf<MutableList<GlifoSira>>()
        for (g in glifos.filter { it.texto.isNotBlank() }.sortedBy { it.y }) {
            val actual = grupos.lastOrNull()
            if (actual != null && abs(g.y - actual.first().y) <= 1.5f) actual.add(g)
            else grupos.add(mutableListOf(g))
        }
        return grupos.map { Linea(it.first().y, it.sortedBy { g -> g.x }) }
    }
    private fun unir(glifos: List<GlifoSira>): String = buildString {
        var fin: Float? = null
        for (g in glifos.sortedBy { it.x }) {
            // Los espacios explícitos se omiten de la lista, pero su ancho se recupera aquí.
            if (fin != null && g.x - fin > 1.3f && isNotEmpty() && last() != ' ') append(' ')
            append(g.texto)
            fin = maxOf(fin ?: g.x, g.x + g.ancho)
        }
    }.trim()
    private fun columnas(linea: Linea): Columnas? {
        val grupos = mutableListOf<MutableList<GlifoSira>>()
        for (g in linea.glifos) {
            val prev = grupos.lastOrNull()?.lastOrNull()
            if (prev != null && g.x - prev.x - prev.ancho <= 1.3f) grupos.last().add(g)
            else grupos.add(mutableListOf(g))
        }
        val palabras = grupos.associate { unir(it).uppercase() to it.first().x }
        val c = palabras["CÓDIGO"] ?: palabras["CODIGO"] ?: return null
        val gr = palabras["GR"] ?: return null
        val n = palabras["ASIGNATURA"] ?: return null
        val tm = palabras["TM"] ?: return null
        return if (c < gr && gr < n && n < tm) Columnas(linea.y, c, gr, n, tm) else null
    }

    fun extraerPagina(glifos: List<GlifoSira>): List<Fila> {
        val lineas = lineas(glifos)
        val cabeceras = lineas.mapNotNull(::columnas)
        if (cabeceras.isEmpty()) return emptyList()
        fun columnasEn(y: Float) = cabeceras.lastOrNull { it.y < y } ?: cabeceras.first()
        val anclas = lineas.mapNotNull { l ->
            val c = columnasEn(l.y)
            val izq = unir(l.glifos.filter { it.x >= c.codigo - 3 && it.x < c.grupo - 3 })
            if (codigo.matches(izq)) Triple(l.y, izq.uppercase(), c) else null
        }
        val fragmentos = anclas.map { mutableListOf<String>() }
        for (l in lineas) {
            val i = anclas.indices.minByOrNull { abs(anclas[it].first - l.y) } ?: continue
            val (y, _, c) = anclas[i]
            if (abs(y - l.y) > 10f) continue
            val nombre = unir(l.glifos.filter { it.x >= c.nombre - 3 && it.x < c.tm - 3 })
            if (nombre.isNotBlank() && nombre.any { it.isLetter() } &&
                !nombre.equals("ASIGNATURA", true)) fragmentos[i].add(nombre)
        }
        return anclas.mapIndexedNotNull { i, a ->
            fragmentos[i].joinToString(" ").takeIf { it.isNotBlank() }?.let { Fila(a.second, it) }
        }
    }

    /** Reemplaza solo el nombre; conserva las columnas originales y la secuencia de periodos. */
    fun corregirTexto(texto: String, filas: List<Fila>): String {
        val porCodigo = filas.groupBy { it.codigo }
        val coincidencias = filaTexto.findAll(texto).toList()
        val cantidades = coincidencias.groupingBy { it.groupValues[2].uppercase() }.eachCount()
        val indices = mutableMapOf<String, Int>()
        return filaTexto.replace(texto) { m ->
            val c = m.groupValues[2].uppercase()
            val nombres = porCodigo[c]
            val i = indices.getOrDefault(c, 0)
            indices[c] = i + 1
            // No asignar el nombre de otra tentativa si falta alguna fila en la lectura.
            if (nombres == null || nombres.size != cantidades[c]) m.value
            else m.groupValues[1] + nombres[i].nombre + m.groupValues[4]
        }
    }
}
