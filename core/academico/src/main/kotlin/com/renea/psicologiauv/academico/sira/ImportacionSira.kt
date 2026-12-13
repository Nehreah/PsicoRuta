package com.renea.psicologiauv.academico.sira

import com.renea.psicologiauv.model.Asignatura
import com.renea.psicologiauv.model.AsignaturaNoSincronizada
import com.renea.psicologiauv.model.ElectivaProfesionalCatalogo
import com.renea.psicologiauv.model.Estudiante
import com.renea.psicologiauv.model.NotaImportada
import com.renea.psicologiauv.model.ProgramaM

data class DecisionComplementaria(val nombre: String, val posicion: Int?)

data class ResumenImportacion(
    val notas: Int,
    val grupos: Int,
    val semestres: Int,
    val creditos: Int,
    val nuevas: Int,
    val nombreActualizado: Boolean = false,
    val codigoActualizado: Boolean = false
)

class PropuestaSira internal constructor(
    val original: Estudiante,
    val previsto: Estudiante,
    val sinCoincidencia: List<AsignaturaNoSincronizada>,
    val electivasPorUbicar: List<Asignatura>,
    private val grupos: Map<String, String>,
    private val constitucionReservada: Set<String> = emptySet()
) {
    fun aplicar(
        destinos: Map<String, DecisionComplementaria>,
        semestres: Map<String, Int>
    ): Estudiante {
        val espacios = destinos.values.mapNotNull { it.posicion }
        val complementarias = ProgramaM(estudiante = previsto).electivasComplementarias()
        require(espacios.distinct().size == espacios.size && espacios.all { it in complementarias.indices }) {
            "Cada espacio de electiva complementaria admite una sola asignatura."
        }
        require(destinos.keys.all { codigo -> sinCoincidencia.any { it.codigo == codigo } })
        require(semestres.values.all { it in ProgramaM(estudiante = previsto).semestresDelPlan() } && semestres.keys.all { codigo ->
            electivasPorUbicar.any { it.codigo == codigo }
        })

        var estudiante = previsto
        val extras = mutableListOf<AsignaturaNoSincronizada>()
        val enCursoSinPeriodo = mutableListOf<String>()
        for (materia in sinCoincidencia) {
            val decision = destinos[materia.codigo]
            val nombre = decision?.nombre?.trim().orEmpty().ifBlank { materia.nombre }
            val posicion = decision?.posicion
            if (posicion == null) {
                extras.add(materia.copy(nombre = nombre))
            } else {
                require(ReglaConstitucion.clave(materia.codigo) !in constitucionReservada &&
                    !ReglaConstitucion.esReservada(materia.codigo, nombre)) {
                    "Constitución Política no puede ocupar una electiva complementaria."
                }
                val existe = estudiante.asignaturas.any {
                    it.codigo.trim().equals(materia.codigo.trim(), ignoreCase = true) &&
                        it !== complementarias[posicion]
                }
                require(!existe) { "El código ${materia.codigo} ya está en otra asignatura." }
                estudiante = estudiante.asignarElectivaComplementaria(
                    posicion, materia.codigo, nombre, materia.nota, materia.creditos
                )
                val semestre = materia.semestre
                if (semestre != null) {
                    estudiante = estudiante.aplicarSemestresSira(mapOf(materia.codigo to semestre)).first
                }
            }
            if (materia.nota == null && materia.semestre == null) enCursoSinPeriodo.add(materia.codigo)
        }
        estudiante = estudiante.agregarAsignaturasExtracurriculares(extras, grupos).conGrupos(grupos)
        if (semestres.isNotEmpty()) {
            estudiante = estudiante.copy(asignaturas = estudiante.asignaturas.map { materia ->
                semestres[materia.codigo]?.let(materia::cambiarSemestre) ?: materia
            })
        }
        val semestreActual = ProgramaM(estudiante = estudiante).semestreEnCurso()
        return estudiante.moverAsignaturasEnCursoAlSemestre(enCursoSinPeriodo, semestreActual)
            .first.sincronizarComplementarias()
    }

    fun resumir(estudiante: Estudiante): ResumenImportacion {
        val anteriores = original.asignaturas.filter { it.codigo.isNotBlank() }.associateBy { it.codigo.trim().uppercase() }
        val nuevas = estudiante.asignaturas.count { it.codigo.isNotBlank() && it.codigo.trim().uppercase() !in anteriores }
        val comunes = estudiante.asignaturas.mapNotNull { materia ->
            anteriores[materia.codigo.trim().uppercase()]?.let { it to materia }
        }
        return ResumenImportacion(
            notas = comunes.count { (a, b) -> a.nota != b.nota || a.notaEspecial != b.notaEspecial } +
                estudiante.asignaturas.count { it.codigo.isNotBlank() && it.codigo.trim().uppercase() !in anteriores && !it.sinNota() },
            grupos = comunes.count { (a, b) -> a.grupo != b.grupo } +
                estudiante.asignaturas.count { it.codigo.isNotBlank() && it.codigo.trim().uppercase() !in anteriores && it.grupo.isNotBlank() },
            semestres = comunes.count { (a, b) -> a.semestre != b.semestre },
            creditos = comunes.count { (a, b) -> a.creditos != b.creditos },
            nuevas = nuevas,
            nombreActualizado = original.nombre != estudiante.nombre,
            codigoActualizado = original.codigo != estudiante.codigo
        )
    }
}

