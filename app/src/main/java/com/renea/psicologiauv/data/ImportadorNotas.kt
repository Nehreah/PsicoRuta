package com.renea.psicologiauv.data

import android.content.Context
import android.net.Uri
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import com.tom_roush.pdfbox.text.TextPosition
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.renea.psicologiauv.academico.sira.GlifoSira
import com.renea.psicologiauv.academico.sira.NombresSiraPorPosicion
import java.io.IOException

internal class ImportadorNotas(private val context: Context) {
    fun extraerTexto(uri: Uri): String {
        val entrada = context.contentResolver.openInputStream(uri)
            ?: throw IOException("No se pudo abrir el PDF.")
        return extraerTextoDesdeStream(entrada)
    }

    fun extraerTexto(archivo: java.io.File): String =
        archivo.inputStream().use { extraerTextoDesdeFlujo(it) }

    private fun extraerTextoDesdeStream(entrada: java.io.InputStream): String =
        entrada.use { extraerTextoDesdeFlujo(it) }

    private fun extraerTextoDesdeFlujo(entrada: java.io.InputStream): String {
        PDFBoxResourceLoader.init(context.applicationContext)
        return PDDocument.load(entrada).use { documento ->
            val lector = LectorSiraPosicional()
            val texto = lector.getText(documento)
            NombresSiraPorPosicion.corregirTexto(texto, lector.filas)
        }
    }
}

/** Conserva el orden original para las notas y recupera visualmente los nombres. */
private class LectorSiraPosicional : PDFTextStripper() {
    val filas = mutableListOf<NombresSiraPorPosicion.Fila>()
    private val glifos = mutableListOf<GlifoSira>()

    override fun startPage(page: PDPage) {
        glifos.clear()
        super.startPage(page)
    }

    override fun processTextPosition(text: TextPosition) {
        val unicode = text.unicode.orEmpty()
        if (unicode.isNotEmpty()) glifos.add(GlifoSira(unicode, text.xDirAdj, text.yDirAdj, text.widthDirAdj))
        super.processTextPosition(text)
    }

    override fun endPage(page: PDPage) {
        filas.addAll(NombresSiraPorPosicion.extraerPagina(glifos))
        super.endPage(page)
    }
}
