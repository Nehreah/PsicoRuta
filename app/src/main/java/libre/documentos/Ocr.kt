package libre.documentos

import android.graphics.Bitmap
import java.io.File

// El adaptador permite compilar con el motor libre local incluso en builds sin JitPack.
internal fun Archivo.ocr(h:Hoja,idioma:String):Hoja{
    require(h.capas.none{it.modo=="Ocultar"}){"OCR bloqueado sobre zonas ocultas"}
    val raiz=File(ctx.noBackupFilesDir,"ocr")
    val dir=File(raiz,"tessdata").apply{mkdirs()}
    idioma.split("+").forEach{lang->
        val f=File(dir,"$lang.traineddata")
        if(!f.isFile || f.length()==0L){
            val tmp=File.createTempFile(lang,".tmp",dir)
            try{
                ctx.assets.open("tessdata/"+f.name).use{a->tmp.outputStream().use{a.copyTo(it)}}
                check(tmp.length()>0 && tmp.renameTo(f))
            }finally{tmp.delete()}
        }
    }
    val b=imagen(h.copy(capas=emptyList()),2000)
    try{
        val api=com.googlecode.tesseract.android.TessBaseAPI()
        try{
        check(api.init(raiz.absolutePath+"/",idioma))
        api.setImage(b)
        val plano=api.getUTF8Text().orEmpty().trim()
        val iterador=api.getResultIterator() ?:return h.copy(texto=plano,cajas=emptyList())
        val nivel=com.googlecode.tesseract.android.TessBaseAPI.PageIteratorLevel.RIL_WORD
        val cajas=mutableListOf<Float>()
        val palabras=StringBuilder()
        try{
            iterador.begin()
            do{
                val palabra=iterador.getUTF8Text(nivel)?.trim().orEmpty()
                if(palabra.isBlank()) continue
                val rect=iterador.getBoundingRect(nivel) ?: continue
                if(palabras.isNotEmpty()){
                    val inicio=iterador.isAtBeginningOf(com.googlecode.tesseract.android.TessBaseAPI.PageIteratorLevel.RIL_TEXTLINE)
                    palabras.append(if(inicio)'\n' else ' ')
                }
                palabras.append(palabra)
                cajas.addAll(listOf(rect.left.toFloat()/b.width,rect.top.toFloat()/b.height,
                    rect.width().toFloat()/b.width,rect.height().toFloat()/b.height))
            }while(iterador.next(nivel))
        }finally{iterador.delete()}
        return h.copy(texto=palabras.toString().ifBlank{plano},cajas=cajas)
        }finally{api.recycle()}
    }finally{b.recycle()}
}
