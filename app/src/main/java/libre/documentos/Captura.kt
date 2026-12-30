package libre.documentos

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import java.io.File
import java.io.IOException
import kotlinx.coroutines.*

internal fun registrarFallo(etapa:String,e:Throwable){
    Log.w("Documentos","$etapa · ${e.javaClass.simpleName}")
}

private fun dimensiones(f:File)=BitmapFactory.Options().apply{
    inJustDecodeBounds=true
    inSampleSize=1
    BitmapFactory.decodeFile(f.absolutePath,this)
}
private fun legible(f:File):Boolean{
    if(!f.isFile || f.length()==0L)return false
    val op=dimensiones(f)
    return op.outWidth>0 && op.outHeight>0
}

// Algunas cámaras terminan de escribir después de devolver el resultado.
internal suspend fun recuperarToma(ctx:Context,f:File,datos:Intent?):Boolean=withContext(Dispatchers.IO){
    var anterior=-1L
    for(ms in listOf(0L,120L,220L,380L,650L)){
        delay(ms)
        val n=f.length()
        if(n>0 && n==anterior && legible(f))return@withContext false
        anterior=n
    }
    if(legible(f))return@withContext false
    val uri=datos?.data
    val reserva=File(f.parentFile,f.name+".aux")
    try{
        if(uri!=null && uri.scheme=="content" && uri.authority!=ctx.packageName+".documentos"){
            try{
                ctx.contentResolver.openInputStream(uri)?.use{input->
                    reserva.outputStream().use{out->
                        val buf=ByteArray(65536)
                        var total=0L
                        while(true){
                            ensureActive()
                            val n=input.read(buf)
                            if(n<0)break
                            total+=n
                            if(total>128L*1024*1024)throw IOException("Tamaño")
                            out.write(buf,0,n)
                        }
                    }
                }
                if(legible(reserva) && reserva.renameTo(f))return@withContext false
            }catch(e:CancellationException){throw e}
            catch(e:Exception){registrarFallo("URI alternativa",e)}
        }
        @Suppress("DEPRECATION")
        val mini=datos?.extras?.get("data") as? Bitmap
        if(mini!=null && !mini.isRecycled){
            reserva.outputStream().use{check(mini.compress(Bitmap.CompressFormat.JPEG,96,it))}
            if(legible(reserva) && reserva.renameTo(f))return@withContext true
        }
        false
    }finally{reserva.delete()}
}

internal fun abrirToma(f:File,lado:Int):Bitmap{
    require(f.isFile && f.length()>0){"La cámara no guardó la foto. Reintenta la lectura o elige otra imagen."}
    val op=dimensiones(f)
    require(op.outWidth>0 && op.outHeight>0){"La captura está incompleta o tiene un formato no compatible."}
    op.inSampleSize=muestra(op.outWidth,op.outHeight,lado)
    op.inJustDecodeBounds=false
    op.inPreferredConfig=Bitmap.Config.ARGB_8888
    val b=requireNotNull(BitmapFactory.decodeFile(f.absolutePath,op)){"No se pudo leer la imagen. Prueba con otra foto."}
    val exif=runCatching{android.media.ExifInterface(f.absolutePath).getAttributeInt("Orientation",1)}.getOrDefault(1)
    return orientar(b,exif)
}

internal fun Archivo.agregarToma(p:Proyecto,f:File,puntos:List<Float>,filtro:String,orientacion:Int,acabado:Acabado=Acabado().perfil(filtro)):Proyecto{
    validarCantidad(p.hojas.size+1)
    require(marcoValido(puntos))
    val datos=if(f.length() in 1L..33554432L)f.readBytes() else{
        val b=abrirToma(f,2400)
        try{
            java.io.ByteArrayOutputStream().also{check(b.compress(Bitmap.CompressFormat.JPEG,95,it))}.toByteArray()
        }finally{b.recycle()}
    }
    require(datos.size<=33554432){"Imagen demasiado grande. Repite la foto con menor resolución."}
    decodificar(datos,160).recycle()
    require(orientacion in 1..8 && (filtro in perfiles || filtro in listOf("Original","Automático","Texto nítido")))
    val h=Hoja(fuente(p.id,datos),"imagen",orientacion=orientacion).recortar(puntos).copy(filtro=filtro,acabado=acabado)
    return p.copy(hojas=p.hojas+h)
}
