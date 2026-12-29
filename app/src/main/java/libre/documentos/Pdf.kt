package libre.documentos

import android.graphics.Bitmap
import com.tom_roush.pdfbox.pdmodel.*
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.pdmodel.common.PDStream
import com.tom_roush.pdfbox.pdmodel.graphics.image.JPEGFactory
import com.tom_roush.pdfbox.pdmodel.font.PDType0Font
import com.tom_roush.pdfbox.pdmodel.graphics.state.RenderingMode
import com.tom_roush.pdfbox.text.PDFTextStripper
import com.tom_roush.pdfbox.pdfparser.PDFStreamParser
import com.tom_roush.pdfbox.pdfwriter.ContentStreamWriter
import com.tom_roush.pdfbox.cos.COSString
import com.tom_roush.pdfbox.cos.COSName
import com.tom_roush.pdfbox.contentstream.operator.Operator
import java.io.*
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.math.*

internal fun Archivo.editar(h:Hoja):ByteArray {
    PDDocument.load(leer(h.origen)).use { d->
        val page=d.getPage(h.pagina)
        val form=d.documentCatalog.acroForm
        if(h.campos.isNotEmpty()){
            requireNotNull(form)
            h.campos.forEach{(k,v)->requireNotNull(form.getField(k)).setValue(v)}
            form.flatten()
        }
        h.cambio?.let{(antes,despues)->
            // Solo cadenas simples Tj con una fuente estándar. Nunca tapar el texto anterior.
            val parser=PDFStreamParser(page)
            parser.parse()
            val tokens=parser.tokens
            var fuente:COSName?=null
            var encontrado=false
            for(i in 2 until tokens.size){
                val op=tokens[i] as? Operator ?:continue
                if(op.name=="Tf")fuente=tokens[i-2] as? COSName
                if(op.name!="Tj")continue
                val s=tokens[i-1] as? COSString ?:continue
                val font=page.resources.getFont(fuente ?:continue) ?:continue
                if(!font.isStandard14() || !s.bytes.contentEquals(font.encode(antes)))continue
                require(!encontrado){"Hay varias coincidencias idénticas"}
                require(font.getStringWidth(despues)<=font.getStringWidth(antes)+1){"El texto nuevo excede el ancho disponible"}
                s.setValue(font.encode(despues))
                encontrado=true
            }
            require(encontrado){"Selecciona un fragmento Tj completo con fuente estándar"}
            val stream=PDStream(d)
            stream.createOutputStream(COSName.FLATE_DECODE).use{ContentStreamWriter(it).writeTokens(tokens)}
            page.setContents(stream)
        }
        return ByteArrayOutputStream().also{d.save(it)}.toByteArray()
    }
}
internal fun Archivo.campos(h:Hoja):Map<String,String> = PDDocument.load(leer(h.origen)).use{d->
    d.documentCatalog.acroForm?.fieldTree?.associate{it.fullyQualifiedName to it.valueAsString}.orEmpty()
}
internal fun Archivo.extraer(h:Hoja):String {
    require(h.capas.none{it.modo=="Ocultar"}){"La página contiene zonas ocultas"}
    val inicial=when{
        h.texto.isNotBlank()->h.texto
        h.tipo=="pdf" && h.esquinas.isEmpty()->PDDocument.load(if(h.cambio!=null || h.campos.isNotEmpty())editar(h) else leer(h.origen)).use{
            PDFTextStripper().apply{startPage=h.pagina+1;endPage=h.pagina+1}.getText(it)
        }
        else->""
    }
    return (listOf(inicial)+h.capas.filter{it.modo=="Texto" || it.modo=="Marca"}.map{it.datos}).joinToString("\n").trim()
}
internal data class Salida(val formato:String="PDF",val calidad:Int=86,val papel:String="Original",val numerar:Boolean=false)
internal fun Hoja.directa()=tipo=="pdf" && filtro=="Original" && esquinas.isEmpty() && capas.isEmpty() && texto.isEmpty()

