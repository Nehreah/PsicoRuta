package com.renea.psicologiauv.academico.sira

import com.renea.psicologiauv.model.*
import kotlinx.serialization.Serializable
import java.text.Normalizer

@Serializable
data class AsignaturaInglesCatalogo(val nombre: String, val codigo: String, val nivel: Int, val creditos: Int)

object ReglaIngles {
    private val romanos = listOf("I", "II", "III", "IV")
    val codigosBase = listOf("204355M", "204357M", "204363M", "204368M")
    val catalogoBase = codigosBase.flatMapIndexed { i, codigo ->
        val nombre = "Inglés Con Fines Generales Y Académicos ${romanos[i]}"
        listOf(AsignaturaInglesCatalogo(nombre, codigo, i + 1, 3),
            AsignaturaInglesCatalogo(nombre, "2040${25+i}C", i + 1, 2))
    }
    private fun sinTildes(nombre: String): String = Normalizer.normalize(nombre, Normalizer.Form.NFD)
        .replace(Regex("""\p{M}+"""), "").uppercase().trim()

    // Solo títulos de cursos de lengua. No clasificar, por ejemplo, "Psicología del lenguaje"
    // ni "Literatura inglesa" por contener una palabra relacionada con idiomas.
    private val tituloIdioma = Regex(
        """^(?:(?:CURSO|NIVEL|TALLER|PROGRAMA)(?:\s+DE)?\s+|(?:LENGUA|IDIOMA)\s+)?(?:INGLES|FRANCES|ALEMAN|ITALIANO|PORTUGUES|JAPONES|MANDARIN|CHINO|COREANO|RUSO|ARABE|HEBREO|CATALAN|ESPERANTO|LENGUA EXTRANJERA|IDIOMA EXTRANJERO|SEGUNDA LENGUA|LENGUAS EXTRANJERAS|IDIOMAS)(?:\b|$)"""
    )
    private val tituloIngles = Regex("""^(?:(?:CURSO|NIVEL|TALLER|PROGRAMA)(?:\s+DE)?\s+|(?:LENGUA|IDIOMA)\s+)?INGLES\b""")
    private val nivelExplicito = Regex("""\b(IV|III|II|I|[1-4])$""")

    fun esCursoDeIdioma(nombre: String): Boolean = tituloIdioma.containsMatchIn(sinTildes(nombre))

    private fun nivelIngles(nombre: String): Int? {
        val normalizado = sinTildes(nombre)
        if (!tituloIngles.containsMatchIn(normalizado)) return null
        return nivelExplicito.find(normalizado)?.groupValues?.get(1)?.let {
            it.toIntOrNull() ?: (romanos.indexOf(it) + 1).takeIf { n -> n > 0 }
        }
    }

    data class Deteccion(val catalogo: List<AsignaturaInglesCatalogo>, val otros: Map<String, String>) {
        val codigos: Set<String> get() = catalogo.map { it.codigo }.toSet() + otros.keys
    }

    /** El catálogo tiene prioridad; los códigos nuevos se reconocen por título y nivel explícito. */
    fun detectar(texto: String, catalogo: List<AsignaturaInglesCatalogo>, estudiante: Estudiante): Deteccion {
        val efectivos = (catalogo + catalogoBase).map { it.copy(codigo = it.codigo.trim().uppercase()) }
            .distinctBy { it.codigo }.toMutableList()
        val otros = linkedMapOf<String, String>()
        val conocidos = efectivos.map { it.codigo }.toMutableSet()
        for (codigo in AnalizadorNotas.codigosDeAsignatura(texto)) {
            if (codigo in conocidos) continue
            val previa = estudiante.asignaturas.firstOrNull { it.codigo.equals(codigo, true) && it.esIdioma() }
            val nombre = AnalizadorNotas.nombreAsignatura(texto, codigo)?.takeIf(::esCursoDeIdioma)
                ?: previa?.nombre ?: continue
            val nivel = nivelIngles(nombre) ?: previa?.nivelIdiomaReal()
            if (nivel != null && nivel in 1..4) {
                efectivos.add(AsignaturaInglesCatalogo(nombre, codigo, nivel,
                    AnalizadorNotas.creditosAsignatura(texto, codigo) ?: previa?.creditos ?: 0))
                conocidos.add(codigo)
            } else otros[codigo] = nombre
        }
        return Deteccion(efectivos, otros)
    }

