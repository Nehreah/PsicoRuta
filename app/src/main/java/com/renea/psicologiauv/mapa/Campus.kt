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
internal data class Ruta(val puntos: List<Punto>, val metros: Int, val servicio: Boolean)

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
        tramos.forEach { (a, b) -> vecinos[a].add(b); vecinos[b].add(a) }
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

    fun cercano(p: Punto) = puntos.indices.minByOrNull { puntos[it].distancia(p) }
        ?.takeIf { dentro(p) && puntos[it].distancia(p) <= 45 }

    private val servicios by lazy {
        tramos.filter { it.servicio }.flatMap { listOf(it.a to it.b, it.b to it.a) }.toSet()
    }

    // A* con distancia euclídea admisible. Se penalizan las vías de servicio.
    fun ruta(inicio: Int, fin: Int): Ruta? {
        if (inicio !in puntos.indices || fin !in puntos.indices) return null
        val coste = DoubleArray(puntos.size) { Double.POSITIVE_INFINITY }
        val previo = IntArray(puntos.size) { -1 }
        val visitado = BooleanArray(puntos.size)
        val cola = PriorityQueue<Pair<Int, Double>>(compareBy { it.second })
        coste[inicio] = 0.0
        cola.add(inicio to 0.0)
        while (cola.isNotEmpty()) {
            val u = cola.remove().first
            if (visitado[u]) continue
            visitado[u] = true
            if (u == fin) {
                val ids = generateSequence(fin) { previo[it].takeIf { k -> k >= 0 } }.toList().reversed()
                val linea = ids.map { puntos[it] }
                val metros = linea.zipWithNext { a,b -> a.distancia(b) }.sum().roundToInt()
                return Ruta(linea, metros, ids.zipWithNext().any { it in servicios })
            }
            for (v in vecinos[u]) {
                val nuevo = coste[u] + puntos[u].distancia(puntos[v]) *
                    (if ((u to v) in servicios) 1.8 else 1.0)
                if (nuevo >= coste[v]) continue
                coste[v] = nuevo
                previo[v] = u
                cola.add(v to nuevo + puntos[v].distancia(puntos[fin]))
            }
        }
        return null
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
    }.sortedBy { it.inicio }
}
