package libre.documentos

import androidx.test.platform.app.InstrumentationRegistry
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.font.PDType1Font
import java.io.ByteArrayOutputStream
import java.util.zip.ZipInputStream
import org.junit.Assert.*
import org.junit.Test
import kotlin.math.abs
import kotlin.math.max

class EditorTest {
    private val contexto=InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun rangos(){
        assertEquals(listOf(2,0,1,0),indices("3,1-2,1",3))
        listOf("0","5","2-1","1,,3","-1","1-999999").forEach{
            assertTrue(runCatching{indices(it,3)}.isFailure)
        }
    }

    @Test fun originalUnionDivisionCorreccionYCifrado(){
        PDFBoxResourceLoader.init(contexto)
        val archivo=Archivo(contexto)
        val bytes=ByteArrayOutputStream()
        PDDocument().use{d->
            val hoja=PDPage()
            d.addPage(hoja)
            PDPageContentStream(d,hoja).use{c->
                c.beginText()
                c.setFont(PDType1Font.HELVETICA,14f)
                c.newLineAtOffset(40f,700f)
                c.showText("Estudiante")
                c.endText()
            }
            d.save(bytes)
        }
        val id=uid()
        val ruta=archivo.fuente(id,bytes.toByteArray())
        val h=Hoja(ruta,"pdf")
        val proyecto=Proyecto(id,"Prueba privada",listOf(h,h.copy(cambio="Estudiante" to "Alumno")))
        try{
            archivo.guardar(proyecto)
            assertEquals(proyecto,Archivo(contexto).listar().first{it.id==id})
            assertTrue(archivo.extraer(proyecto.hojas.last()).contains("Alumno"))
            assertArrayEquals(bytes.toByteArray(),archivo.leer(ruta))
            val unidos=ByteArrayOutputStream()
            archivo.exportar(proyecto.hojas,Salida(),unidos){}
            PDDocument.load(unidos.toByteArray()).use{assertEquals(2,it.numberOfPages)}
            val zip=ByteArrayOutputStream()
            archivo.exportar(proyecto.hojas,Salida("Dividir"),zip){}
            ZipInputStream(zip.toByteArray().inputStream()).use{z->
                repeat(2){
                    assertNotNull(z.nextEntry)
                    PDDocument.load(z.readBytes()).use{doc->assertEquals(1,doc.numberOfPages)}
                }
                assertNull(z.nextEntry)
            }
        }finally{archivo.borrar(proyecto)}
    }

    @Test fun salidasYPrivacidad(){
        val archivo=Archivo(contexto)
        PDFBoxResourceLoader.init(contexto)
        val hoja=Hoja(capas=listOf(Capa("Texto","A & B",listOf(.2f,.3f))))
        for(f in listOf("PNG","JPG","WEBP","TXT","MD","HTML","PDF plano")){
            val out=ByteArrayOutputStream()
            archivo.exportar(listOf(hoja),Salida(f),out){}
            assertTrue(out.size()>0)
            if(f=="HTML")assertTrue(out.toString("UTF-8").contains("&amp;"))
        }
        val tapada=hoja.copy(capas=hoja.capas+Capa("Ocultar","",listOf(.1f,.1f,.9f,.9f)))
        assertTrue(runCatching{archivo.extraer(tapada)}.isFailure)
    }
    @Test fun edicionYCompatibilidad(){
    val marcoOk=listOf(0f,0f,1f,0f,1f,1f,0f,1f)
    check(marcoValido(marcoOk))
    check(!marcoValido(listOf(0f,0f,1f,1f,0f,1f,1f,0f)))
    check(!marcoValido(List(8){0f}))
    check(!marcoValido(listOf(Float.NaN)+marcoOk.drop(1)))
    val trazo=Capa("Tinta","",listOf(.1f,.1f,.8f,.9f),21,123,true,true)
    val nueva=trazo.mover(.99f,.99f)
    check(nueva.puntos.all{it in 0f..1f})
    check(kotlin.math.abs(nueva.puntos[2]-nueva.puntos[0]-.7f)<.00001f)
    val hoja=Hoja(capas=listOf(trazo,Capa("Texto","café",listOf(.4f,.5f))),texto="Hola",cajas=marcoOk)
    check(hoja.ordenarCapa(1,0).capas.last()==trazo)
    check(hoja.actualizar(1,trazo).capas==listOf(trazo,trazo))
    check(hoja.conTextoNuevo("Café").cajas.isEmpty())
    check(hoja.conTextoNuevo("Hola").cajas==marcoOk)
    check(hoja.recortar(marcoOk).texto.isEmpty())
    check(runCatching{validarCantidad(301)}.isFailure)
    check(runCatching{validarCantidad(0)}.isFailure)
    validarCantidad(300)
    val p=Proyecto(hojas=listOf(hoja,Hoja()),ultima=1)
    check(leerProyecto(p.id,p.json())==p)
    val legado="""{"v":1,"nombre":"Anterior","grupo":"","favorito":false,"protegido":false,"hojas":[{"id":"","t":"blanco","p":0,"r":0,"f":"Original","e":[],"l":[["Texto","Hola",[0.1,0.2],18]],"o":"","campos":{}}]}"""
    check(leerProyecto("id",legado.toByteArray()).hojas.first().capas.single().color==0)
    }

    @Test fun deteccionYContraste(){

    val w=260;val h=320
    val rand=kotlin.random.Random(10)
    var aprobados=0
    var maximo=0f
    val formas=listOf(listOf(30,25,220,25,220,295,30,295),listOf(54,24,226,51,241,274,22,292),listOf(83,20,237,87,168,299,11,239))
    for((idx,a) in formas.withIndex())for((papel,mesa) in listOf(235 to 62,225 to 201,153 to 35,160 to 220,240 to 95)){
        val g=IntArray(w*h){i->
            val x=i%w;val y=i/w
            val dentro=(0..3).all{k->
                val j=(k+1)%4
                (a[2*j]-a[2*k])*(y-a[2*k+1])>(a[2*j+1]-a[2*k+1])*(x-a[2*k])
            }
            val tinta=y%14<3 && x in 85..164 && y in 86..238 && x%21<18
            ((if(dentro && tinta)45 else if(dentro)papel else mesa)-(if(papel==240)76*x/w else 0)+rand.nextInt(-4,5)).coerceIn(0,255)
        }
        val r=Escaner.detectar(g,w,h)
        val err=r?.mapIndexed{i,v->abs(v-a[i].toFloat()/if(i%2==0)w else h)}?.maxOrNull()
        println("$idx $papel $mesa error=$err")
        if(err!=null && err<.04f){aprobados++;maximo=max(maximo,err)}
    }
    println("Aceptados $aprobados/15. Desviación máxima $maximo")
    for(g in listOf(IntArray(w*h){220},IntArray(w*h){it%w},IntArray(w*h){if(it%w>70)190 else 30},IntArray(w*h){rand.nextInt(256)})){
        check(Escaner.detectar(g,w,h)==null)
    }
    val luz=Luz(w,h){_,v-> for(i in v.indices)v[i]=(140+i*90/w)*0x010101}
    for(x in listOf(15,100,225)){
        val ref=luz.referencia(x,12)
        val c=140+x*90/w
        val papel=luminancia(luz.mejorar(c*0x010101,ref))
        val tinta=luminancia(luz.mejorar((c-55)*0x010101,ref))
        println("Luz $x : $papel / $tinta")
        check(papel in 230..255 && papel-tinta>55)
    }
    check(aprobados==15)
}
}