    /** Una fila visual por código y periodo, sin crear asignaturas académicas. */
    fun historialVisual(texto: String, deteccion: Deteccion, estudiante: Estudiante): List<Asignatura> {
        val bloques = AnalizadorNotas.bloquesPorSemestre(texto)
        if (bloques.isEmpty()) return estudiante.historialIdiomasSira
        val catalogo = deteccion.catalogo.associateBy { it.codigo }
        val anteriores = estudiante.asignaturas.filter { it.esIdioma() }.associateBy { it.codigo.trim().uppercase() }
        val filas = bloques.flatMap { (semestre, bloque) ->
            val codigos = AnalizadorNotas.codigosDeAsignatura(bloque).filter { codigo ->
                codigo in deteccion.codigos || codigo in anteriores ||
                    AnalizadorNotas.nombreAsignatura(bloque, codigo)?.let(::esCursoDeIdioma) == true
            }
            val notas = AnalizadorNotas.extraerNotasPorCodigo(bloque, codigos)
            val presentes = AnalizadorNotas.extraerCodigosPresentes(bloque, codigos).toSet()
            val grupos = AnalizadorNotas.extraerGruposPorCodigo(bloque)
            codigos.mapNotNull { codigo ->
                val nota = notas[codigo]
                if (nota == null && (semestre != bloques.size || codigo !in presentes)) return@mapNotNull null
                val entrada = catalogo[codigo]
                val anterior = anteriores[codigo]
                val nombre = AnalizadorNotas.nombreAsignatura(bloque, codigo)?.takeIf(::esCursoDeIdioma)
                    ?: entrada?.nombre ?: deteccion.otros[codigo] ?: anterior?.nombre ?: return@mapNotNull null
                val creditos = if ((nota as? NotaImportada.Especial)?.esEximida() == true) 0
                    else AnalizadorNotas.creditosAsignatura(bloque, codigo) ?: entrada?.creditos ?: anterior?.creditos ?: 0
                val materia = Asignatura(nombre, codigo, semestre, creditos, "No", "Idioma", "Idiomas",
                    grupo = if (nota == null) grupos[codigo].orEmpty() else "",
                    nivelIdioma = entrada?.nivel ?: nivelIngles(nombre) ?: anterior?.nivelIdiomaReal())
                when (nota) {
                    is NotaImportada.Numerica -> materia.cambiarNota(nota.valor)
                    is NotaImportada.Especial -> materia.cambiarNotaEspecial(nota.marca)
                    null -> materia
                }
            }
        }
        // El tabulado es acumulativo: sustituir sus periodos, no añadir copias.
        return (estudiante.historialIdiomasSira.filter { it.semestre > bloques.size } + filas)
            .distinctBy { it.semestre to it.codigo.trim().uppercase() }
    }

    /** Idiomas sin equivalencia inglesa confirmada: no satisfacen I/II ni ocupan electivas. */
    fun aplicarOtros(estudiante: Estudiante, texto: String, otros: Map<String, String>,
                     notas: Map<String, NotaImportada>, presentes: Collection<String>,
                     grupos: Map<String, String>, periodos: Map<String, Int>): Estudiante {
        val materias = estudiante.asignaturas.toMutableList()
        val vigentes = AnalizadorNotas.extraerMatriculaVigente(texto).orEmpty()
        for ((codigo, nombre) in otros) {
            val nota = notas[codigo]
            if (nota == null && codigo !in presentes) continue
            val anterior = materias.firstOrNull { it.codigo.equals(codigo, true) }
            val creditos = if ((nota as? NotaImportada.Especial)?.esEximida() == true) 0
                else AnalizadorNotas.creditosAsignatura(texto, codigo) ?: anterior?.creditos ?: 0
            val base = Asignatura(nombre, codigo, periodos[codigo] ?: anterior?.semestre ?: -1, creditos,
                "No", "Idioma", "Idiomas", grupo = if (nota == null) vigentes[codigo] ?: grupos[codigo].orEmpty() else "")
            val materia = when (nota) {
                is NotaImportada.Numerica -> base.cambiarNota(nota.valor)
                is NotaImportada.Especial -> base.cambiarNotaEspecial(nota.marca)
                null -> if (anterior != null && !anterior.sinNota() && codigo !in vigentes)
                    base.copy(nota = anterior.nota, notaEspecial = anterior.notaEspecial) else base
            }
            materias.removeAll { it.codigo.equals(codigo, true) }
            materias.add(materia)
        }
        return estudiante.copy(asignaturas = materias)
    }

    /** Recupera los espacios de complementaria si antes se les había asignado un idioma. */
    fun liberarComplementarias(estudiante: Estudiante, codigosIdioma: Set<String>): Estudiante {
        var posicion = 0
        val idiomas = mutableListOf<Asignatura>()
        val materias = estudiante.asignaturas.map { materia ->
            if (!materia.componente.equals("Electiva complementaria", true)) materia else {
                val indice = posicion++
                if (indice !in 0..1 || materia.codigo.trim().uppercase() !in codigosIdioma) materia else {
                    idiomas.add(materia.copy(componente = "Idioma", area = "Idiomas", complementaria = false))
                    materia.copy(nombre = if (indice == 0) "I. Electiva complementaria" else "II. Electiva complementaria",
                        codigo = (indice + 1).toString(), semestre = if (indice == 0) 2 else 4,
                        creditos = 3, nota = 0f, notaEspecial = null, grupo = "", nivelIdioma = null,
                        complementaria = false, area = "Fundamentación Disciplinar e Interdisciplinar")
                }
            }
        }
        return estudiante.copy(asignaturas = materias + idiomas)
    }

