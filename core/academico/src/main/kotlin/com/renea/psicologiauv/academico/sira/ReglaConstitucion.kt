package com.renea.psicologiauv.academico.sira

import com.renea.psicologiauv.model.*
import kotlinx.serialization.Serializable
import java.text.Normalizer

@Serializable
data class AsignaturaConstitucionCatalogo(val nombre: String, val codigo: String)

/** Las equivalencias confirmadas son independientes de las electivas complementarias. */
object ReglaConstitucion {
    const val CODIGO_BASE = "403063M"
    val catalogoBase = listOf(AsignaturaConstitucionCatalogo("Constitución Política", CODIGO_BASE))
    private val titulo = Regex("""\bCONSTITUCION\s+POLITICA\b""")
    fun esNombre(nombre: String): Boolean = titulo.containsMatchIn(
        Normalizer.normalize(nombre, Normalizer.Form.NFD).replace(Regex("""\p{M}+"""), "").uppercase())
    fun clave(codigo: String): String = codigo.trim().uppercase()
    fun esReservada(codigo: String, nombre: String, catalogo: List<AsignaturaConstitucionCatalogo> = catalogoBase): Boolean =
        esNombre(nombre) || clave(codigo) == CODIGO_BASE || catalogo.any { clave(it.codigo) == clave(codigo) }

    data class Deteccion(val confirmadas: Map<String, String>, val otras: Map<String, String>) {
        val codigos: Set<String> get() = confirmadas.keys + otras.keys
    }

    fun detectar(texto: String, estudiante: Estudiante, catalogo: List<AsignaturaConstitucionCatalogo>): Deteccion {
        val confirmadas = (catalogo + catalogoBase).filter { it.codigo.isNotBlank() }
            .distinctBy { clave(it.codigo) }.associate { clave(it.codigo) to it.nombre }.toMutableMap()
        // Un código real de una equivalencia ya sincronizada sigue reservado en respaldos anteriores.
        estudiante.asignaturas.filter { it.codigo.isNotBlank() && esNombre(it.nombre) &&
            it.componente.equals("Obligatoria de ley", true) }.forEach { confirmadas.putIfAbsent(clave(it.codigo), it.nombre) }
        val otras = linkedMapOf<String, String>()
        for (m in estudiante.asignaturas) if (esNombre(m.nombre) && m.codigo.isNotBlank() && clave(m.codigo) !in confirmadas)
            otras[clave(m.codigo)] = m.nombre
        for (codigo in AnalizadorNotas.codigosDeAsignatura(texto)) {
            if (codigo in confirmadas) continue
            val nombre = AnalizadorNotas.nombreAsignatura(texto, codigo) ?: continue
            if (esNombre(nombre)) otras[codigo] = nombre
        }
        return Deteccion(confirmadas, otras)
    }

    /** Restituye las dos plazas originales sin descartar calificaciones ya guardadas. */
    fun liberarComplementarias(estudiante: Estudiante, deteccion: Deteccion): Estudiante {
        var posicion = 0
        val recuperadas = mutableListOf<Asignatura>()
        val materias = estudiante.asignaturas.map { m ->
            if (!m.componente.equals("Electiva complementaria", true)) m else {
                val i = posicion++
                if (i !in 0..1 || (clave(m.codigo) !in deteccion.codigos && !esNombre(m.nombre))) m else {
                    recuperadas.add(m.copy(componente = "Extracurricular", area = "Extracurricular", complementaria = false))
                    m.copy(nombre = if (i == 0) "I. Electiva complementaria" else "II. Electiva complementaria",
                        codigo = (i + 1).toString(), semestre = if (i == 0) 2 else 4,
                        creditos = 3, nota = 0f, notaEspecial = null, grupo = "", nivelIdioma = null,
                        complementaria = false, area = "Fundamentación Disciplinar e Interdisciplinar")
                }
            }
        }
        return estudiante.copy(asignaturas = materias + recuperadas)
    }

    fun aplicar(estudiante: Estudiante, texto: String, deteccion: Deteccion,
                notas: Map<String, NotaImportada>, presentes: Collection<String>,
                grupos: Map<String, String>, periodos: Map<String, Int>, creditos: Map<String, Int>): Estudiante {
        val materias = estudiante.asignaturas.toMutableList()
        val vigentes = AnalizadorNotas.extraerMatriculaVigente(texto).orEmpty()
        val previas = materias.filter { clave(it.codigo) in deteccion.confirmadas }
        val plaza = previas.firstOrNull { it.componente.equals("Obligatoria de ley", true) }
        val candidatos = deteccion.confirmadas.keys.filter { it in notas || it in presentes }
        val guardadas = previas.filter { !it.sinNota() || it.grupo.isNotBlank() }
        fun actualizar(codigo: String, nombre: String, anterior: Asignatura?, obligatoria: Boolean): Asignatura {
            val nota = notas[codigo]
            val base = Asignatura(AnalizadorNotas.nombreAsignatura(texto, codigo)?.takeIf { esNombre(it) } ?: nombre,
                codigo, periodos[codigo] ?: anterior?.semestre ?: if (obligatoria) 3 else -1,
                creditos[codigo] ?: AnalizadorNotas.creditosAsignatura(texto, codigo) ?: anterior?.creditos ?: if (obligatoria) 3 else 0,
                "No", if (obligatoria) "Obligatoria de ley" else "Extracurricular",
                if (obligatoria) "Fundamentación Disciplinar e Interdisciplinar" else "Extracurricular",
                grupo = if (codigo in vigentes) vigentes[codigo].orEmpty() else if (nota == null) grupos[codigo] ?: anterior?.grupo.orEmpty() else "")
            return when (nota) {
                is NotaImportada.Numerica -> base.cambiarNota(nota.valor)
                is NotaImportada.Especial -> base.cambiarNotaEspecial(nota.marca)
                null -> if (anterior != null && codigo !in vigentes) base.copy(nota = anterior.nota, notaEspecial = anterior.notaEspecial) else base
            }
        }
        val posibles = (candidatos + guardadas.map { clave(it.codigo) }).distinct().map { codigo ->
            actualizar(codigo, deteccion.confirmadas.getValue(codigo),
                previas.filter { clave(it.codigo) == codigo }.maxWithOrNull(compareBy<Asignatura> { it.aprobo() }.thenBy { !it.sinNota() })
                    ?: plaza, true)
        }
        // Una única plaza: aprobación primero y periodo más reciente como desempate.
        val elegida = posibles.maxWithOrNull(compareBy<Asignatura> { if (it.aprobo()) 2 else if (it.sinNota()) 1 else 0 }
            .thenBy { it.semestre }.thenBy { it.nota })
        if (elegida != null) {
            val indice = materias.indexOfFirst { it in previas }.let { if (it < 0) materias.size else it }
            materias.removeAll(previas.toSet())
            materias.add(indice.coerceAtMost(materias.size), elegida)
        }
        // Coincidencia solo por título: no presumir equivalencia académica. Conservar la materia.
        for ((codigo, nombre) in deteccion.otras) {
            val anterior = materias.firstOrNull { clave(it.codigo) == codigo }
            if (codigo !in notas && codigo !in presentes && anterior == null) continue
            val materia = actualizar(codigo, nombre, anterior, false)
            materias.removeAll { clave(it.codigo) == codigo }
            materias.add(materia)
        }
        return estudiante.copy(asignaturas = materias)
    }
}
