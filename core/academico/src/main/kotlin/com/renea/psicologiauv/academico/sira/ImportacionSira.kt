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
    val nuevas: Int
)

class PropuestaSira internal constructor(
    val original: Estudiante,
    val previsto: Estudiante,
    val sinCoincidencia: List<AsignaturaNoSincronizada>,
    val electivasPorUbicar: List<Asignatura>,
    private val grupos: Map<String, String>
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
        require(semestres.values.all { it in 1..11 } && semestres.keys.all { codigo ->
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
        val anteriores = original.asignaturas.associateBy { it.codigo.trim().uppercase() }
        val nuevas = estudiante.asignaturas.count { it.codigo.trim().uppercase() !in anteriores }
        val comunes = estudiante.asignaturas.mapNotNull { materia ->
            anteriores[materia.codigo.trim().uppercase()]?.let { it to materia }
        }
        return ResumenImportacion(
            notas = comunes.count { (a, b) -> a.nota != b.nota || a.notaEspecial != b.notaEspecial } +
                estudiante.asignaturas.count { it.codigo.trim().uppercase() !in anteriores && !it.sinNota() },
            grupos = comunes.count { (a, b) -> a.grupo != b.grupo } +
                estudiante.asignaturas.count { it.codigo.trim().uppercase() !in anteriores && it.grupo.isNotBlank() },
            semestres = comunes.count { (a, b) -> a.semestre != b.semestre },
            creditos = comunes.count { (a, b) -> a.creditos != b.creditos },
            nuevas = nuevas
        )
    }
}

fun prepararImportacionSira(
    texto: String,
    programa: ProgramaM,
    catalogo: List<ElectivaProfesionalCatalogo>,
    aliasDeporte: List<String>
): PropuestaSira? {
    val original = programa.estudiante ?: return null
    val alias = aliasDeporte.ifEmpty { ReglaDeporteFormativo.CODIGOS_ALIAS }
    val conocidos = (original.asignaturas.map { it.codigo } + catalogo.map { it.codigo } + alias +
        listOf(ReglaEspanol.CODIGO_ESPANOL_SIRA, ReglaEspanol.CODIGO_CULTURA_ESCRITA)).distinct()
    val crudas = AnalizadorNotas.extraerNotasPorCodigo(texto, conocidos)
    val regla = ReglaEspanol.aplicar(crudas)
    val notas = ReglaDeporteFormativo.aplicar(regla.notas, alias)
    val grupos = AnalizadorNotas.extraerGruposPorCodigo(texto)
    val presentes = AnalizadorNotas.extraerCodigosPresentes(texto, conocidos)
    val periodos = ReglaSemestreSira.aplicar(
        AnalizadorNotas.extraerSemestresSiraPorCodigo(texto, conocidos), crudas, alias
    )
    val creditos = AnalizadorNotas.extraerCreditosPorCodigo(texto, notas)
    val flotante = regla.culturaFlotante?.takeIf { item ->
        original.asignaturas.none {
            it.codigo.trim().equals(item.codigo, ignoreCase = true) &&
                it.componente.equals("Electiva complementaria", ignoreCase = true)
        }
    }?.let { it.copy(semestre = periodos[it.codigo]) }
    val extras = (listOfNotNull(flotante) + AnalizadorNotas.extraerNoSincronizadas(texto, conocidos))
        .distinctBy { it.codigo.trim().uppercase() }
    if (notas.isEmpty() && presentes.isEmpty() && extras.isEmpty()) return null

    // Si Cultura Escrita ya ocupa una complementaria, se actualiza por su código real.
    val notasAplicables = if (flotante != null) notas - flotante.codigo else notas
    val conNotas = original.aplicarReglaEspanol(notas).actualizarNotasMasivo(notasAplicables).first
    val conElectivas = conNotas.resolverElectivasProfesionales(notas, catalogo, presentes).first
    val eximidas = conElectivas.asignaturas.filter { materia ->
        materia.esIdiomaOEspanol() &&
            (notasAplicables[materia.codigo] as? NotaImportada.Especial)?.esEximida() == true
    }.associate { it.codigo to 0 }
    val creditosAplicables = (if (flotante != null) creditos - flotante.codigo else creditos) + eximidas
    val conPeriodos = conElectivas.actualizarCreditosMasivo(creditosAplicables).conGrupos(grupos)
        .sincronizarComplementarias().aplicarSemestresSira(periodos).first
    val semestreActual = programa.cambiarEstudiante(conPeriodos).semestreEnCurso()
    val sinPeriodo = presentes.filter { it.trim().uppercase() !in periodos }
    val previsto = conPeriodos.moverAsignaturasEnCursoAlSemestre(sinPeriodo, semestreActual).first
        .copy(matriculaSira = AnalizadorNotas.extraerMatriculaVigente(texto))
    val electivasPorUbicar = previsto.asignaturas.filter {
        it.componente.equals("Electiva profesional", ignoreCase = true) &&
            it.codigo.trim().uppercase() !in periodos &&
            (!it.sinNota() || it.codigo in presentes || it.codigo.trim() !in setOf("3", "4", "5", "402197M"))
    }.distinctBy { it.codigo }
    return PropuestaSira(original, previsto, extras, electivasPorUbicar, grupos)
}

private fun Estudiante.conGrupos(grupos: Map<String, String>): Estudiante =
    copy(asignaturas = asignaturas.map { materia ->
        val grupo = grupos[materia.codigo.trim().uppercase()]
        if (grupo == null || grupo == materia.grupo) materia else materia.copy(grupo = grupo)
    })
