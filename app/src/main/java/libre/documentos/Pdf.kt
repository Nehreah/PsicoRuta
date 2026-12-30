package libre.documentos

import android.graphics.Bitmap
import com.tom_roush.pdfbox.pdmodel.*
import com.tom_roush.pdfbox.io.MemoryUsageSetting
import com.tom_roush.pdfbox.multipdf.PDFCloneUtility
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.pdmodel.common.PDStream
import com.tom_roush.pdfbox.pdmodel.graphics.image.JPEGFactory
import com.tom_roush.pdfbox.pdmodel.font.PDType0Font
import com.tom_roush.pdfbox.pdmodel.graphics.state.RenderingMode
import com.tom_roush.pdfbox.text.PDFTextStripper
import com.tom_roush.pdfbox.pdfparser.PDFStreamParser
import com.tom_roush.pdfbox.pdfwriter.ContentStreamWriter
import com.tom_roush.pdfbox.cos.*
import com.tom_roush.pdfbox.cos.COSName
import com.tom_roush.pdfbox.contentstream.operator.Operator
import java.io.*
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.math.*

internal fun Char.admitidoEnPdf()=code in 32..126 || code in 160..383 ||
    code in 0x2010..0x2015 || code in 0x2018..0x201a || code in 0x201c..0x201e ||
    this in "•…€™−≠≤≥"

