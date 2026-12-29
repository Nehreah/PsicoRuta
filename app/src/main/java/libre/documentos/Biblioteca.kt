package libre.documentos

import android.graphics.Paint
import java.io.File
import java.io.StringReader
import java.util.zip.ZipFile
import javax.xml.parsers.SAXParserFactory
import org.xml.sax.Attributes
import org.xml.sax.InputSource
import org.xml.sax.helpers.DefaultHandler

internal const val WORD="application/vnd.openxmlformats-officedocument.wordprocessingml.document"

internal fun nombreProyecto(valor:String):String{
    val limpio=valor.trim().replace(Regex("[\\p{Cntrl}]+")," ").trim()
    require(limpio.isNotBlank() && limpio.length<=96){"Usa un nombre de 1 a 96 caracteres."}
    return limpio
}
internal fun nombreDisponible(base:String,lista:List<Proyecto>):String{
    val raiz=base.take(84).dropLastWhile{it.isHighSurrogate()}.replace(Regex("[\\p{Cntrl}]+")," ").trim().ifBlank{"Documento"}
    val usados=lista.map{it.nombre.lowercase()}.toSet()
    if(raiz.lowercase() !in usados)return raiz
    var n=2
    while("${raiz.lowercase()} ($n)" in usados)n++
    return "$raiz ($n)"
}

// Las referencias internas dependen del identificador del proyecto. La copia debe sobrevivir al borrado del original.
internal fun Proyecto.clonar(nuevoId:String,nombre:String,copiar:(String)->String):Proyecto{
    val rutas=mutableMapOf<String,String>()
    fun ruta(r:String)=if(r.isEmpty())"" else rutas.getOrPut(r){copiar(r)}
    return copy(id=nuevoId,nombre=nombreProyecto(nombre),estrella=false,hojas=hojas.map{h->
        h.copy(origen=ruta(h.origen),capas=h.capas.map{c->
            if(c.modo=="Imagen")c.copy(datos=ruta(c.datos))else c
        })
    })
}

internal fun Archivo.duplicar(p:Proyecto,nombre:String):Proyecto{
    val nuevo=uid()
    try{
        val copia=p.clonar(nuevo,nombre){fuente(nuevo,leer(it))}
        guardar(copia)
        return copia
    }catch(e:Exception){
        runCatching{borrar(p.copy(id=nuevo))}
        throw e
    }
}

// Solo se procesa el cuerpo WordprocessingML. Nunca se siguen vínculos ni se extraen rutas del ZIP.
internal fun leerWord(f:File):String{
    val xml=ZipFile(f).use{zip->
        val parte=requireNotNull(zip.getEntry("word/document.xml")){"Selecciona un DOCX válido y sin contraseña."}
        require(parte.size in 1..8388608){"El contenido de Word supera 8 MiB."}
        val bytes=ByteArray(parte.size.toInt())
        java.io.DataInputStream(zip.getInputStream(parte)).use{
            it.readFully(bytes)
            require(it.read()==-1)
        }
        String(bytes,Charsets.UTF_8).removePrefix("\uFEFF")
    }
    require(!xml.contains("<!DOCTYPE",true) && !xml.contains("<!ENTITY",true) && !xml.contains('\u0000')){
        "El archivo Word contiene XML no compatible."
    }
    val texto=StringBuilder()
    val lector=SAXParserFactory.newInstance().apply{isNamespaceAware=true}.newSAXParser().xmlReader
    val manejador=object:DefaultHandler(){
        var contenido=false
        var omitido=0
        fun agregar(s:String){
            require(s.length<=150000-texto.length){"El contenido de Word supera 150 000 caracteres."}
            texto.append(s)
        }
        var profundidad=0
        fun word(uri:String)=uri=="http://schemas.openxmlformats.org/wordprocessingml/2006/main" ||
            uri=="http://purl.oclc.org/ooxml/wordprocessingml/main"
        override fun resolveEntity(publicId:String?,systemId:String?):InputSource=throw IllegalArgumentException("Recurso externo bloqueado")
        override fun startElement(uri:String,localName:String,qName:String,attributes:Attributes){
            require(++profundidad<=128){"Documento demasiado complejo."}
            if(!word(uri))return
            if(localName=="del" || localName=="moveFrom")omitido++
            if(omitido>0)return
            when(localName){
                "t"->contenido=true
                "tab"->agregar("    ")
                "br","cr"->agregar(if(attributes.getValue(uri,"type")=="page")"\u000c" else "\n")
            }
        }
        override fun characters(ch:CharArray,start:Int,length:Int){
            if(contenido && omitido==0){
                require(length<=150000-texto.length){"El contenido de Word supera 150 000 caracteres."}
                texto.append(ch,start,length)
            }
        }
        override fun endElement(uri:String,localName:String,qName:String){
            profundidad--
            if(!word(uri))return
            if(localName=="del" || localName=="moveFrom"){omitido--;return}
            if(omitido>0)return
            if(localName=="t")contenido=false
            if(localName=="p" && texto.lastOrNull()!='\u000c')agregar("\n")
        }
    }
    lector.contentHandler=manejador
    lector.entityResolver=manejador
    lector.parse(InputSource(StringReader(xml)))
    return texto.toString().trim().also{require(it.isNotBlank()){"El DOCX no contiene texto editable."}}
}

internal fun hojaDeTexto(t:String)=Hoja(textoBase=t,capas=listOf(Capa("Texto",t,listOf(.06f,.07f),14)))

internal fun hojasTexto(texto:String,limite:Int):List<Hoja>{
    require(texto.isNotBlank()){"No hay texto para importar."}
    val medida=Paint().apply{textSize=14f}
    val hojas=mutableListOf<Hoja>()
    val lineas=mutableListOf<String>()
    fun pagina(){
        if(lineas.isEmpty())return
        require(hojas.size<limite){"El documento supera el límite de 300 páginas."}
        hojas.add(hojaDeTexto(lineas.joinToString("\n")))
        lineas.clear()
    }
    fun linea(t:String){
        lineas.add(t)
        if(lineas.size==41)pagina()
    }
    texto.split('\u000c').forEach{bloque->
        bloque.lineSequence().forEach{t->
            var inicio=0
            if(t.isEmpty())linea("")
            while(inicio<t.length){
                val cantidad=medida.breakText(t,inicio,minOf(t.length,inicio+256),true,502f,null)
                var fin=inicio+cantidad.coerceAtLeast(1)
                if(fin<t.length && t[fin].isLowSurrogate())fin++
                if(fin<t.length){
                    var espacio=fin-1
                    while(espacio>inicio && t[espacio]!=' ')espacio--
                    if(espacio>inicio)fin=espacio+1
                }
                linea(t.substring(inicio,fin))
                inicio=fin
            }
        }
        pagina()
    }
    return hojas
}