    fun vacio(nivel: Int) = Asignatura("Idiomas ${romanos[nivel-1]}", "", -1, 0,
        "No", "Idioma", "Idiomas", nivelIdioma = nivel)

    // Migra perfiles y respaldos anteriores sin borrar cursos ya calificados o matriculados.
    fun normalizar(estudiante: Estudiante): Estudiante {
        val materias = estudiante.asignaturas.map { original ->
            val m = if (original.semestre == 99) original.copy(semestre = -1) else original
            val nivel = m.nivelIdiomaReal() ?: if (m.esIdioma()) catalogoBase.firstOrNull {
                it.codigo.equals(m.codigo, true) }?.nivel else null
            if (nivel == null) m else if (m.nivelIdioma == null && m.nombre in NOMBRES_IDIOMAS && m.sinNota() && m.grupo.isBlank() &&
                m.codigo in codigosBase && m.codigo !in estudiante.matriculaSira.orEmpty()) vacio(nivel)
            else m.copy(nivelIdioma = nivel, componente = "Idioma", area = "Idiomas")
        }.toMutableList()
        return estudiante.copy(asignaturas = materias)
    }

    fun aplicar(estudiante: Estudiante, texto: String, catalogo: List<AsignaturaInglesCatalogo>,
                notas: Map<String, NotaImportada>, presentes: Collection<String>,
                grupos: Map<String, String>, periodos: Map<String, Int>, creditos: Map<String, Int>): Estudiante {
        val materias = estudiante.asignaturas.toMutableList()
        val vigentes = AnalizadorNotas.extraerMatriculaVigente(texto).orEmpty()
        for ((nivel, opciones) in catalogo.filter { it.nivel in 1..4 }.groupBy { it.nivel }) {
            val candidatos = opciones.filter { it.codigo in notas || it.codigo in presentes }
            if (candidatos.isEmpty()) continue
            // Una equivalencia aprobada prevalece sobre una reprobada; después, el periodo más reciente.
            val elegido = candidatos.maxWithOrNull(compareBy<AsignaturaInglesCatalogo> {
                when (val n = notas[it.codigo]) {
                    is NotaImportada.Especial -> 3
                    is NotaImportada.Numerica -> if (n.valor > 2.9f) 3 else 1
                    null -> 2
                }
            }.thenBy { periodos[it.codigo] ?: 0 }) ?: continue
            val codigo = elegido.codigo
            val anteriores = materias.filter { it.nivelIdiomaReal() == nivel ||
                opciones.any { o -> o.codigo.equals(it.codigo, true) } }
            val anterior = anteriores.firstOrNull { it.codigo.equals(codigo, true) }
                ?: anteriores.firstOrNull { it.nivelIdiomaReal() == nivel }
            val nota = notas[codigo]
            if (anteriores.any { it.aprobo() && it.codigo !in candidatos.map { c -> c.codigo } } &&
                !(nota is NotaImportada.Especial || nota is NotaImportada.Numerica && nota.valor > 2.9f)) continue
            val creditosReales = if ((nota as? NotaImportada.Especial)?.esEximida() == true) 0
                else creditos[codigo] ?: AnalizadorNotas.creditosAsignatura(texto, codigo)
                    ?: anterior?.takeIf { it.codigo.equals(codigo, true) && it.creditos > 0 }?.creditos ?: elegido.creditos
            val nombre = AnalizadorNotas.nombreAsignatura(texto, codigo)
                ?.takeIf { it.contains("Inglés", ignoreCase = true) || it.contains("Ingles", ignoreCase = true) }
                ?: elegido.nombre
            val base = vacio(nivel).copy(nombre = nombre, codigo = codigo, creditos = creditosReales,
                semestre = periodos[codigo] ?: anterior?.takeIf { it.codigo == codigo }?.semestre ?: -1,
                grupo = if (codigo in vigentes) vigentes[codigo].orEmpty() else if (nota == null) grupos[codigo].orEmpty() else "")
            val materia = when(nota) {
                is NotaImportada.Numerica -> base.cambiarNota(nota.valor)
                is NotaImportada.Especial -> base.cambiarNotaEspecial(nota.marca)
                null -> base
            }
            val indice = materias.indexOfFirst { it.nivelIdiomaReal() == nivel ||
                opciones.any { o -> o.codigo.equals(it.codigo, true) } }
            materias.removeAll(anteriores.toSet())
            materias.add(if (indice < 0) materias.size else indice.coerceAtMost(materias.size), materia)
        }
        return estudiante.copy(asignaturas = materias)
    }
}
