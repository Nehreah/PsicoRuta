package com.renea.psicologiauv.data

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.AtomicFile
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException
import java.io.OutputStream

internal data class DocumentoGuardado(val uri: Uri, val nombre: String)

internal class Descargas(private val context: Context) {
    fun escribir(nombre: String, mime: String, contenido: (OutputStream) -> Unit): DocumentoGuardado =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            escribirMediaStore(nombre, mime, contenido)
        } else {
            escribirArchivo(nombre, contenido)
        }

    fun uriInicial(): Uri? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) MediaStore.Downloads.EXTERNAL_CONTENT_URI else null

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun escribirMediaStore(
        nombre: String, mime: String, contenido: (OutputStream) -> Unit
    ): DocumentoGuardado {
        val resolver = context.contentResolver
        val valores = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, nombre)
            put(MediaStore.Downloads.MIME_TYPE, mime)
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, valores)
            ?: throw IOException("No se pudo crear un archivo en Descargas.")
        try {
            val salida = resolver.openOutputStream(uri)
                ?: throw IOException("No se pudo abrir el archivo de destino.")
            salida.use(contenido)
            val publicados = resolver.update(
                uri, ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }, null, null
            )
            if (publicados != 1) throw IOException("No se pudo publicar el archivo.")
        } catch (error: Exception) {
            runCatching { resolver.delete(uri, null, null) }
                .onFailure { Log.w("PsicoRuta", "No se pudo limpiar un archivo incompleto", it) }
            throw error
        }
        // Android puede añadir un sufijo si ya existe una copia con este nombre.
        val nombreFinal = runCatching {
            resolver.query(uri, arrayOf(MediaStore.Downloads.DISPLAY_NAME), null, null, null)?.use {
                if (it.moveToFirst()) it.getString(0) else null
            }
        }.getOrNull()
        return DocumentoGuardado(uri, nombreFinal ?: nombre)
    }

    @Suppress("DEPRECATION")
    private fun escribirArchivo(nombre: String, contenido: (OutputStream) -> Unit): DocumentoGuardado {
        val carpeta = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        if (!carpeta.isDirectory && !carpeta.mkdirs()) throw IOException("No se pudo abrir Descargas.")
        val archivo = archivoUnico(carpeta, nombre)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo)
        val atomico = AtomicFile(archivo)
        val salida = atomico.startWrite()
        try {
            contenido(salida)
            salida.fd.sync()
            atomico.finishWrite(salida)
        } catch (error: Exception) {
            atomico.failWrite(salida)
            throw error
        }
        return DocumentoGuardado(uri, archivo.name)
    }

    private fun archivoUnico(carpeta: File, nombre: String): File {
        val inicial = File(carpeta, nombre)
        if (!inicial.exists()) return inicial
        val punto = nombre.lastIndexOf('.')
        val base = if (punto > 0) nombre.substring(0, punto) else nombre
        val extension = if (punto > 0) nombre.substring(punto) else ""
        var indice = 1
        while (true) {
            val candidato = File(carpeta, "$base ($indice)$extension")
            if (!candidato.exists()) return candidato
            indice++
        }
    }
}