fun prepararImportacionSira(
    texto: String,
    programa: ProgramaM,
    catalogo: List<ElectivaProfesionalCatalogo>,
    aliasDeporte: List<String>,
    catalogoIngles: List<AsignaturaInglesCatalogo> = ReglaIngles.catalogoBase,
    catalogoConstitucion: List<AsignaturaConstitucionCatalogo> = ReglaConstitucion.catalogoBase
): PropuestaSira? {
    val original = programa.estudiante ?: return null
    val textoSira = AnalizadorNotas.normalizarCodigosDeAsignatura(texto)
    val normalizado = ReglaIngles.normalizar(original)
    val constitucion = ReglaConstitucion.detectar(textoSira, normalizado, catalogoConstitucion)
    val idiomasDetectados = ReglaIngles.detectar(textoSira, catalogoIngles, normalizado)
    val idiomas = ReglaIngles.Deteccion(idiomasDetectados.catalogo.filterNot { it.codigo in constitucion.codigos },
        idiomasDetectados.otros.filterKeys { it !in constitucion.codigos })
    val base = ReglaConstitucion.liberarComplementarias(
        ReglaIngles.liberarComplementarias(normalizado, idiomas.codigos), constitucion)
    val alias = aliasDeporte.ifEmpty { ReglaDeporteFormativo.CODIGOS_ALIAS }
    val conocidos = (base.asignaturas.map { it.codigo }.filter { it.isNotBlank() } + catalogo.map { it.codigo } + idiomas.codigos + constitucion.codigos + alias +
        listOf(ReglaEspanol.CODIGO_ESPANOL_SIRA, ReglaEspanol.CODIGO_CULTURA_ESCRITA)).distinct()
    val crudas = AnalizadorNotas.extraerNotasPorCodigo(textoSira, conocidos)
    val regla = ReglaEspanol.aplicar(crudas)
    val notas = ReglaDeporteFormativo.aplicar(regla.notas, alias)
    val grupos = AnalizadorNotas.extraerGruposPorCodigo(textoSira)
    val presentes = AnalizadorNotas.extraerCodigosPresentes(textoSira, conocidos)
    val periodos = ReglaSemestreSira.aplicar(
        AnalizadorNotas.extraerSemestresSiraPorCodigo(textoSira, conocidos), crudas, alias
    )
    val creditos = AnalizadorNotas.extraerCreditosPorCodigo(textoSira, notas)
    val flotante = regla.culturaFlotante?.takeIf { item ->
        original.asignaturas.none {
            it.codigo.trim().equals(item.codigo, ignoreCase = true) &&
                it.componente.equals("Electiva complementaria", ignoreCase = true)
        }
    }?.let { it.copy(semestre = periodos[it.codigo], creditos = creditos[it.codigo] ?: it.creditos,
        creditosConfirmados = creditos.containsKey(it.codigo)) }
    val extras = (listOfNotNull(flotante) + AnalizadorNotas.extraerNoSincronizadas(textoSira, conocidos))
        .distinctBy { it.codigo.trim().uppercase() }
        .filterNot { it.codigo.trim().uppercase() in idiomas.codigos ||
            it.codigo.trim().uppercase() in constitucion.codigos || ReglaConstitucion.esNombre(it.nombre) }
    if (notas.isEmpty() && presentes.isEmpty() && extras.isEmpty()) return null

    // Si Cultura Escrita ya ocupa una complementaria, se actualiza por su código real.
    val notasAplicables = if (flotante != null) notas - flotante.codigo else notas
    val conNotas = base.aplicarReglaEspanol(notas).actualizarNotasMasivo(notasAplicables).first
    val conElectivas = conNotas.resolverElectivasProfesionales(notas, catalogo.filterNot { it.codigo.trim().uppercase() in idiomas.codigos ||
        it.codigo.trim().uppercase() in constitucion.codigos || ReglaConstitucion.esNombre(it.nombre) }, presentes).first
    val eximidas = conElectivas.asignaturas.filter { materia ->
        materia.esIdiomaOEspanol() &&
            (notasAplicables[materia.codigo] as? NotaImportada.Especial)?.esEximida() == true
    }.associate { it.codigo to 0 }
    val creditosAplicables = (if (flotante != null) creditos - flotante.codigo else creditos) + eximidas
    val conPeriodos = conElectivas.actualizarCreditosMasivo(creditosAplicables).conGrupos(grupos)
        .sincronizarComplementarias().aplicarSemestresSira(periodos).first
    val conIngles = ReglaIngles.aplicar(conPeriodos, textoSira, idiomas.catalogo, notas, presentes, grupos, periodos, creditos)
        .let { ReglaIngles.aplicarOtros(it, textoSira, idiomas.otros, notas, presentes, grupos, periodos) }
        .let { ReglaConstitucion.aplicar(it, textoSira, constitucion, notas, presentes, grupos, periodos, creditos) }
        .copy(semestreSiraMaximo = maxOf(base.semestreSiraMaximo, AnalizadorNotas.cantidadPeriodos(textoSira)))
    val semestreActual = programa.cambiarEstudiante(conIngles).semestreEnCurso()
    val sinPeriodo = presentes.filter { it.trim().uppercase() !in periodos }
    val identidad = AnalizadorIdentidadSira.extraer(textoSira)
    val previsto = conIngles.moverAsignaturasEnCursoAlSemestre(sinPeriodo, semestreActual).first
        .copy(
            matriculaSira = AnalizadorNotas.extraerMatriculaVigente(textoSira),
            historialIdiomasSira = ReglaIngles.historialVisual(textoSira, idiomas, original),
            creditosMatriculadosSira = original.creditosMatriculadosSira +
                AnalizadorNotas.extraerCreditosMatriculadosPorSemestre(textoSira,
                    catalogo.associate { it.codigo.trim().uppercase() to it.creditos } +
                        catalogoIngles.associate { it.codigo.trim().uppercase() to it.creditos } +
                        base.asignaturas.filter { it.codigo.isNotBlank() }
                            .associate { it.codigo.trim().uppercase() to it.creditos }),
            nombre = identidad.nombre ?: original.nombre,
            codigo = identidad.codigo ?: original.codigo
        )
    val electivasPorUbicar = previsto.asignaturas.filter {
        it.componente.equals("Electiva profesional", ignoreCase = true) &&
            it.codigo.trim().uppercase() !in periodos &&
            (!it.sinNota() || it.codigo in presentes || it.codigo.trim() !in setOf("3", "4", "5", "402197M"))
    }.distinctBy { it.codigo }
    return PropuestaSira(original, previsto, extras, electivasPorUbicar, grupos, constitucion.codigos)
}

private fun Estudiante.conGrupos(grupos: Map<String, String>): Estudiante =
    copy(asignaturas = asignaturas.map { materia ->
        val grupo = grupos[materia.codigo.trim().uppercase()]
        if (grupo == null || grupo == materia.grupo) materia else materia.copy(grupo = grupo)
    })
