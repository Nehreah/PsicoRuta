package com.renea.psicologiauv.mapa

import com.renea.psicologiauv.model.AsignaturaHorario
import java.io.Reader
import java.text.Normalizer
import java.util.Calendar
import java.util.PriorityQueue
import java.util.TimeZone
import kotlin.math.*

internal data class Punto(val x: Double, val y: Double) {
    fun distancia(p: Punto) = hypot(x - p.x, y - p.y)
    companion object {
        fun gps(lat: Double, lon: Double) = Punto((lon + 76.538) * 111120, (3.381 - lat) * 110580)
    }
}

internal fun codigo(espacio: String): String? =
    Regex("^([A-Z])\\s*-?\\s*(\\d+)(?=\\s|-|$)").find(espacio.trim().uppercase())
        ?.let { it.groupValues[1] + it.groupValues[2] }

private fun clave(s: String) = Normalizer.normalize(s.uppercase(), Normalizer.Form.NFD)
    .replace(Regex("[^A-Z0-9]"), "")

internal data class Edificio(val id: String, val nombre: String, val nodo: Int, val forma: List<Punto>) {
    val centro = Punto(forma.map { it.x }.average(), forma.map { it.y }.average())
    val indice = clave(nombre)
}

internal data class Entrada(val nombre: String, val nodo: Int)
internal data class Tramo(val a: Int, val b: Int, val servicio: Boolean)
internal data class Ruta(val puntos: List<Punto>, val metros: Int, val servicio: Boolean, val costeMm: Long = metros * 1000L)

internal class Campus(archivo: Reader) {
    val edificios = linkedMapOf<String, Edificio>()
    val puertas = mutableListOf<Entrada>()
    val puntos = mutableListOf<Punto>()
    val tramos = mutableListOf<Tramo>()
    val lagos = mutableListOf<List<Punto>>()
    var limite = emptyList<Punto>()
        private set
    private val vecinos: Array<MutableList<Int>>

    init {
        fun forma(s: String) = s.split(' ').map {
            Punto(it.substringBefore(',').toDouble(), it.substringAfter(',').toDouble())
        }
        archivo.forEachLine { linea ->
            val f = linea.split('\t')
            when (f.first()) {
                "C" -> limite = forma(f[1])
                "L" -> lagos.add(forma(f[1]))
                "P" -> puntos.add(Punto(f[1].toDouble(), f[2].toDouble()))
                "R" -> tramos.add(Tramo(f[1].toInt(), f[2].toInt(), f[3] == "1"))
                "G" -> puertas.add(Entrada(f[1], f[2].toInt()))
                "B" -> edificios[f[1]] = Edificio(f[1], f[2], f[3].toInt(), forma(f[4]))
            }
        }
        require(limite.size > 3 && puertas.isNotEmpty() && edificios.isNotEmpty())
        vecinos = Array(puntos.size) { mutableListOf() }
        require(puertas.size == 5 && puntos.size == 2333 && tramos.size == 2391 && edificios.size == 70)
        tramos.forEach { (a, b) ->
            if (a !in nodosEnRevision && b !in nodosEnRevision) {
                vecinos[a].add(b)
                vecinos[b].add(a)
            }
        }
        require(edificios.values.all { it.nodo in puntos.indices } && puertas.all { it.nodo in puntos.indices })
    }

    fun buscar(texto: String): List<Edificio> {
        val q = clave(texto)
        if (q.isEmpty()) return edificios.values.toList()
        val exacto = codigo(texto)
        return edificios.values.filter { it.id == exacto || it.id.startsWith(q) || q in it.indice }
            .sortedBy { when {
                it.id == exacto || it.id == q -> 0
                it.indice == q -> 1
                it.id.startsWith(q) -> 2
                it.indice.startsWith(q) -> 3
                else -> 4
            } }
    }

    fun dentro(p: Punto): Boolean {
        var interior = false
        for (i in 1 until limite.size) {
            val a = limite[i - 1]
            val b = limite[i]
            if ((a.y > p.y) != (b.y > p.y) &&
                p.x < (b.x - a.x) * (p.y - a.y) / (b.y - a.y) + a.x) interior = !interior
        }
        return interior
    }

    private val servicios by lazy {
        tramos.filter { it.servicio }.flatMap { listOf(it.a to it.b, it.b to it.a) }.toSet()
    }

    // La cota conserva la admisibilidad al redondear a milímetros.
    private val escala by lazy {
        tramos.minOf { t ->
            val mm = puntos[t.a].distancia(puntos[t.b]) * 1000
            mm.roundToLong() / mm
        }.coerceAtMost(1.0) * .999999
    }
    private data class Paso(val id: Int, val coste: Long, val prioridad: Double)

