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
    val cambio:Pair<String,String>?=null, val cajas:List<Float> = emptyList())
internal data class Proyecto(val id:String=uid(), val nombre:String="Documento", val hojas:List<Hoja>,
    val carpeta:String="", val estrella:Boolean=false, val protegido:Boolean=false, val ultima:Int=0)

private fun JSONArray.numeros()=List(length()){getDouble(it).toFloat()}
internal fun Proyecto.json():ByteArray {
    val paginas=JSONArray()
    hojas.forEach { h ->
        val capas=JSONArray()
        h.capas.forEach { capas.put(JSONArray().put(it.modo).put(it.datos).put(JSONArray(it.puntos)).put(it.tam).put(it.color).put(it.negrita).put(it.cursiva)) }
        paginas.put(JSONObject().put("id",h.origen).put("t",h.tipo).put("p",h.pagina).put("r",h.giro)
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
    return Proyecto(id,j.getString("nombre"),List(a.length()){i->
        val p=a.getJSONObject(i)
        val l=p.getJSONArray("l")
        val campos=p.getJSONObject("campos")
        Hoja(p.getString("id"),p.getString("t"),p.getInt("p"),p.getInt("r"),p.getString("f"),
            p.getJSONArray("e").numeros(),List(l.length()){k->
                val c=l.getJSONArray(k)
                Capa(c.getString(0),c.getString(1),c.getJSONArray(2).numeros(),c.getInt(3),c.optInt(4,0),c.optBoolean(5,false),c.optBoolean(6,false))
            },p.getString("o"), campos.keys().asSequence().associateWith{campos.getString(it)},
            if(p.has("a")) p.getString("a") to p.getString("b") else null,p.optJSONArray("cajas")?.numeros().orEmpty())
    },j.getString("grupo"),j.getBoolean("favorito"),j.getBoolean("protegido"),j.optInt("ultima",0))
}

// Cada archivo se autentica junto con su ruta relativa. El catálogo tampoco contiene nombres en claro.
internal class Archivo(val ctx:Context) {
    private val base=File(ctx.noBackupFilesDir,"documentos-v1").apply{mkdirs()}
    private val llave:SecretKey by lazy {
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
    fun guardar(p:Proyecto){
        validarCantidad(p.hojas.size)
        escribir(p.id+"/estado",p.json())
    }
    var ilegibles=0
        private set
    fun borrar(p:Proyecto){check(File(base,p.id).deleteRecursively())}
    fun listar():List<Proyecto>{
        PDFBoxResourceLoader.init(ctx)
        val viejo=System.currentTimeMillis()-3600000
        File(ctx.cacheDir,"tomas").listFiles()?.filter{it.lastModified()<viejo}?.forEach{it.delete()}
        ctx.cacheDir.listFiles()?.filter{it.name.matches(Regex("(salida|hoja)[0-9]+[.](tmp|pdf)")) && it.lastModified()<viejo}?.forEach{it.delete()}
        ilegibles=0
        return base.listFiles().orEmpty().filter{it.isDirectory && (File(it,"estado").exists() || File(it,"estado.bak").exists())}
            .sortedByDescending{File(it,"estado").lastModified()}.mapNotNull{ dir->
                try{
                    leerProyecto(dir.name,leer(dir.name+"/estado")).also{validarCantidad(it.hojas.size)}
                }catch(_:Exception){ilegibles++;null}
            }
    }
    fun fuente(id:String,bytes:ByteArray):String {
        val ruta=id+"/"+uid()
        escribir(ruta,bytes)
        return ruta
    }
    fun importar(p:Proyecto,uris:List<Uri>,clave:String):Proyecto {
        var protegido=p.protegido
        val extras=mutableListOf<Hoja>()
        val nuevas=mutableListOf<String>()
        try {
            for(uri in uris) {
                val datos=ctx.contentResolver.openInputStream(uri)!!.use { entrada ->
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
                val mime=ctx.contentResolver.getType(uri).orEmpty()
                if(mime=="application/pdf" || String(datos,0,minOf(datos.size,5),Charsets.US_ASCII)=="%PDF-"){
                    PDDocument.load(datos.inputStream(),clave).use { doc ->
                        require(doc.numberOfPages in 1..300){"El PDF debe tener entre 1 y 300 páginas"}
                        val contenido=if(doc.isEncrypted){
                            require(doc.currentAccessPermission.canModify()){"El PDF no permite cambios"}
                            protegido=true
                            doc.setAllSecurityToBeRemoved(true)
                            java.io.ByteArrayOutputStream().also{doc.save(it)}.toByteArray()
                        }else datos
                        val ruta=fuente(p.id,contenido)
                        nuevas.add(ruta)
                        repeat(doc.numberOfPages){extras.add(Hoja(ruta,"pdf",it))}
                    }
                }else if(mime.startsWith("text/") || uri.lastPathSegment?.endsWith(".txt")==true){
                    require(datos.size<=150000)
                    String(datos,Charsets.UTF_8).lines().flatMap{it.chunked(55).ifEmpty{listOf("")}}.chunked(36).forEach{
                        extras.add(Hoja(capas=listOf(Capa("Texto",it.joinToString("\n"),listOf(.06f,.07f),14))))
                    }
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
