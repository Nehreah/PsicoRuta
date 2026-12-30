package libre.documentos

import android.content.Context
import android.net.Uri
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.KeyStore
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

internal fun uid() = UUID.randomUUID().toString()
internal data class Capa(val modo:String, val datos:String, val puntos:List<Float>, val tam:Int=18, val color:Int=0, val negrita:Boolean=false, val cursiva:Boolean=false)
internal data class Hoja(val origen:String="", val tipo:String="blanco", val pagina:Int=0,
    val giro:Int=0, val filtro:String="Original", val esquinas:List<Float> = emptyList(),
    val capas:List<Capa> = emptyList(), val texto:String="", val campos:Map<String,String> = emptyMap(),
    val cambio:Pair<String,String>?=null, val cajas:List<Float> = emptyList(),
    val previos:List<Pair<String,String>> = emptyList(),val textoBase:String?=null,val orientacion:Int=1,val acabado:Acabado=Acabado()){
    fun corregir(antes:String,nuevo:String)=copy(cambio=antes to nuevo,
        previos=previos+listOfNotNull(cambio),texto="",cajas=emptyList())
}
internal data class Proyecto(val id:String=uid(), val nombre:String="Documento", val hojas:List<Hoja>,
    val carpeta:String="", val estrella:Boolean=false, val protegido:Boolean=false, val ultima:Int=0)

private fun JSONArray.numeros()=List(length()){getDouble(it).toFloat()}
internal fun Proyecto.json():ByteArray {
    val paginas=JSONArray()
    hojas.forEach { h ->
        val capas=JSONArray()
        h.capas.forEach { capas.put(JSONArray().put(it.modo).put(it.datos).put(JSONArray(it.puntos)).put(it.tam).put(it.color).put(it.negrita).put(it.cursiva)) }
        val previos=JSONArray()
        h.previos.forEach{previos.put(JSONArray().put(it.first).put(it.second))}
        paginas.put(JSONObject().put("acabado",h.acabado.json()).put("orientacion",h.orientacion).put("textoBase",h.textoBase).put("previos",previos).put("id",h.origen).put("t",h.tipo).put("p",h.pagina).put("r",h.giro)
            .put("f",h.filtro).put("e",JSONArray(h.esquinas)).put("l",capas).put("o",h.texto).put("cajas",JSONArray(h.cajas))
            .put("campos",JSONObject(h.campos)).put("a",h.cambio?.first).put("b",h.cambio?.second))
    }
    return JSONObject().put("v",1).put("nombre",nombre).put("hojas",paginas).put("grupo",carpeta)
        .put("ultima",ultima).put("favorito",estrella).put("protegido",protegido).toString().toByteArray()
}
internal fun leerProyecto(id:String, bytes:ByteArray):Proyecto {
    val j=JSONObject(String(bytes,Charsets.UTF_8))
    require(j.getInt("v")==1)
    val a=j.getJSONArray("hojas")
    validarCantidad(a.length())
    return Proyecto(id,j.getString("nombre"),List(a.length()){i->
        val p=a.getJSONObject(i)
        val l=p.getJSONArray("l")
        val campos=p.getJSONObject("campos")
        Hoja(p.getString("id"),p.getString("t"),p.getInt("p"),p.getInt("r"),p.getString("f"),
            p.getJSONArray("e").numeros(),List(l.length()){k->
                val c=l.getJSONArray(k)
                Capa(c.getString(0),c.getString(1),c.getJSONArray(2).numeros(),c.getInt(3),c.optInt(4,0),c.optBoolean(5,false),c.optBoolean(6,false))
            },p.getString("o"), campos.keys().asSequence().associateWith{campos.getString(it)},
            if(p.has("a")) p.getString("a") to p.getString("b") else null,p.optJSONArray("cajas")?.numeros().orEmpty(),
            p.optJSONArray("previos")?.let{datos->List(datos.length()){k->
                val par=datos.getJSONArray(k)
                par.getString(0) to par.getString(1)
            }}.orEmpty(),if(p.isNull("textoBase"))null else p.getString("textoBase"),p.optInt("orientacion",1),leerAcabado(p.optJSONObject("acabado")))
    },j.getString("grupo"),j.getBoolean("favorito"),j.getBoolean("protegido"),j.optInt("ultima",0).coerceIn(0,a.length()-1)).also{proyecto->
        for(h in proyecto.hojas){
            require(h.orientacion in 1..8 && h.pagina>=0 && h.giro in listOf(0,90,180,270))
            require(h.esquinas.isEmpty() || marcoValido(h.esquinas))
            h.capas.forEach{it.validar()}
        }
    }
}