internal fun Archivo.editar(h:Hoja):ByteArray {
    PDDocument.load(leer(h.origen)).use { d->
        val page=d.getPage(h.pagina)
        val form=d.documentCatalog.acroForm
        if(h.campos.isNotEmpty()){
            requireNotNull(form)
            h.campos.forEach{(k,v)->requireNotNull(form.getField(k)).setValue(v)}
            form.flatten()
        }
        for((antes,despues) in h.previos+listOfNotNull(h.cambio)){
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
internal data class Salida(val formato:String="PDF",val calidad:Int=86,val papel:String="Original",val numerar:Boolean=false,val corte:Int=0,val nombreParte:String="",val paginas:List<Int> = emptyList()):java.io.Serializable
internal fun Hoja.directa()=tipo=="pdf" && acabado.forma=="Rectangular" && filtro=="Original" && esquinas.isEmpty() && capas.isEmpty() && texto.isEmpty()

// importPage conserva referencias indirectas. No copiar destinos, adjuntos ni el árbol del PDF original.
private fun PDPage.aislarPagina(revisados:MutableSet<COSBase>){
    val pagina=cosObject
    val claves=listOf("Type","Parent","Contents","Resources","MediaBox","CropBox","TrimBox",
        "ArtBox","BleedBox","Rotate","UserUnit","Group","Annots")
    pagina.keySet().toList().filterNot{it.name in claves}.forEach{pagina.removeItem(it)}
    val originales=pagina.getDictionaryObject(COSName.ANNOTS) as? COSArray
    pagina.removeItem(COSName.ANNOTS)
    if(originales!=null){
        val visibles=COSArray()
        for(i in 0 until originales.size()){
            val original=originales.getObject(i) as? COSDictionary ?: continue
            val tipo=original.getNameAsString(COSName.SUBTYPE)
            if(tipo in listOf("Link","Popup","FileAttachment","Movie","Sound","Screen","RichMedia","3D"))continue
            val nota=COSDictionary(original)
            for(clave in listOf("P","Parent","Popup","IRT","Dest","A","AA","PA","FS","StructParent","V","DV","Kids","XFA")){
                nota.removeItem(COSName.getPDFName(clave))
            }
            visibles.add(nota)
        }
        if(visibles.size()>0)pagina.setItem(COSName.ANNOTS,visibles)
    }
    // Rechazar árboles de páginas ocultos en recursos no estándar. Cada objeto se revisa una vez.
    fun revisar(obj:COSBase?,nivel:Int){
        if(obj !is COSDictionary && obj !is COSArray && obj !is COSObject)return
        if(!revisados.add(obj))return
        require(nivel<96){"PDF demasiado complejo. Usa PDF plano."}
        when(obj){
            is COSObject->revisar(obj.getObject(),nivel+1)
            is COSArray->for(i in 0 until obj.size())revisar(obj.get(i),nivel+1)
            is COSDictionary->{
                require(obj.getNameAsString(COSName.TYPE) !in listOf("Page","Pages","Catalog","EmbeddedFile")){
                    "El PDF enlaza otras páginas o archivos. Usa PDF plano."
                }
                for(k in obj.keySet())revisar(obj.getItem(k),nivel+1)
            }
        }
    }
    for(k in pagina.keySet())if(k!=COSName.PARENT)revisar(pagina.getItem(k),0)
}

private fun Hoja.claveFuente()=copy(pagina=if(cambio==null)0 else pagina,giro=0,cajas=emptyList())

private fun Archivo.escribirPdf(hojas:List<Hoja>,s:Salida,out:OutputStream,
    reutilizables:MutableMap<Hoja,PDDocument>?=null,aviso:(Int)->Unit){
    val fuentes=reutilizables ?: mutableMapOf<Hoja,PDDocument>()
    try {
        val memoria=MemoryUsageSetting.setupMixed(12L*1024*1024).setTempDir(cachePdf)
        PDDocument(memoria).use{doc->
            var clonar=PDFCloneUtility(doc)
            val revisados=java.util.Collections.newSetFromMap(java.util.IdentityHashMap<COSBase,Boolean>())
            val font by lazy {ctx.assets.open("editor/DejaVuSans.ttf").use{PDType0Font.load(doc,it)}}
            hojas.forEachIndexed{i,h->
                aviso(i+1)
                if(h.directa() && s.formato=="PDF" && s.papel=="Original" && !s.numerar){
                    // Los campos pertenecen al documento. Una corrección de texto pertenece a una página.
                    val key=h.claveFuente()
                    if(fuentes.isNotEmpty() && key !in fuentes){
                        fuentes.values.forEach{it.close()}
                        fuentes.clear()
                        revisados.clear()
                        clonar=PDFCloneUtility(doc)
                    }
                    val origen=fuentes.getOrPut(key){
                        PDDocument.load(if(h.cambio==null && h.campos.isEmpty())leer(h.origen) else editar(h))
                    }
                    val p=origen.getPage(h.pagina)
                    // Desvincular la página y sus recursos antes de cerrar el archivo de entrada.
                    val copia=PDPage(COSDictionary(p.cosObject))
                    copia.cosObject.removeItem(COSName.PARENT)
                    copia.mediaBox=p.mediaBox
                    copia.cropBox=p.cropBox
                    copia.resources=p.resources
                    copia.rotation=(p.rotation+h.giro)%360
                    copia.aislarPagina(revisados)
                    val contenido=clonar.cloneForNewDocument(copia.cosObject) as COSDictionary
                    doc.addPage(PDPage(contenido))
                }else{
                    if(fuentes.isNotEmpty()){
                        fuentes.values.forEach{it.close()}
                        fuentes.clear()
                        revisados.clear()
                        clonar=PDFCloneUtility(doc)
                    }
                    val b=imagen(h,if(s.calidad<60)1150 else 2000)
                    try{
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
                        if(h.capas.none{it.modo=="Ocultar"} && s.formato!="PDF plano" && h.acabado.forma=="Rectangular"){
                            val texto=extraer(h)
                            val palabras=if(h.cajas.isEmpty())emptyList() else texto.trim().split(Regex("\\s+"))
                            if(palabras.isNotEmpty() && texto.isNotBlank() && h.cajas.size==palabras.size*4 && h.texto.isNotBlank()){
                                palabras.forEachIndexed{j,palabra->
                                    val k=j*4
                                    val cadena=palabra.filter{it.admitidoEnPdf()}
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
                                    c.showText(linea.map{if(it.admitidoEnPdf())it else ' '}.joinToString(""))
                                    c.newLineAtOffset(0f,-pt)
                                }
                                c.endText()
                            }
                        }
                    }
                    }finally{b.recycle()}
                }
            }
            doc.save(object:FilterOutputStream(out){ override fun close(){flush()}
                override fun write(bytes:ByteArray,off:Int,len:Int){out.write(bytes,off,len)} })
        }
    }finally{if(reutilizables==null)fuentes.values.forEach{it.close()}}
}
internal fun Archivo.exportar(hojas:List<Hoja>,s:Salida,out:OutputStream,aviso:(Int)->Unit){
    require(hojas.size in 1..300)
    val f=s.formato
    val cubrir=hojas.any{h->h.capas.any{it.modo=="Ocultar"}}
    if(cubrir && f in listOf("PDF","Comprimir")){
        escribirPdf(hojas,s.copy(formato="PDF plano"),out,aviso=aviso)
        return
    }
    when(f){
        "Dividir"->{
            require(s.paginas.isEmpty() || (s.paginas.size==hojas.size && s.paginas.all{it in 0..299}))
            // Solo se conserva el origen de las páginas consecutivas del mismo documento.
            val abiertas=mutableMapOf<Hoja,PDDocument>()
            try{
                ZipOutputStream(out).use{zip->
                    val parte=s.copy(formato=if(cubrir)"PDF plano" else "PDF")
                    hojas.forEachIndexed{i,h->
                        aviso(i+1)
                        if(abiertas.isNotEmpty() && (!h.directa() || h.claveFuente() !in abiertas)){
                            abiertas.values.forEach{it.close()}
                            abiertas.clear()
                        }
                        zip.putNextEntry(ZipEntry(nombreExtraido(i,s.paginas.getOrNull(i) ?: i)))
                        escribirPdf(listOf(h),parte,zip,abiertas){}
                        zip.closeEntry()
                    }
                }
            }finally{abiertas.values.forEach{it.close()}}
        }
        "Corte"->{
            val partes=cortar(hojas.size,s.corte)
            ZipOutputStream(out).use{zip->
                for(r in partes){
                    zip.putNextEntry(ZipEntry(etiquetaParte(r)+".pdf"))
                    escribirPdf(hojas.subList(r.first,r.last+1),s.copy(formato=if(cubrir)"PDF plano" else "PDF"),zip){aviso(r.first+it)}
                    zip.closeEntry()
                }
            }
        }
        "PDF","PDF plano","Comprimir"->escribirPdf(hojas,s,out,aviso=aviso)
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
            require(f in listOf("PNG","JPG","WEBP")){"Formato de exportación no compatible"}
            fun parte(i:Int,h:Hoja,destino:OutputStream){
                aviso(i+1)
                val b=imagen(h,2000,permitirAlfa=f=="PNG")
                @Suppress("DEPRECATION")
                val tipo=when(f){"PNG"->Bitmap.CompressFormat.PNG;"JPG"->Bitmap.CompressFormat.JPEG;else->Bitmap.CompressFormat.WEBP}
                try{check(b.compress(tipo,s.calidad,destino))}finally{b.recycle()}
            }
            if(hojas.size==1)parte(0,hojas.first(),out)
            else ZipOutputStream(out).use{zip->
                hojas.forEachIndexed{i,h->
                    val nombre="pagina_"+(i+1).toString().padStart(3,'0')+"."+f.lowercase()
                    zip.putNextEntry(ZipEntry(nombre))
                    parte(i,h,zip)
                    zip.closeEntry()
                }
            }
        }
    }
}
internal fun indices(rango:String,n:Int):List<Int>{
    if(rango.isBlank())return (0 until n).toList()
    require(rango.length<=4096){"Rango demasiado largo"}
    val resultado=mutableListOf<Int>()
    for(t in rango.split(',')){
        val partes=t.trim().split('-')
        require(partes.size in 1..2)
        val a=partes.first().trim().toInt()
        val b=partes.last().trim().toInt()
        require(a in 1..n && b in a..n && b-a+1<=300-resultado.size)
        resultado.addAll((a-1 until b))
    }
    return resultado
}