    fun ruta(inicio: Int, fin: Int, preferirSenderos: Boolean = true, cancelar: () -> Boolean = { false }): Ruta? {
        if (inicio !in puntos.indices || fin !in puntos.indices ||
            inicio in nodosEnRevision || fin in nodosEnRevision) return null
        val coste = LongArray(puntos.size) { Long.MAX_VALUE }
        val previo = IntArray(puntos.size) { -1 }
        val cola = PriorityQueue<Paso>(compareBy<Paso> { it.prioridad }.thenBy { it.id })
        coste[inicio] = 0L
        cola.add(Paso(inicio, 0L, 0.0))
        while (cola.isNotEmpty()) {
            if (cancelar()) return null
            val actual = cola.remove()
            val u = actual.id
            if (actual.coste != coste[u]) continue
            if (u == fin) {
                val ids = generateSequence(fin) { previo[it].takeIf { k -> k >= 0 } }.toList().reversed()
                val linea = ids.map { puntos[it] }
                val metros = linea.zipWithNext { a,b -> a.distancia(b) }.sum().roundToInt()
                return Ruta(linea, metros, ids.zipWithNext().any { it in servicios }, actual.coste)
            }
            for (v in vecinos[u]) {
                val factor = if (preferirSenderos && (u to v) in servicios) 1.8 else 1.0
                val nuevo = coste[u] + (puntos[u].distancia(puntos[v]) * factor * 1000).roundToLong()
                if (nuevo >= coste[v]) continue
                coste[v] = nuevo
                previo[v] = u
                cola.add(Paso(v, nuevo, nuevo + puntos[v].distancia(puntos[fin]) * 1000 * escala))
            }
        }
        return null
    }

    fun aviso(e: Edificio, ruta: Ruta): String = buildList {
        if (e.id in enRevision) add("Código en revisión.")
        if (ruta.servicio) add("Incluye vías de servicio. Verifica el paso peatonal.")
        val otros = edificios.values.filter { it.id != e.id && it.nodo == e.nodo }
        if (otros.isNotEmpty()) add("Comparte el punto final con " + otros.joinToString { it.id } + ".")
        if (e.id in finalesLejanos) add("El final queda a más de 12 m del contorno.")
        add("Ruta orientativa hasta las inmediaciones. Comprueba el acceso.")
    }.joinToString(" ")

    companion object {
        // Resultados de tools/verificar_melendez.py, fijados a la huella del TSV.
        const val SHA = "a810f9ae5cfba15c999d6514f003a0eb0e2093f62b10a0239a3f10a70c0d3b79"
        val nodosEnRevision = setOf(2187, 2188)
        val enRevision = setOf("A2", "C7")
        val finalesLejanos = setOf("A7","B17","B18","B19","B20","C7","C9","D16",
            "E9","E28","E29","E32","E44","E46","E50","E52")
    }
}

internal data class Cita(val clase: AsignaturaHorario, val inicio: Long, val minutos: Int) {
    val clave get() = "$inicio|${clase.codigo}|${clase.grupo}|${clase.espacio}"
    val previa get() = minutos in 1..30
}

internal fun proximas(horario: List<AsignaturaHorario>, ahora: Long): List<Cita> {
    val reloj = Calendar.getInstance(TimeZone.getTimeZone("America/Bogota")).apply { timeInMillis = ahora }
    val dias = listOf("DOM","LUN","MAR","MIE","JUE","VIE","SAB")
    return horario.mapNotNull { s ->
        val dia = dias.indexOf(s.diaClase)
        if (dia < 0 || s.horaInicio !in 0..23 || s.horaFin !in (s.horaInicio + 1)..24) return@mapNotNull null
        val fecha = (reloj.clone() as Calendar).apply {
            add(Calendar.DAY_OF_MONTH, (dia - (get(Calendar.DAY_OF_WEEK) - 1) + 7) % 7)
            set(Calendar.HOUR_OF_DAY, s.horaInicio)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= ahora) add(Calendar.DAY_OF_MONTH, 7)
        }
        Cita(s, fecha.timeInMillis, ((fecha.timeInMillis - ahora + 59999) / 60000).toInt())
    }.distinctBy { it.clave + "|" + it.clase.nombreAsignatura }.sortedBy { it.inicio }
}


internal fun enCurso(horario: List<AsignaturaHorario>, ahora: Long): List<AsignaturaHorario> {
    val reloj = Calendar.getInstance(TimeZone.getTimeZone("America/Bogota")).apply { timeInMillis = ahora }
    val dia = listOf("DOM","LUN","MAR","MIE","JUE","VIE","SAB")[reloj.get(Calendar.DAY_OF_WEEK) - 1]
    val hora = reloj.get(Calendar.HOUR_OF_DAY)
    return horario.filter { it.diaClase == dia && it.horaInicio in 0..23 && it.horaFin in 1..24 &&
        hora in it.horaInicio until it.horaFin }.distinct()
}
