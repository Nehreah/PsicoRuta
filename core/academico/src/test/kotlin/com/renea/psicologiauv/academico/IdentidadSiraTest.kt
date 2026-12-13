package com.renea.psicologiauv.academico

import com.renea.psicologiauv.academico.sira.AnalizadorIdentidadSira
import com.renea.psicologiauv.academico.sira.prepararImportacionSira
import com.renea.psicologiauv.model.Asignatura
import com.renea.psicologiauv.model.Estudiante
import com.renea.psicologiauv.model.ProgramaM
import org.junit.Assert.*
import org.junit.Test

class IdentidadSiraTest {
    private val materia = Asignatura("Materia", "402010M", 1, 3, "No", "Básica", "Formación profesional")
    private val original = Estudiante(nombre = "Nombre anterior", codigo = 1111111, asignaturas = listOf(materia))
    private val filas = "\nPERIODO: AGOSTO/2026\n402010M MATERIA GR 03 3\nResumen de Finalización por periodo"

    @Test fun camposEnLaMismaLinea() {
        val datos = AnalizadorIdentidadSira.extraer("Código: 2345678 Nombre: María José Pérez O’Neill Programa: Psicología" + filas)
        assertEquals("María José Pérez O’Neill", datos.nombre)
        assertEquals(2345678, datos.codigo)
    }

    @Test fun camposEnLineasSeparadas() {
        val datos = AnalizadorIdentidadSira.extraer("CÓDIGO DEL ESTUDIANTE:\n2345678\nNOMBRE DEL ESTUDIANTE\nÁNGELA DE LA CRUZ\nSede: Cali" + filas)
        assertEquals("Ángela De La Cruz", datos.nombre)
        assertEquals(2345678, datos.codigo)
    }

    @Test fun estudianteCombinado() {
        val datos = AnalizadorIdentidadSira.extraer("Estudiante: 2345678 - ANA MARÍA LÓPEZ" + filas)
        assertEquals("Ana María López", datos.nombre)
        assertEquals(2345678, datos.codigo)
    }

    @Test fun estudianteConDobleGuionTrasFilasDelTabulado() {
        val texto = "PERIODO: MARZO/2023 - JULIO/2023\n" +
            (1..60).joinToString("\n") { "402010M 01 00 MATERIA N AB SOC 3 4.5" } +
            "\nEstudiante : 209876543 -- PÉREZ MUÑOZ ANA MARÍA\n" +
            "Documento: C.C. 1234567890\nPrograma Académico : 3461-00-DIU-PSICOLOGÍA"
        val datos = AnalizadorIdentidadSira.extraer(texto)
        assertEquals("Pérez Muñoz Ana María", datos.nombre)
        assertEquals(209876543, datos.codigo)
    }

    @Test fun estudianteConDobleGuionActualizaPerfil() {
        val propuesta = requireNotNull(prepararImportacionSira(
            filas + "\nEstudiante : 209876543 -- PÉREZ MUÑOZ ANA MARÍA\nDocumento: C.C. 1234567890",
            ProgramaM(estudiante = original), emptyList(), emptyList()))
        val resultado = propuesta.aplicar(emptyMap(), emptyMap())
        assertEquals("Pérez Muñoz Ana María", resultado.nombre)
        assertEquals(209876543, resultado.codigo)
        assertEquals(mapOf("402010M" to "03"), resultado.matriculaSira)
    }

    @Test fun estudianteConSeparadorPartidoEnLineas() {
        val datos = AnalizadorIdentidadSira.extraer("Estudiante :\n209876543 --\nPÉREZ MUÑOZ ANA MARÍA\nDocumento: C.C. 1234567890")
        assertEquals("Pérez Muñoz Ana María", datos.nombre)
        assertEquals(209876543, datos.codigo)
    }

    @Test fun noMezclaDosEstudiantesDeUnMismoDocumento() {
        val datos = AnalizadorIdentidadSira.extraer("Estudiante: 209876543 -- ANA PÉREZ\nEstudiante: 209876544 -- JUAN MUÑOZ")
        assertNull(datos.nombre)
        assertNull(datos.codigo)
    }

    @Test fun normalizaMinusculasYMayusculasMixtas() {
        assertEquals("Ángela María Muñoz", AnalizadorIdentidadSira.extraer("Nombre: áNGELA maría MUÑOZ" + filas).nombre)
        assertEquals("Juan-Pablo O’Neill", AnalizadorIdentidadSira.extraer("Nombre: JUAN-PABLO O’NEILL" + filas).nombre)
        assertEquals("María José Pérez", AnalizadorIdentidadSira.extraer("Nombre: maría josé pérez" + filas).nombre)
    }

    @Test fun nombresRepetidosConDistintaCapitalizacion() {
        val datos = AnalizadorIdentidadSira.extraer("Nombre: ANA MARÍA LÓPEZ\nNombre completo: Ana María López" + filas)
        assertEquals("Ana María López", datos.nombre)
    }

    @Test fun ignoraDocumentoProgramaYFilasDeAsignaturas() {
        val datos = AnalizadorIdentidadSira.extraer("Nombre del programa: Psicología Clínica\nCódigo del programa: 1234567\nIdentificación: 987654321" + filas + "\nNombre: Nombre de materia\nCódigo: 3456789")
        assertNull(datos.nombre)
        assertNull(datos.codigo)
    }

    @Test fun descartaDatosInvalidosOContradictorios() {
        val datos = AnalizadorIdentidadSira.extraer("Nombre: Sin nombre\nCódigo: 2345678\nCódigo estudiantil: 3456789" + filas)
        assertNull(datos.nombre)
        assertNull(datos.codigo)
        val invalido = AnalizadorIdentidadSira.extraer("Nombre: 123\nCódigo: 402010M" + filas)
        assertNull(invalido.nombre)
        assertNull(invalido.codigo)
    }

    @Test fun importaIdentidadConHorarioSinModificarElOriginal() {
        val propuesta = requireNotNull(prepararImportacionSira("Nombre: ANA MARÍA LÓPEZ\nCódigo estudiantil: 2345678" + filas, ProgramaM(estudiante = original), emptyList(), emptyList()))
        assertSame(original, propuesta.original)
        assertEquals("Nombre anterior", original.nombre)
        val resultado = propuesta.aplicar(emptyMap(), emptyMap())
        assertEquals("Ana María López", resultado.nombre)
        assertEquals(2345678, resultado.codigo)
        assertEquals(mapOf("402010M" to "03"), resultado.matriculaSira)
        assertTrue(propuesta.resumir(resultado).nombreActualizado)
        assertTrue(propuesta.resumir(resultado).codigoActualizado)
    }

    @Test fun conservaCadaCampoAusenteIndependientemente() {
        fun importar(encabezado: String) = requireNotNull(prepararImportacionSira(encabezado + filas, ProgramaM(estudiante = original), emptyList(), emptyList())).aplicar(emptyMap(), emptyMap())
        assertEquals(original.codigo, importar("Nombre: Ana María López").codigo)
        assertEquals("Ana María López", importar("Nombre: Ana María López").nombre)
        assertEquals(original.nombre, importar("Código estudiantil: 2345678").nombre)
        assertEquals(2345678, importar("Código estudiantil: 2345678").codigo)
        assertEquals(original.nombre, importar("").nombre)
        assertEquals(original.codigo, importar("").codigo)
    }

    @Test fun noImportaUnDocumentoSinAsignaturas() {
        assertNull(prepararImportacionSira("Nombre: Ana María López\nCódigo: 2345678", ProgramaM(estudiante = original), emptyList(), emptyList()))
    }
}