// Una generación adicional de metadatos. Las imágenes y los PDF de origen no se duplican.
internal fun Proyecto.respaldo(datos:ByteArray=json()):ByteArray{
    val salida=java.io.ByteArrayOutputStream()
    java.util.zip.GZIPOutputStream(salida).use{it.write(datos)}
    return salida.toByteArray()
}
// No restaurar por accidente una hoja eliminada ni una versión anterior a una ocultación.
internal fun Proyecto.versionDeRespaldo(previo:Proyecto?):Proyecto{
    if(previo==null || previo.hojas==hojas || previo.hojas.size>hojas.size)return this
    if(hojas.any{h->h.capas.any{it.modo=="Ocultar"}})return this
    return previo
}
internal fun cargarEstado(id:String,datos:(String)->ByteArray):Pair<Proyecto,Boolean>{
    return try{
        leerProyecto(id,datos("estado")) to false
    }catch(_:Exception){
        val bytes=java.util.zip.GZIPInputStream(datos("anterior").inputStream()).use{it.readBytes()}
        leerProyecto(id,bytes) to true
    }
}
internal fun Capa.validar(){
    val minimo=if(modo in listOf("Imagen","Texto","Marca"))2 else 4
    require(puntos.size>=minimo && puntos.size%2==0 && puntos.all{it in 0f..1f}){"Coordenadas de capa no válidas."}
}
private val accesoArchivo=Any()

