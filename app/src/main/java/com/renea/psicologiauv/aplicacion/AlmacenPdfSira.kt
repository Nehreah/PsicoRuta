package com.renea.psicologiauv.aplicacion

import kotlinx.serialization.Serializable
import java.io.OutputStream

@Serializable
internal data class ReferenciaPdfSira(
    val idArchivo: String,
    val tamanoBytes: Long,
    val importadoEpochMs: Long,
    val periodo: String? = null
)

internal data class CopiaTemporalPdf(
    val temporalId: String,
    val tamanoBytes: Long
)

internal interface AlmacenPdfSira {
    fun leerTextoTemporal(temporalId: String): String
    fun confirmarTemporal(temporalId: String, periodo: String? = null): ReferenciaPdfSira
    fun descartarTemporal(temporalId: String)
    fun eliminarConfirmado(idArchivo: String)
    fun existeConfirmado(idArchivo: String): Boolean
    fun copiarConfirmadoA(idArchivo: String, salida: OutputStream)
    fun limpiarHuerfanos(idReferenciado: String?)
}
