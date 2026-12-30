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
    @Test fun contornoPorEsquinaYTransparencia(){
        val a=Acabado(forma="Personalizado",radios=listOf(200,0,0,0),transparente=true)
        for(alfa in listOf(false,true)){
            val b=android.graphics.Bitmap.createBitmap(100,100,android.graphics.Bitmap.Config.ARGB_8888)
            try{
                b.eraseColor(android.graphics.Color.BLACK)
                finalizarImagen(b,"Original",a,alfa)
                assertEquals(if(alfa)0 else android.graphics.Color.WHITE,b.getPixel(0,0))
                assertEquals(android.graphics.Color.BLACK,b.getPixel(99,0))
                assertEquals(android.graphics.Color.BLACK,b.getPixel(50,50))
            }finally{b.recycle()}
        }
    }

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
            val dos=proyecto.hojas.last().corregir("Alumno","Ana")
            assertTrue(archivo.extraer(dos).contains("Ana"))
            assertArrayEquals(bytes.toByteArray(),archivo.leer(ruta))
            val unidos=ByteArrayOutputStream()
            archivo.exportar(proyecto.hojas,Salida(),unidos){}
            PDDocument.load(unidos.toByteArray()).use{assertEquals(2,it.numberOfPages)}
            val zip=ByteArrayOutputStream()
            archivo.exportar(proyecto.hojas.reversed(),Salida("Dividir",paginas=listOf(1,0)),zip){}
            ZipInputStream(zip.toByteArray().inputStream()).use{z->
                repeat(2){
                    assertEquals(nombreExtraido(it,1-it),z.nextEntry.name)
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
    @Test fun capturaYPartes(){
    check(muestra(4000,3000,1350)==4)
    check(muestra(100,100,1350)==1)
    check(runCatching{muestra(0,100,100)}.isFailure)
    check(cortar(8,4)==listOf(0..2,3..7))
    check(cortar(2,2)==listOf(0..0,1..1))
    check(runCatching{cortar(1,1)}.isFailure)
    check(runCatching{cortar(8,9)}.isFailure)
    check(seleccionPaginas("5,1,3-4,3",5)==listOf(4,0,2,3))
    val orden=seleccionPaginas("8,2,5",8).moverArchivo(2,1)
    check(orden==listOf(7,4,1))
    check(orden.mapIndexed(::nombreExtraido)==listOf("001_pagina_008.pdf","002_pagina_005.pdf","003_pagina_002.pdf"))
    check(seleccionPaginas("3,1,3,2",3)==listOf(2,0,1))
    check(seleccionPaginas("",5).isEmpty())
    check(listOf("a.pdf","b.jpg","c.pdf").moverArchivo(2,0)==listOf("c.pdf","a.pdf","b.jpg"))
    val cambios=Hoja("pdf","pdf").corregir("primero","uno").corregir("uno","1")
    check(cambios.previos==listOf("primero" to "uno") && cambios.cambio==("uno" to "1"))
    val borrador=Proyecto(hojas=listOf(cambios))
    check(leerProyecto(borrador.id,borrador.json())==borrador)
    check("Árbol, Ñandú, año, ü, ¿Qué? € … ≤".all{it.admitidoEnPdf()})
    check(!'漢'.admitidoEnPdf())
    check(seleccionPaginas("300, 1-299",300)==listOf(299)+(0..298))
    check(runCatching{indices("1-300,1",300)}.isFailure)
    val textoImportado=hojaDeTexto("Clase de matemáticas")
    val conCambios=Proyecto(hojas=listOf(textoImportado.copy(capas=hojaDeTexto("Apuntes").capas)))
    val reabierto=leerProyecto(conCambios.id,conCambios.json()).hojas.single()
    check(reabierto.textoBase=="Clase de matemáticas" && reabierto.capas.single().datos=="Apuntes")
    val fuenteA="original/archivo"
    val proy=Proyecto(id="original",nombre="Clase",hojas=listOf(Hoja(fuenteA,"pdf",1),Hoja(fuenteA,"pdf",0,
        capas=listOf(Capa("Imagen","original/imagen",listOf(.1f,.1f)),Capa("Texto","Título",listOf(.3f,.2f))))),ultima=1)
    var veces=0
    val duplicado=proy.clonar("copia","  Mis apuntes  "){veces++;"copia/"+it.substringAfter("/")}
    check(veces==2 && duplicado.ultima==1 && duplicado.nombre=="Mis apuntes")
    check(duplicado.hojas.map{it.pagina}==listOf(1,0) && duplicado.hojas.all{it.origen=="copia/archivo"})
    check(duplicado.hojas.last().capas.first().datos=="copia/imagen")
    check(duplicado.hojas.last().capas.last().datos=="Título" && proy.hojas.first().origen==fuenteA)
    check(leerProyecto("copia",duplicado.json())==duplicado)
    check(nombreDisponible("Clase",listOf(proy))=="Clase (2)")
    check(runCatching{nombreProyecto("   ")}.isFailure)
    val menos=proy.copy(hojas=proy.hojas.take(1))
    check(menos.versionDeRespaldo(proy)===menos)
    val conZona=proy.copy(hojas=proy.hojas.map{it.copy(capas=listOf(Capa("Ocultar","",listOf(.1f,.1f,.5f,.5f))))})
    check(conZona.versionDeRespaldo(proy)===conZona)
    check(proy.versionDeRespaldo(menos)===menos)
    check(cargarEstado(proy.id){if(it=="estado")byteArrayOf() else conZona.respaldo(conZona.json())}.first==conZona)
    val guardado=proy.respaldo()
    check(cargarEstado(proy.id){if(it=="estado")proy.json() else error("innecesario")}==Pair(proy,false))
    check(cargarEstado(proy.id){if(it=="estado")byteArrayOf(1,2) else guardado}==Pair(proy,true))
    check(runCatching{cargarEstado(proy.id){byteArrayOf()}}.isFailure)
    check(leerProyecto(proy.id,proy.copy(ultima=77).json()).ultima==1)
    check(runCatching{Capa("Ocultar","",listOf(.2f,.3f)).validar()}.isFailure)
    check(runCatching{Capa("Texto","",listOf(Float.NaN,.2f)).validar()}.isFailure)
    check(nombreDisponible("A\nB",emptyList())=="A B")
    val asimetrico=listOf(.08f,.11f,.81f,.17f,.92f,.95f,.16f,.78f)
    for(o in 1..8){
        val movido=transformarMarco(asimetrico,o)
        check(marcoValido(movido))
        val escaneado=Proyecto(hojas=listOf(Hoja(tipo="imagen",orientacion=o,esquinas=movido,filtro="Texto nítido")))
        check(leerProyecto(escaneado.id,escaneado.json())==escaneado)
        for(otra in 1..8){
            val directo=transformarMarco(asimetrico,combinarOrientacion(o,otra))
            val dos=transformarMarco(movido,otra)
            check(directo.indices.all{k->kotlin.math.abs(directo[k]-dos[k])<.00001f})
        }
    }
    check(combinarOrientacion(6,8)==1 && combinarOrientacion(2,2)==1 && combinarOrientacion(4,4)==1)
    val filasPrueba=Array(100){IntArray(140){i->(0xff000000.toInt() or ((if(i==70)140 else 182)*0x010101))}}
    realzarTexto(140,100,{y,f->filasPrueba[y].copyInto(f)},{y,f->f.copyInto(filasPrueba[y])})
    check(filasPrueba.all{luminancia(it[69])-luminancia(it[70])>70})
    val lateral=IntArray(240*320){if(it%240 in 12..105 && it/240 in 60..265)210 else 202}
    val bordes=requireNotNull(Escaner.detectar(lateral,240,320))
    check(bordes[0]<.08f && bordes[2] in .41f.. .47f)
    val cfg12=Acabado(forma="Personalizado",radios=listOf(30,50,70,90),transparente=true)
    val ejemplo12=Proyecto(hojas=listOf(Hoja(acabado=cfg12,filtro=INTELIGENTE)))
    check(leerProyecto(ejemplo12.id,ejemplo12.json())==ejemplo12)
    check(cfg12.girado().radios==listOf(90,30,50,70))
    check(!Hoja("a","pdf",acabado=cfg12).directa())
    val muestra12=Array(128){IntArray(128){x->when(x){
        in 40..45->0xff373636.toInt()
        in 50..58->0xff992433.toInt()
        in 80..85->0xff469744.toInt()
        else->0xfff4efda.toInt()
    }}}
    procesarPapel(128,128,INTELIGENTE,Acabado(),{y,f->muestra12[y].copyInto(f)},{y,f->f.copyInto(muestra12[y])})
    val linea12=muestra12[42]
    check((linea12[20] and 255)>245 && (linea12[42] and 255)<55)
    check((linea12[53] ushr 16 and 255)>(linea12[53] and 255)+50)
    check((linea12[82] ushr 8 and 255)>(linea12[82] and 255)+50)
    val curva12=estimarRadios(200,200){x,y->if(x<16 && y<16 && (16-x)*(16-x)+(16-y)*(16-y)>256) -16777216 else -1}
    check(curva12[0] in 65..100 && curva12.drop(1).all{it==0})
    val libro=Hoja(esquinas=listOf(.1f,.1f,.9f,.1f,.9f,.9f,.1f,.9f),texto="texto",cajas=marco)
    for(g in listOf(0,90,180,270)){
        val par=libro.copy(giro=g).dividirLibro()
        check(par.size==2 && par.all{it.texto.isEmpty() && it.cajas.isEmpty() && it.giro==g})
        val eje=if(g%180==0)0 else 1
        val centros=par.map{it.esquinas.chunked(2).map{v->v[eje]}.average()}
        check((centros[0]<centros[1])==(g==0 || g==270))
        check(par.flatMap{it.esquinas}.all{it in .1f.. .9f})
    }
    val trabajo=Trabajo("ejemplo",Salida(formato="Dividir",paginas=listOf(7,1,4)),arrayListOf(7,1,4))
    val bytesTrabajo=java.io.ByteArrayOutputStream()
    java.io.ObjectOutputStream(bytesTrabajo).use{it.writeObject(trabajo)}
    check(java.io.ObjectInputStream(bytesTrabajo.toByteArray().inputStream()).use{it.readObject()}==trabajo)
    for(total in 2..300) for(desde in 2..total){
        val partes=cortar(total,desde)
        check(partes.first().first==0 && partes.first().last==desde-2 &&
              partes.last().first==desde-1 && partes.last().last==total-1)
    }
    }
    @Test fun tomarFotoYDividir(){
        val archivo=Archivo(contexto)
        PDFBoxResourceLoader.init(contexto)
        val b=android.graphics.Bitmap.createBitmap(800,1200,android.graphics.Bitmap.Config.ARGB_8888)
        val datos=ByteArrayOutputStream()
        assertTrue(b.compress(android.graphics.Bitmap.CompressFormat.JPEG,90,datos))
        val foto=java.io.File.createTempFile("toma",".jpg",contexto.cacheDir)
        try{
            foto.writeBytes(datos.toByteArray())
            abrirToma(foto,500).recycle()
            decodificar(foto.readBytes(),96).recycle()
            val zip=ByteArrayOutputStream()
            archivo.exportar(List(5){Hoja()},Salida("Corte",calidad=45,corte=4),zip){}
            ZipInputStream(zip.toByteArray().inputStream()).use{z->
                for(cantidad in listOf(3,2)){
                    assertEquals(if(cantidad==3)"paginas_1-3.pdf" else "paginas_4-5.pdf",z.nextEntry.name)
                    PDDocument.load(z.readBytes()).use{d->assertEquals(cantidad,d.numberOfPages)}
                }
                assertNull(z.nextEntry)
            }
        }finally{foto.delete();b.recycle()}
    }

    @Test fun orientacionDeCaptura(){
        val ctx=contexto
        val archivo=Archivo(ctx)
        val tmp=java.io.File.createTempFile("giro",".png",ctx.cacheDir)
        val b=android.graphics.Bitmap.createBitmap(160,100,android.graphics.Bitmap.Config.ARGB_8888)
        val colores=listOf(android.graphics.Color.RED,android.graphics.Color.GREEN,android.graphics.Color.BLUE,android.graphics.Color.YELLOW)
        for(y in 0 until 100)for(x in 0 until 160)b.setPixel(x,y,colores[if(y<50){if(x<80)0 else 1}else if(x<80)3 else 2])
        val p=Proyecto(hojas=emptyList())
        try{
            tmp.outputStream().use{check(b.compress(android.graphics.Bitmap.CompressFormat.PNG,100,it))}
            for(o in 1..8){
                val h=archivo.agregarToma(p,tmp,marco,"Original",o).hojas.single()
                val resultado=archivo.imagen(h,200)
                try{
                    for(i in 0..3){
                        val j=esquinaOrientada(i,o)
                        val x=if(j==1 || j==2)resultado.width-4 else 3
                        val y=if(j>=2)resultado.height-4 else 3
                        assertEquals(colores[i],resultado.getPixel(x,y))
                    }
                }finally{resultado.recycle()}
            }
        }finally{tmp.delete();b.recycle();archivo.borrar(p)}
    }
}
