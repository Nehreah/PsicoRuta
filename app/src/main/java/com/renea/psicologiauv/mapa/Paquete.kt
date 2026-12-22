package com.renea.psicologiauv.mapa

import java.io.File
import java.io.InputStream
import java.security.MessageDigest

internal object Paquete {
    const val NOMBRE = "melendez-v1.mbtiles"
    const val URL_MAPA = "https://nehreah.github.io/PsicoRuta/mapa/$NOMBRE"
    const val TAMANO = 2281472L
    const val SHA = "98490d48ac4eeefb0c1d313df6041b8572bb0cbef4bd4d9cea6f63875bcf6eb3"

    fun valido(f: File): Boolean {
        if (!f.isFile || f.length() != TAMANO) return false
        val sha = MessageDigest.getInstance("SHA-256")
        f.inputStream().buffered().use { input ->
            val bytes = ByteArray(32768)
            while (true) {
                val n = input.read(bytes)
                if (n < 0) break
                sha.update(bytes,0,n)
            }
        }
        return sha.digest().joinToString("") { "%02x".format(it) } == SHA
    }

    // Solo se abre como SQLite después de verificar los bytes publicados.
    fun instalar(f: File, origen: InputStream, comprobar: (File) -> Unit, vigente: () -> Unit) {
        val temporal = File.createTempFile("mapa-", ".part", f.parentFile)
        try {
            temporal.outputStream().use { salida ->
                val bytes = ByteArray(32768)
                var total = 0L
                while (true) {
                    vigente()
                    val n = origen.read(bytes)
                    if (n < 0) break
                    total += n
                    require(total <= TAMANO)
                    salida.write(bytes,0,n)
                }
                salida.fd.sync()
            }
            require(valido(temporal))
            comprobar(temporal)
            vigente()
            check(temporal.renameTo(f))
        } finally {
            temporal.delete()
        }
    }
}
