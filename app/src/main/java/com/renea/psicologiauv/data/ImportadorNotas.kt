package com.renea.psicologiauv.data

import android.content.Context
import android.net.Uri
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import java.io.IOException

internal class ImportadorNotas(private val context: Context) {
    fun extraerTexto(uri: Uri): String {
        PDFBoxResourceLoader.init(context.applicationContext)
        val entrada = context.contentResolver.openInputStream(uri)
            ?: throw IOException("No se pudo abrir el PDF.")
        entrada.use {
            return PDDocument.load(it).use { documento -> PDFTextStripper().getText(documento) }
        }
    }
}