// Cada archivo se autentica junto con su ruta relativa. El catálogo tampoco contiene nombres en claro.
internal class Archivo(val ctx:Context) {
    val cachePdf:File get()=File(ctx.cacheDir,"editor-pdf").apply{mkdirs()}
    private val base=File(ctx.noBackupFilesDir,"documentos-v1").apply{mkdirs()}
    private val llave:SecretKey by lazy(accesoArchivo){
        val alias="documentos.v1"
        val ks=KeyStore.getInstance("AndroidKeyStore").apply{load(null)}
        (ks.getKey(alias,null) as? SecretKey) ?: KeyGenerator.getInstance("AES","AndroidKeyStore").run {
            init(KeyGenParameterSpec.Builder(alias,KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes("GCM").setEncryptionPaddings("NoPadding").build())
            generateKey()
        }
    }
    private fun escribir(ruta:String, datos:ByteArray) {
        val f=File(base,ruta)
        f.parentFile!!.mkdirs()
        val motor=Cipher.getInstance("AES/GCM/NoPadding")
        motor.init(Cipher.ENCRYPT_MODE,llave)
        motor.updateAAD(ruta.toByteArray())
        val atom=AtomicFile(f)
        val out=atom.startWrite()
        try {
            out.write(motor.iv)
            out.write(motor.doFinal(datos))
            out.fd.sync()
            atom.finishWrite(out)
        } catch(e:Throwable){atom.failWrite(out);throw e}
    }
    fun leer(ruta:String):ByteArray {
        val datos=AtomicFile(File(base,ruta)).readFully()
        require(datos.size>=28){"Archivo incompleto"}
        val motor=Cipher.getInstance("AES/GCM/NoPadding")
        motor.init(Cipher.DECRYPT_MODE,llave,GCMParameterSpec(128,datos,0,12))
        motor.updateAAD(ruta.toByteArray())
        return motor.doFinal(datos,12,datos.size-12)
    }
    fun guardar(p:Proyecto,previo:Proyecto?=null)=synchronized(accesoArchivo){
        validarCantidad(p.hojas.size)
        require(previo==null || previo.id==p.id)
        val datos=p.json()
        val seguridad=p.versionDeRespaldo(previo)
        escribir(p.id+"/anterior",if(seguridad===p)p.respaldo(datos) else seguridad.respaldo())
        escribir(p.id+"/estado",datos)
    }
    private val recuperaciones=mutableSetOf<String>()
    val recuperados get()=recuperaciones.size
    fun fueRecuperado(id:String)=id in recuperaciones
    var ilegibles=0
        private set
    fun borrar(p:Proyecto)=synchronized(accesoArchivo){check(File(base,p.id).deleteRecursively())}
    fun listar(capturaActiva:String=""):List<Proyecto>{
        PDFBoxResourceLoader.init(ctx)
        val viejo=System.currentTimeMillis()-3600000
        cachePdf.listFiles()?.filter{it.isFile && it.lastModified()<viejo}?.forEach{it.delete()}
        File(ctx.cacheDir,"copias-editor").listFiles()?.filter{it.lastModified()<viejo}?.forEach{it.deleteRecursively()}
        File(ctx.cacheDir,"tomas").listFiles()?.filter{it.name!=capturaActiva && it.lastModified()<viejo}?.forEach{it.delete()}
        ctx.cacheDir.listFiles()?.filter{it.name.matches(Regex("(salida|hoja|word)[0-9]+[.](tmp|pdf)")) && it.lastModified()<viejo}?.forEach{it.delete()}
        ilegibles=0
        recuperaciones.clear()
        return base.listFiles().orEmpty().filter{dir->dir.isDirectory &&
            listOf("estado","estado.bak","anterior","anterior.bak").any{File(dir,it).isFile}}
            .sortedByDescending{File(it,"estado").lastModified()}.mapNotNull{ dir->
                try{
                    val (p,recuperado)=synchronized(accesoArchivo){
                        cargarEstado(dir.name){leer(dir.name+"/"+it)}
                    }
                    if(recuperado)recuperaciones.add(dir.name)
                    p
                }catch(_:Exception){ilegibles++;null}
            }
    }
    fun fuente(id:String,bytes:ByteArray):String {
        val ruta=id+"/"+uid()
        escribir(ruta,bytes)
        return ruta
    }
    fun importar(p:Proyecto,uris:List<Uri>,clave:String,soloImagen:Boolean=false):Proyecto {
        var protegido=p.protegido
        val extras=mutableListOf<Hoja>()
        val nuevas=mutableListOf<String>()
        try {
            require(uris.size<=300-p.hojas.size){"La selección supera el límite de 300 páginas."}
            for(uri in uris) {
                validarCantidad(p.hojas.size+extras.size+1)
                val datos=requireNotNull(ctx.contentResolver.openInputStream(uri)){"Archivo no disponible"}.use { entrada ->
                    val buf=ByteArray(65536)
                    val out=java.io.ByteArrayOutputStream()
                    while(true){
                        val n=entrada.read(buf)
                        if(n<0)break
                        require(out.size()+n<=32*1024*1024){"El archivo supera 32 MiB"}
                        out.write(buf,0,n)
                    }
                    out.toByteArray()
                }
                require(datos.isNotEmpty()){"El archivo está vacío."}
                val mime=ctx.contentResolver.getType(uri).orEmpty()
                if(soloImagen){
                    decodificar(datos,96).recycle()
                    val ruta=fuente(p.id,datos)
                    nuevas.add(ruta)
                    extras.add(Hoja(ruta,"imagen"))
                    continue
                }
                if(mime=="application/pdf" || String(datos,0,minOf(datos.size,5),Charsets.US_ASCII)=="%PDF-"){
                    PDDocument.load(datos,clave).use { doc ->
                        require(doc.numberOfPages in 1..300){"El PDF debe tener entre 1 y 300 páginas"}
                        validarCantidad(p.hojas.size+extras.size+doc.numberOfPages)
                        val contenido=if(doc.isEncrypted){
                            require(doc.currentAccessPermission.canModify()){"El PDF no permite cambios"}
                            protegido=true
                            doc.setAllSecurityToBeRemoved(true)
                            java.io.ByteArrayOutputStream().also{doc.save(it)}.toByteArray()
                        }else datos
                        require(contenido.size<=32*1024*1024){"El PDF procesado supera 32 MiB."}
                        val ruta=fuente(p.id,contenido)
                        nuevas.add(ruta)
                        repeat(doc.numberOfPages){extras.add(Hoja(ruta,"pdf",it))}
                    }
                }else if(mime==WORD || datos.take(4)==listOf<Byte>(80,75,3,4)){
                    val tmp=File.createTempFile("word",".tmp",ctx.cacheDir)
                    val texto=try{
                        tmp.writeBytes(datos)
                        leerWord(tmp)
                    }catch(e:IllegalArgumentException){throw e}
                    catch(e:Exception){throw IllegalArgumentException("No se pudo abrir el DOCX. Revisa el formato.",e)}
                    finally{tmp.delete()}
                    extras+=hojasTexto(texto,300-p.hojas.size-extras.size)
                }else if(mime=="application/msword"){
                    throw IllegalArgumentException("Convierte el archivo .doc a .docx antes de abrirlo.")
                }else if(mime.startsWith("text/") || uri.lastPathSegment?.endsWith(".txt")==true){
                    require(datos.size<=150000){"El texto supera los 150 000 bytes."}
                    extras+=hojasTexto(String(datos,Charsets.UTF_8),300-p.hojas.size-extras.size)
                }else{
                    decodificar(datos,96).recycle()
                    val ruta=fuente(p.id,datos)
                    nuevas.add(ruta)
                    extras.add(Hoja(ruta,"imagen"))
                }
            }
            require(extras.isNotEmpty() && p.hojas.size+extras.size<=300){"Máximo 300 páginas por proyecto"}
            return p.copy(hojas=p.hojas+extras,protegido=protegido)
        }catch(e:Exception){
            nuevas.forEach{File(base,it).delete()}
            throw e
        }
    }
}