private fun Archivo.escribirPdf(hojas:List<Hoja>,s:Salida,out:OutputStream,aviso:(Int)->Unit){
    val fuentes=mutableMapOf<String,PDDocument>()
    try {
        PDDocument().use{doc->
            val font by lazy {ctx.assets.open("editor/DejaVuSans.ttf").use{PDType0Font.load(doc,it)}}
            hojas.forEachIndexed{i,h->
                aviso(i+1)
                if(h.directa() && s.formato=="PDF" && s.papel=="Original" && !s.numerar){
                    val key=if(h.cambio==null && h.campos.isEmpty())h.origen else "editado$i"
                    val origen=fuentes.getOrPut(key){PDDocument.load(if(key==h.origen)leer(key) else editar(h))}
                    val p=origen.getPage(h.pagina)
                    val copia=doc.importPage(p)
                    copia.resources=p.resources
                    copia.rotation=(p.rotation+h.giro)%360
                }else{
                    val b=imagen(h,if(s.calidad<60)1150 else 2000)
                    val tam=when(s.papel){
                        "A4"->PDRectangle.A4
                        "Carta"->PDRectangle.LETTER
                        else->PDRectangle(595f,595f*b.height/b.width)
                    }
                    val p=PDPage(tam)
                    doc.addPage(p)
                    val escala=min(tam.width/b.width,tam.height/b.height)
                    val w=b.width*escala
                    val alto=b.height*escala
                    val x=(tam.width-w)/2
                    val y=(tam.height-alto)/2
                    PDPageContentStream(doc,p).use{c->
                        c.drawImage(JPEGFactory.createFromImage(doc,b,s.calidad/100f),x,y,w,alto)
                        if(s.numerar){
                            c.beginText()
                            c.setFont(font,11f)
                            c.newLineAtOffset(tam.width/2,12f)
                            c.showText((i+1).toString())
                            c.endText()
                        }
                        if(h.capas.none{it.modo=="Ocultar"} && s.formato!="PDF plano"){
                            val texto=extraer(h)
                            val palabras=texto.trim().split(Regex("\\s+"))
                            if(texto.isNotBlank() && h.cajas.size==palabras.size*4 && h.texto.isNotBlank()){
                                palabras.forEachIndexed{j,palabra->
                                    val k=j*4
                                    val cadena=palabra.filter{it.code in 32..126 || it.code in 160..255}
                                    if(cadena.isNotBlank()){
                                        val pt=max(.5f,h.cajas[k+3]*alto)
                                        val ancho=max(.01f,font.getStringWidth(cadena)*pt/1000f)
                                        c.beginText()
                                        c.setRenderingMode(RenderingMode.NEITHER)
                                        c.setFont(font,pt)
                                        c.setHorizontalScaling((100f*h.cajas[k+2]*w/ancho).coerceIn(5f,500f))
                                        c.newLineAtOffset(x+h.cajas[k]*w,y+alto*(1-h.cajas[k+1])-.88f*pt)
                                        c.showText(cadena)
                                        c.endText()
                                    }
                                }
                            }else if(texto.isNotBlank()){
                                val lineas=texto.lines().flatMap{it.chunked(85)}
                                val pt=min(w/65,alto/(lineas.size+2))
                                c.beginText()
                                c.setRenderingMode(RenderingMode.NEITHER)
                                c.setFont(font,pt)
                                c.newLineAtOffset(x,y+alto-pt)
                                lineas.forEach{linea->
                                    c.showText(linea.map{if(it.code in 32..126 || it.code in 160..255)it else ' '}.joinToString(""))
                                    c.newLineAtOffset(0f,-pt)
                                }
                                c.endText()
                            }
                        }
                    }
                    b.recycle()
                }
            }
            doc.save(object:FilterOutputStream(out){ override fun close(){flush()}
                override fun write(bytes:ByteArray,off:Int,len:Int){out.write(bytes,off,len)} })
        }
    }finally{fuentes.values.forEach{it.close()}}
}
internal fun Archivo.exportar(hojas:List<Hoja>,s:Salida,out:OutputStream,aviso:(Int)->Unit){
    val f=s.formato
    val cubrir=hojas.any{h->h.capas.any{it.modo=="Ocultar"}}
    if(cubrir && f in listOf("PDF","Comprimir")){
        escribirPdf(hojas,s.copy(formato="PDF plano"),out,aviso)
        return
    }
    require(hojas.isNotEmpty())
    when(f){
        "PDF","PDF plano","Comprimir"->escribirPdf(hojas,s,out,aviso)
        "TXT","HTML","MD"->{
            val textos=hojas.mapIndexed{i,h->aviso(i+1);extraer(h)}
            require(textos.any{it.isNotBlank()}){"No hay texto. Ejecuta OCR primero."}
            val result=textos.mapIndexed{i,t->when(f){
                "HTML"->"<h2>Página "+(i+1)+"</h2><pre>"+android.text.TextUtils.htmlEncode(t)+"</pre>"
                "MD"->"## Página "+(i+1)+"\n\n"+t
                else->t
            }}.joinToString("\n\n",if(f=="HTML")"<!doctype html><meta charset=utf-8>" else "")
            out.write(result.toByteArray())
        }
        else->{
            fun parte(i:Int,h:Hoja,destino:OutputStream){
                aviso(i+1)
                if(f=="Dividir"){
                    escribirPdf(listOf(h),s.copy(formato=if(cubrir)"PDF plano" else "PDF"),destino){}
                }else{
                    val b=imagen(h,2000)
                    @Suppress("DEPRECATION")
                    val tipo=when(f){"PNG"->Bitmap.CompressFormat.PNG;"JPG"->Bitmap.CompressFormat.JPEG;else->Bitmap.CompressFormat.WEBP}
                    check(b.compress(tipo,s.calidad,destino))
                    b.recycle()
                }
            }
            if(hojas.size==1 && f!="Dividir")parte(0,hojas.first(),out)
            else ZipOutputStream(out).use{zip->
                hojas.forEachIndexed{i,h->
                    val ext=if(f=="Dividir")"pdf" else f.lowercase()
                    zip.putNextEntry(ZipEntry("pagina_"+(i+1).toString().padStart(3,'0')+"."+ext))
                    parte(i,h,zip)
                    zip.closeEntry()
                }
            }
        }
    }
}
internal fun indices(rango:String,n:Int):List<Int>{
    if(rango.isBlank())return (0 until n).toList()
    val resultado=mutableListOf<Int>()
    for(t in rango.split(',')){
        val partes=t.trim().split('-')
        require(partes.size in 1..2)
        val a=partes.first().trim().toInt()
        val b=partes.last().trim().toInt()
        require(a in 1..n && b in a..n && resultado.size+b-a+1<=300)
        resultado.addAll((a-1 until b))
    }
    return resultado
}
